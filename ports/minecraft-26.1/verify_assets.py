"""Verify all shared client/custom-pack assets survived the 26.1 packaging."""
from pathlib import Path
from zipfile import ZipFile
import argparse
import io
import json

root = Path(__file__).resolve().parent
project = root.parent.parent
parser = argparse.ArgumentParser()
parser.add_argument('--client', type=Path, required=True)
client_path = parser.parse_args().client
checked = 0
with ZipFile(client_path) as client:
    for path in (project / 'src/main/resources/assets').rglob('*'):
        if not path.is_file() or path.name == '.DS_Store':
            continue
        name = path.relative_to(project / 'src/main/resources').as_posix()
        data = client.read(name)
        if name.startswith('assets/minecraft/items/') and name.endswith('_bed.json'):
            before, after = json.loads(path.read_bytes()), json.loads(data)
            assert before['model']['entries'] == after['model']['entries'], name
        else:
            assert data == path.read_bytes(), name
        checked += 1
    nested = next(name for name in client.namelist() if name.startswith('META-INF/jars/axialutils'))
    with ZipFile(io.BytesIO(client.read(nested))) as utils, ZipFile(project / 'src/main/resources/axialutils-1.0-SNAPSHOT.jar') as baseline:
        for name in baseline.namelist():
            if name.endswith('/') or not name.startswith(('assets/', 'resourcepacks/')):
                continue
            data = utils.read(name)
            if name.endswith('/pack.mcmeta'):
                assert json.loads(data)['pack']['pack_format'] == 84
            elif name.endswith('geckolib/animations/blank.animation.json'):
                assert json.loads(data)['animations']
            elif '/assets/minecraft/items/' in name and name.endswith('_bed.json'):
                assert json.loads(baseline.read(name))['model']['entries'] == json.loads(data)['model']['entries'], name
            else:
                assert data == baseline.read(name), name
            checked += 1
print(f'Verified {checked} shared assets and custom-pack files in {client_path.name}; custom bed dispatch entries preserved.')
