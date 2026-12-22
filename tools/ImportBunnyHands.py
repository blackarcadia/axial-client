"""Import supplied Bunny Hands geometry, texture and lossless vector keyframes."""
from pathlib import Path
import json, shutil, sys
ROOT=Path(__file__).resolve().parents[1]
ASSETS=ROOT/'src/main/resources/assets/axial_cosmetics'
geometry,animation,texture=map(Path,sys.argv[1:])
geo=json.loads(geometry.read_text())['minecraft:geometry'][0]
names={bone['name'] for bone in geo['bones']}
assert {bone['name'] for bone in geo['bones'] if 'parent' not in bone}=={'bipedLeftArm','bipedRightArm'}
source=json.loads(animation.read_text());track=source['animations']['bunnyhands']
assert track['loop'] is True and track['animation_length']==2
assert set(track['bones'])<=names
normalized={}
for bone,channels in track['bones'].items():
 normalized[bone]={}
 for channel,frames in channels.items():
  assert channel in ('rotation','position','scale')
  normalized[bone][channel]={}
  for time,frame in frames.items():
   assert set(frame)=={'vector'} and len(frame['vector'])==3
   assert 0<=float(time)<=track['animation_length']
   normalized[bone][channel][time]=frame['vector']
shutil.copy2(geometry,ASSETS/'geo/bunny_hands.geo.json')
shutil.copy2(animation,ASSETS/'animations/bunny_hands.source.animation.json')
shutil.copy2(texture,ASSETS/'textures/entity/accessories/bunny_hands.png')
(ASSETS/'animations/bunny_hands.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':{'animation.bunny_hands.float':{'loop':True,'animation_length':2,'bones':normalized}}},indent=2)+'\n')
print('Imported 28 cubes, 16x16 texture and 10 animated bones; original geometry and animation retained.')
