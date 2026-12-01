"""Import supplied 64x64 Blockbench slime pets, retaining authored animation tracks."""
import base64,json,pathlib,sys
assets=pathlib.Path(__file__).resolve().parents[1]/'src/main/resources/assets/axial_cosmetics'
SCALE=.5
def shift(v):return [v[0]*SCALE+13.5,v[1]*SCALE+27.5,v[2]*SCALE-.1]
def rotation(v):return [-v[0],v[1],-v[2]]
def import_slime(source):
 m=json.loads(source.read_text());color=source.stem.removesuffix('slime');id=color+'_slime'
 assert color in ('pink','green','red','blue')
 assert m['resolution']=={'width':64,'height':64}
 elements={e['uuid']:e for e in m['elements']};groups={g['uuid']:g for g in m['groups']};bones=[]
 def visit(node,parent=None):
  g=groups[node['uuid']];b=dict(name=g['name'],pivot=shift(g['origin']),rotation=rotation(g.get('rotation',[0,0,0])),cubes=[])
  if parent:b['parent']=parent
  bones.append(b)
  for child in node['children']:
   if isinstance(child,dict):visit(child,g['name']);continue
   e=elements[child];faces={}
   for name,f in e['faces'].items():
    if f.get('texture') is None:continue
    assert f.get('rotation',0)==0
    face={'east':'west','west':'east'}.get(name,name);u,v,u1,v1=f['uv'];faces[face]=dict(uv=[u,v],uv_size=[u1-u,v1-v])
   b['cubes'].append(dict(origin=shift(e['from']),size=[(y-x)*SCALE for x,y in zip(e['from'],e['to'])],pivot=shift(e['origin']),rotation=rotation(e.get('rotation',[0,0,0])),uv=faces,inflate=e.get('inflate',0)*SCALE))
 for node in m['outliner']:visit(node)
 geo={'format_version':'1.12.0','minecraft:geometry':[{'description':dict(identifier='geometry.'+id,texture_width=64,texture_height=64),'bones':bones}]}
 (assets/'geo'/f'{id}.geo.json').write_text(json.dumps(geo,indent=2)+'\n')
 assert len(m['animations'])==1
 a=m['animations'][0];tracks={}
 for animator in a['animators'].values():
  channels={}
  for k in animator.get('keyframes',[]):
   assert k['interpolation']=='linear' and len(k['data_points'])==1
   channel=k['channel'];point=k['data_points'][0];xyz=[float(point[axis]) for axis in ('x','y','z')]
   if channel=='rotation':xyz=rotation(xyz)
   elif channel=='position':xyz=[v*SCALE for v in xyz]
   else:assert channel=='scale'
   channels.setdefault(channel,{})[str(k['time'])]=xyz
  if channels:tracks[animator['name']]=channels
 out={'format_version':'1.8.0','animations':{f'animation.{id}.float':dict(loop=True,animation_length=a['length'],bones=tracks)}}
 (assets/'animations'/f'{id}.animation.json').write_text(json.dumps(out,indent=2)+'\n')
 (assets/'textures/entity/accessories'/f'{id}.png').write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
 print(id,len(elements),'cubes',len(bones),'bones',sum(len(k) for b in tracks.values() for k in b.values()),'keys')
for path in sys.argv[1:]:import_slime(pathlib.Path(path))
