"""Pack supplied artwork and generated matching edges into vanilla cape UVs."""
import json
from pathlib import Path
from PIL import Image
ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / 'assets/cape_collection_20261221'
for item in json.loads((SOURCE / 'catalog.json').read_text()):
    source = SOURCE / item['id']
    face = Image.open(source / 'face.png').convert('RGBA')
    assert face.size == (320, 512), item['id']
    edges = Image.open(source / 'edges-generated.png').convert('RGBA')
    w, h = edges.size
    parts = {
        'face': face,
        'side': edges.crop((w//6-16, 1, w//6+16, h-1)).resize((32,512), Image.Resampling.NEAREST),
        'top': edges.crop((w//3+2,32,2*w//3-2,64)).resize((320,32),Image.Resampling.NEAREST),
        'bottom': edges.crop((2*w//3+2,h-65,w-2,h-33)).resize((320,32),Image.Resampling.NEAREST),
    }
    atlas = Image.new('RGBA',(2048,1024))
    for name,x,y in [('face',32,32),('face',384,32),('side',0,32),('side',352,32),('top',32,0),('bottom',352,0)]:
        assert parts[name].getextrema()[3] == (255,255)
        atlas.paste(parts[name],(x,y))
    for name in ('side','top','bottom'):
        parts[name].save(source / (name+'.png'))
    for x in (32,384):
        assert atlas.crop((x,32,x+320,544)).tobytes() == face.tobytes()
    atlas.save(ROOT / ('src/main/resources/assets/axial_cosmetics/textures/entity/'+item['id']+'_cape.png'), optimize=True)
print('Packed and verified 12 cape atlases; supplied faces preserved exactly.')
