"""Import White Ghost's authored cubes and animation, with an optional supplied texture."""
import base64, json, pathlib, sys
assets=pathlib.Path(__file__).resolve().parents[1]/'src/main/resources/assets/axial_cosmetics'
m=json.loads(pathlib.Path(sys.argv[1]).read_text())
elements={e['uuid']:e for e in m['elements']}; groups={g['uuid']:g for g in m['groups']}; bones=[]
# Match Ghostly Ghost’s shoulder centre while retaining White Ghost’s authored rotation pivot.
def shift(v): return [v[0]*.65+13.5,(v[1]-9)*.65+32.2,v[2]*.65-.1]
def visit(node,parent=None):
 g=groups[node['uuid']]; b=dict(name=g['name'],pivot=shift(g['origin']),rotation=g.get('rotation',[0,0,0]),cubes=[])
 if parent: b['parent']=parent
 bones.append(b)
 for child in node['children']:
  if isinstance(child,dict): visit(child,g['name']); continue
  e=elements[child]; faces={}
  for name,f in e['faces'].items():
   if f.get('texture') is None: continue
   assert not f.get('rotation',0), 'Rotated UV face'
   # Blockbench names X faces geometrically; the Bedrock baker uses reflected X names.
   face={'east':'west','west':'east'}.get(name,name)
   u,v,u1,v1=f['uv']; faces[face]=dict(uv=[u,v],uv_size=[u1-u,v1-v])
  b['cubes'].append(dict(origin=shift(e['from']),size=[(y-x)*.65 for x,y in zip(e['from'],e['to'])],pivot=shift(e['origin']),rotation=e.get('rotation',[0,0,0]),uv=faces,inflate=e.get('inflate',0)*.65))
for node in m['outliner']: visit(node)
# Retain the authored pivot for animated rotations; attach the whole model to the torso.
geo={'format_version':'1.12.0','minecraft:geometry':[{'description':dict(identifier='geometry.white_ghost',texture_width=32,texture_height=32),'bones':bones}]}
(assets/'geo/white_ghost.geo.json').write_text(json.dumps(geo,indent=2)+'\n')
# Use the supplied Bedrock animation export; its rotation signs are already converted.
external=json.loads(pathlib.Path(sys.argv[2]).read_text())['animations']
assert len(external)==1
animation=next(iter(external.values())); tracks={}
for name,bone in animation['bones'].items():
 channels={}
 for channel,keys in bone.items():
  assert channel in ('position','rotation','scale')
  channels[channel]={}
  if isinstance(keys,list) or 'vector' in keys: keys={'0.0':keys}
  for time,value in keys.items():
   xyz=value.get('vector') if isinstance(value,dict) else value
   assert len(xyz)==3
   channels[channel][time]=[float(v)*(.65 if channel=='position' else 1) for v in xyz]
 tracks[name]=channels
out={'format_version':'1.8.0','animations':{'animation.white_ghost.float':dict(loop=True,animation_length=animation['animation_length'],bones=tracks)}}
(assets/'animations/white_ghost.animation.json').write_text(json.dumps(out,indent=2)+'\n')
texture=pathlib.Path(sys.argv[3]).read_bytes() if len(sys.argv)>3 else base64.b64decode(m['textures'][0]['source'].split(',',1)[1])
(assets/'textures/entity/accessories/white_ghost.png').write_bytes(texture)
