"""Fetch the pinned port dependencies and verify every jar before using it."""
from pathlib import Path
from zipfile import ZipFile
import concurrent.futures
import hashlib
import json
import shutil
import urllib.request

ROOT = Path(__file__).resolve().parent
LOCK = json.loads((ROOT / 'dependencies.json').read_text())
DEST = ROOT / 'dependencies'
DEST.mkdir(exist_ok=True)

def fetch(dependency):
    if dependency['status'] != 'resolved':
        return
    for artifact in dependency['files']:
        path = DEST / artifact['name']
        if not path.exists():
            request = urllib.request.Request(artifact['url'], headers={'User-Agent': 'AxialClient/26.2-port'})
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
    if dependency['status'] != 'resolved':
        continue
    for artifact in dependency['files']:
        with ZipFile(DEST / artifact['name']) as jar:
            for name in jar.namelist():
                if name.startswith('META-INF/jars/') and name.endswith('.jar'):
                    target = Path(name).name
                    if target.startswith(('fabric-', 'mixinextras-')):
                        continue  # Fabric API/Loader provide these through Maven.
                    (compile_libraries / target).write_bytes(jar.read(name))
