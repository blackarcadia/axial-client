"""Fetch the pinned port dependencies and verify every jar before using it."""
from pathlib import Path
from zipfile import ZipFile
import argparse
import concurrent.futures
import hashlib
import json
import shutil
import urllib.request

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--include-candidates', action='store_true', help='Download explicitly unverified candidates for porting research only')
args = parser.parse_args()
accepted = {'resolved', 'candidate'} if args.include_candidates else {'resolved'}

ROOT = Path(__file__).resolve().parent
LOCK = json.loads((ROOT / 'dependencies.json').read_text())
DEST = ROOT / 'dependencies'
DEST.mkdir(exist_ok=True)

def fetch(dependency):
    if dependency['status'] not in accepted:
        return
    for artifact in dependency['files']:
        path = DEST / artifact['name']
        if not path.exists():
            request = urllib.request.Request(artifact['url'], headers={'User-Agent': 'AxialClient/1.21-port'})
            data = urllib.request.urlopen(request, timeout=60).read()
            if hashlib.sha512(data).hexdigest() != artifact['hashes']['sha512']:
                raise ValueError(f'Checksum mismatch: {path.name}')
            path.write_bytes(data)
        if hashlib.sha512(path.read_bytes()).hexdigest() != artifact['hashes']['sha512']:
            raise ValueError(f'Checksum mismatch: {path.name}')
    print('Verified', dependency['project'], flush=True)

with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
    list(pool.map(fetch, LOCK['dependencies']))

# Loom loads nested mod libraries at runtime. File-based dependencies need the
# same nested libraries exposed separately to javac. Keep this cache reproducible.
compile_libraries = ROOT / 'compile-libraries'
if compile_libraries.exists():
    shutil.rmtree(compile_libraries)
compile_libraries.mkdir()
for dependency in LOCK['dependencies']:
    if dependency['status'] not in accepted:
        continue
    for artifact in dependency['files']:
        with ZipFile(DEST / artifact['name']) as jar:
            for name in jar.namelist():
                if name.startswith('META-INF/jars/') and name.endswith('.jar'):
                    target = Path(name).name
                    if target.startswith(('fabric-', 'mixinextras-')):
                        continue  # Fabric API/Loader provide these through Maven.
                    (compile_libraries / target).write_bytes(jar.read(name))

# Source-ported animation modules compile against their bundled pure-Java libraries.
# Extract from the pinned repository artifacts after refreshing the dependency cache.
for source in [
    'PlayerAnimationLibFabric-1.1.10+mc.1.21.11.jar',
    'emotecraft-fabric-for-MC1.21.11-3.2.0-b.build.159.jar',
]:
    with ZipFile(ROOT.parent.parent / 'src/main/resources' / source) as jar:
        metadata = json.loads(jar.read('fabric.mod.json'))
        for entry in metadata.get('jars', []):
            name = entry['file']
            (compile_libraries / Path(name).name).write_bytes(jar.read(name))
