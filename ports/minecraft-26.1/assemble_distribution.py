"""Package the exact pinned 26.1 client and mods for the shared launcher."""
import argparse
import hashlib
import json
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED

root = Path(__file__).resolve().parent
parser = argparse.ArgumentParser()
parser.add_argument('--build', required=True)
parser.add_argument('--client', type=Path, required=True)
args = parser.parse_args()
lock = json.loads((root / 'dependencies.json').read_text())
files = {'axial-cosmetics.jar': args.client}
for dependency in lock['dependencies']:
    if dependency['status'] != 'resolved':
        raise ValueError('Unresolved dependency: ' + dependency['project'])
    for artifact in dependency['files']:
        path = root / 'dependencies' / artifact['name']
        if hashlib.sha512(path.read_bytes()).hexdigest() != artifact['hashes']['sha512']:
            raise ValueError('Dependency checksum mismatch: ' + path.name)
        files[path.name] = path
with ZipFile(args.client) as client:
    metadata = json.loads(client.read('fabric.mod.json'))
    assert metadata['depends']['minecraft'] == '26.1'
    assert metadata['version'] == args.build
    assert not any(name.startswith('org/example/') for name in client.namelist())
    assert any(name.startswith('META-INF/jars/axialutils') for name in client.namelist()), 'AxialUtils missing'
manifest = {'minecraft': '26.1', 'java': 25, 'build': args.build, 'files': [
    {'name': name, 'sha256': hashlib.sha256(path.read_bytes()).hexdigest()}
    for name, path in sorted(files.items())]}
output = root / 'client/build/distribution/AxialClient-26.1.zip'
output.parent.mkdir(parents=True, exist_ok=True)
stage = output.with_suffix('.tmp')
with ZipFile(stage, 'w', ZIP_DEFLATED) as archive:
    archive.writestr('manifest.json', json.dumps(manifest, indent=2))
    for name, path in sorted(files.items()):
        archive.write(path, 'mods/' + name)
stage.replace(output)
print(f'Packaged {len(files)} verified mods: {output}')
