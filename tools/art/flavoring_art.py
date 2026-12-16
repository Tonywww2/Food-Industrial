#!/usr/bin/env python3
"""Hand-crafted 16x16 pixel-art textures for the 33 flavourings (11 flavour types × 3 dosage forms: liquid vial,
paste jar, powder sachet), matching the shared 9-level hue-shifted palette and container language in palette.py.

Writes textures/item/<type>_flavoring.png, <type>_flavoring_paste.png and <type>_flavoring_powder.png.
Run: python tools/fi.py art flavoring-art [--out <dir>]
"""
import pathlib
import sys

sys.dont_write_bytecode = True
from lib import paths, png  # noqa: E402

from .palette import item_palette, render_rgba, tint_ramp  # noqa: E402

ITEMS = paths.TEXTURES / 'item'

# foods/11 §2, colours as in food.flavor.FlavorType
TYPES = {
    'fruity':        'F28C28',
    'dairy':         'F3E6BE',
    'sweet':         'C98B3A',
    'nutty_roasted': '8B5A2B',
    'savory':        'A0522D',
    'spicy':         'C0392B',
    'green':         '6AA84F',
    'alcoholic':     '8E3B5E',
    'floral':        'E78AC3',
    'cooling':       '7FD6C2',
    'smoky':         '6B6B6B',
}

# The same nine flavour shades fill all three forms. Keep glass and packaging untinted.
BASE_PALETTE = item_palette('glass', 'oak', 'brass', 'steel', 'paper')

# Narrow bottle with a cork and a brass seal.
VIAL_GRID = """
......bbbb......
.....bgeeeb.....
.....BeeccB.....
....BHGGEEEB....
.....185331.....
.....15..31.....
.....15..31.....
....185...31....
...185.....31...
...18yywwww31...
...15ywwwww31...
...15wwwwvv31...
...15wwwwvv31...
...15wwvvvu31...
....15553331....
.....111111.....
"""

# Steel lid, headspace and a fold in the paste.
PASTE_GRID = """
................
...kkkkkkkkkk...
..kppppppnnnnk..
..kpnnnnnnnnlk..
..klllllllllkk..
..kpnnnnnnnnlk..
..15555....331..
.185..zyxxxw.31.
.18yyywwwwwww31.
.18ywwvvvwxxw31.
.15wwwxxxxwvv31.
.15wwwwwvvvvv31.
.15wwwvvvvvuu31.
.15555533333331.
..133333333331..
...1111111111...
"""

# The droplet and the heat seal both identify the flavour.
POWDER_GRID = """
...KKKKKKKKKK...
..KPPPPPPPPPPK..
..KNNNNNNNNNNK..
..KPPPPPPPPPNK..
..KPPPPPPPPNNK..
..KPPPPttPPNNK..
..KPPPtzytPNNK..
..KPPtywwwtNNK..
..KPPtywwvtNNK..
..KPPtwwwvtNNK..
..KPNtvvvutNNK..
..KPNNttttNNNK..
..KNNNNNNNNLLK..
..tyywwwwwwwvt..
..twvwvwvwvwvt..
...tttttttttt...
"""


def build_palette(hex_color):
    ramp = tint_ramp(hex_color)
    pal = dict(BASE_PALETTE)
    pal.update({ch: ramp[level] for level, ch in enumerate('stuvwxyz+')})
    return pal


def main():
    out = ITEMS
    if '--out' in sys.argv:
        out = pathlib.Path(sys.argv[sys.argv.index('--out') + 1])
        out.mkdir(parents=True, exist_ok=True)
    count = 0
    for type_id, tint in TYPES.items():
        pal = build_palette(tint)
        for suffix, grid in (('', VIAL_GRID), ('_paste', PASTE_GRID), ('_powder', POWDER_GRID)):
            png.save(render_rgba(grid, pal, f'{type_id}_flavoring{suffix}'), out / f'{type_id}_flavoring{suffix}.png')
            count += 1
    print(f'{count} flavouring textures -> {out}')


if __name__ == '__main__':
    main()
