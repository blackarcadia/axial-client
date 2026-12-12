"""Pack original front/back art and generated matching edges into vanilla cape UVs."""
from pathlib import Path
from PIL import Image
ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / 'assets/cheetah_sunset'
UNIT = 32
face = Image.open(SOURCE / 'face.png').convert('RGBA')
edges = Image.open(SOURCE / 'edges-generated.png').convert('RGBA')
w, h = edges.size
# Sample the interior of each generated column, excluding its separator lines.
side = edges.crop((w // 6 - 16, 1, w // 6 + 16, h - 1)).resize((32, 512), Image.Resampling.NEAREST)
top = edges.crop((w // 3 + 2, 32, 2 * w // 3 - 2, 64)).resize((320, 32), Image.Resampling.NEAREST)
bottom = edges.crop((2 * w // 3 + 2, h - 65, w - 2, h - 33)).resize((320, 32), Image.Resampling.NEAREST)
packed = {'face': face, 'side': side, 'top': top, 'bottom': bottom}
atlas = Image.new('RGBA', (2048, 1024))
for name, u, v in [('face',1,1),('face',12,1),('side',0,1),('side',11,1),('top',1,0),('bottom',11,0)]:
    atlas.paste(packed[name], (u * UNIT, v * UNIT))
for name in ('side', 'top', 'bottom'):
    packed[name].save(SOURCE / (name + '.png'))
atlas.save(ROOT / 'src/main/resources/assets/axial_cosmetics/textures/entity/cheetah_sunset_cape.png', optimize=True)
face.save(ROOT / 'backend/cosmetics/public/assets/cheetah_sunset.png', optimize=True)
