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

from .palette import make_palette, render_rgba, tint_ramp  # noqa: E402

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

BASE_PALETTE = make_palette({
    # Glass
    'g': ('glass', 0), 'G': ('glass', 2), 'i': ('glass', 4), 'I': ('glass', 6), 'H': ('glass', 8),
    # Cork / wood
    'u': ('wood', 0), 'n': ('wood', 2), 'N': ('wood', 5), 'o': ('wood', 7),
    # Steel lid
    's': ('steel', 0), 'S': ('steel', 2), 't': ('steel', 4), 'T': ('steel', 6), 'W': ('steel', 8),
    # Paper / sachet
    'f': ('paper', 0), 'F': ('paper', 2), 'w': ('paper', 5), 'h': ('paper', 7), 'X': ('paper', 8),
    # Brass collar accent
    'd': ('brass', 1), 'b': ('brass', 5), 'y': ('brass', 7),
})

# Slender reagent vial with wooden cork, brass collar, glass glare, bright meniscus & gradient liquid
VIAL_GRID = """
................
......uuuu......
......uoNu......
.....dbbbbd.....
.....gHqqGg.....
....gHqqiiGg....
....gHqqiiGg....
....gH8976Gg....
....gH7665Gg....
....gH6554Gg....
....gH5443Gg....
....gH4332Gg....
....gH3221Gg....
....gGGGGGGg....
.....gggggg.....
................
"""

# Squat glass paste jar with brushed steel screw lid, glass reflection, rich swirled paste inside
PASTE_GRID = """
................
................
...ssssssssss...
..sWWTTTTTTSSs..
..ssssssssssss..
..gHHqqqqqqqGg..
..gHqqiiiiiiGg..
..gH89877665Gg..
..gH77665544Gg..
..gH66554433Gg..
..gH55443322Gg..
..gH44332211Gg..
..gGGGGGGGGGGg..
...gggggggggg...
................
................
"""

# Crimped cream/parchment powder sachet with vivid tinted aroma droplet emblem on the front
POWDER_GRID = """
................
...f.f.f.f.f....
...fXfhfXfhff...
..fXXhhhhhhwFf..
..fXhwwwwwwwFf..
..fXwwww1wwwFf..
..fXwww181wwFf..
..fXww18751wFf..
..fXww17541wFf..
..fXww15421wFf..
..fXwww121wwFf..
..fXhwwwwwwwFf..
..fFwwwwwwwwFf..
...fFFFFFFFFf...
....ffffffff....
................
"""

# Add missing 'q' to BASE_PALETTE (bright icy glass reflection)
BASE_PALETTE['q'] = BASE_PALETTE['I']


def build_palette(hex_color):
    r = tint_ramp(hex_color)
    pal = dict(BASE_PALETTE)
    pal.update({
        '0': r[0], '1': r[1], '2': r[2], '3': r[3], '4': r[4],
        '5': r[5], '6': r[6], '7': r[7], '8': r[8], '9': r[8],
    })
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
