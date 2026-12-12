"""Import Steggy's authored Blockbench sway, retaining the supplied standalone texture."""
from pathlib import Path
import json, math, shutil, sys
ROOT=Path(__file__).resolve().parents[1]
ASSETS=ROOT/'src/main/resources/assets/axial_cosmetics'
model=json.loads(Path(sys.argv[1]).read_text())
geometry=json.loads((ASSETS/'geo/steggy.geo.json').read_text())['minecraft:geometry'][0]
groups={g['uuid']:g for g in model['groups']};elements={e['uuid']:e for e in model['elements']};bones={b['name']:b for b in geometry['bones']}
def equal(a,b): return len(a)==len(b) and all(math.isclose(x,y,abs_tol=1e-6) for x,y in zip(a,b))
def validate(node,parent=None):
    group=groups[node['uuid']];bone=bones[group['name']]
    assert equal(group['origin'],bone['pivot']) and bone.get('parent')==parent
    cubes=[elements[c] for c in node['children'] if isinstance(c,str)]
    assert len(cubes)==len(bone.get('cubes',[]))
    for source,cube in zip(cubes,bone.get('cubes',[])):
        assert equal(source['from'],cube['origin']) and equal([b-a for a,b in zip(source['from'],source['to'])],cube['size'])
        rotation=source.get('rotation',[0,0,0]);assert equal([-rotation[0],-rotation[1],rotation[2]],cube.get('rotation',[0,0,0]))
    for child in node['children']:
        if isinstance(child,dict):validate(child,group['name'])
for node in model['outliner']:validate(node)
source=next(a for a in model['animations'] if a['name']=='steggy')
assert source['loop']=='loop' and source['length']>0
tracks={}
for animator in source['animators'].values():
    if not animator.get('keyframes'):continue
    assert animator['name'] in bones
    channels={}
    for key in animator['keyframes']:
        assert key['interpolation']=='linear' and len(key['data_points'])==1
        assert key['channel'] in ('rotation','position','scale') and 0<=key['time']<=source['length']
        v=key['data_points'][0];xyz=[float(v[axis]) for axis in ('x','y','z')]
        # Blockbench -> Bedrock X/Y rotation conventions, matching the other importers.
        if key['channel']=='rotation':xyz=[-xyz[0],-xyz[1],xyz[2]]
        channels.setdefault(key['channel'],{})[str(key['time'])]=xyz
    tracks[animator['name']]=channels
(ASSETS/'animations/steggy.source.animation.json').write_text(json.dumps(source,indent=2)+'\n')
(ASSETS/'animations/steggy.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':{'animation.steggy.float':{'loop':True,'animation_length':source['length'],'bones':tracks}}},indent=2)+'\n')
shutil.copyfile(sys.argv[2],ASSETS/'textures/entity/accessories/steggy.png')
print('Imported',source['length'],'second sway with',len(tracks),'animated bones')
