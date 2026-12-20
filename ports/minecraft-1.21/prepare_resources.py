"""Normalize shared cosmetic assets for GeckoLib 4 and Minecraft 1.21."""
import json
from pathlib import Path
import sys

root=Path(sys.argv[1])
# GeckoLib 4 discovers only geo/ and animations/; the current client uses geckolib/.
for source in sorted(root.rglob('geckolib/models/*.geo.json')):
    target=source.parents[2]/'geo'/source.name
    target.parent.mkdir(parents=True,exist_ok=True)
    target.write_bytes(source.read_bytes())
for source in sorted(root.rglob('geckolib/animations/*.json')):
    target=source.parents[2]/'animations'/source.name
    target.parent.mkdir(parents=True,exist_ok=True)
    target.write_bytes(source.read_bytes())
for model in root.rglob('geo/*.geo.json'):
    data=json.loads(model.read_text())
    if data.get('format_version')=='1.21.110':
        # These exports contain ordinary Bedrock 1.12 bones/cubes and face UVs.
        for geometry in data.get('minecraft:geometry',[]):
            for bone in geometry.get('bones',[]):
                for cube in bone.get('cubes',[]):
                    unknown=set(cube)-{'origin','size','uv','inflate','mirror','pivot','rotation'}
                    if unknown:raise ValueError(f'{model}: unsupported cube fields {unknown}')
        data['format_version']='1.12.0'
        model.write_text(json.dumps(data,separators=(',',':'))+'\n')
for source in root.rglob('*.source.animation.json'):
    source.unlink() # Blockbench authoring data is not a runtime animation.
for meta in root.rglob('pack.mcmeta'):
    data=json.loads(meta.read_text())
    if 'pack' in data:data['pack']['pack_format']=34
    data.pop('overlays',None)
    meta.write_text(json.dumps(data,indent=2)+'\n')
