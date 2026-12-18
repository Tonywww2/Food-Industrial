"""The metal ores (silver 2026-12-16, the other twelve 2026-12-17) and oil shale, drawn like the ores taken from the
approved reference sheet (04, ores 1 and 2): a grey stone ground of short one- and two-pixel runs and five mineral
specks, each lit on its upper left and shaded on its lower right, with darker stone under the lower right
(CONVENTIONS.md §11). The stone's nine greys are those of the sulfur and apatite ore textures (88–139); the specks use the
metal's ramp, shared with its raw metal and ingot icons (art/palette.py METALS). Each metal has its own stone grain and
moves the specks by a whole-pixel shift (the texture tiles, so specks crossing an edge wrap); silver keeps the original
picture. One picture on all six faces.

Oil shale is a dark rock of horizontal layers: bands of its own nine browns, thin pale streaks and a few black specks of
kerogen.
"""
from art.palette import METAL_RAMPS, METALS, OIL_SHALE

from .foundry import Tile
from .pixels import Grain, Ramp

STONE = Ramp('#585856', '#60605e', '#686866', '#6f6f6d', '#757573', '#7b7b79', '#80807e', '#858583', '#8b8b89')
SHALE = Ramp(*OIL_SHALE)

# specks: digits are the metal's levels (3 the shaded side, 5 the body, 6 and 7 the lit corner), 'd' the darkened
# stone around a speck's lower right, '.' is stone
SPECKS = """
................
...56........46.
..5765......5764
..5653d......4dd
...44dd.........
.......567......
......57665.....
......465543....
.......443dd....
...........45...
..46.......5764.
.5765.......44d.
.46653..........
..443dd.........
.........465....
..........4dd...
"""

# per metal: stone grain seed and the specks' shift (dx, dy); silver's are the original picture's
LAYOUT = {
    'silver': (1216, 0, 0),
    'nickel': (1217, 5, 3),
    'cobalt': (1218, 9, 7),
    'tin': (1219, 3, 10),
    'aluminum': (1220, 12, 5),
    'zinc': (1221, 7, 13),
    'vanadium': (1222, 2, 6),
    'rhodium': (1223, 11, 11),
    'molybdenum': (1224, 6, 2),
    'bismuth': (1225, 14, 9),
    'platinum': (1226, 4, 14),
    'tungsten': (1227, 10, 1),
    'palladium': (1228, 8, 4),
}
# levels the specks are drawn darker by: tungsten's dark grey would vanish in the stone, so its specks are near black
SPECK_SHADE = {'tungsten': 2}


def stone(seed):
    t = Tile(STONE, 4)
    grain = Grain(seed)
    for y in range(16):
        x = 0
        while x < 16:                       # stone: horizontal runs of one or two pixels, one grey each
            run = 1 + grain.next(2)
            level = (0, 1, 2, 3, 4, 4, 5, 6)[grain.next(8)]
            for i in range(run):
                if x + i < 16:
                    t.dot(x + i, y, STONE, level)
            x += run
    return t


def metal_ore(metal):
    seed, dx, dy = LAYOUT[metal]
    ramp = Ramp(*METAL_RAMPS[METALS[metal][0]])
    t = stone(seed)
    shade = SPECK_SHADE.get(metal, 0)
    for y, row in enumerate(SPECKS.strip().splitlines()):
        for x, c in enumerate(row):
            u, v = (x + dx) % 16, (y + dy) % 16
            if c == 'd':
                t.dot(u, v, STONE, 0)
            elif c != '.':
                t.dot(u, v, ramp, int(c) - shade)
    return t


def silver_ore():
    return metal_ore('silver')


# oil shale: a band level for each row (thick dark and lighter layers), streak rows and kerogen specks
SHALE_BANDS = (3, 3, 2, 1, 1, 4, 3, 2, 2, 5, 1, 1, 2, 3, 4, 2)
SHALE_STREAKS = {5: 7, 9: 8, 14: 7}


def oil_shale():
    t = Tile(SHALE, 3)
    grain = Grain(2026)
    for y in range(16):
        x = 0
        while x < 16:                       # layers: runs of two to four pixels near the row's level
            run = 2 + grain.next(3)
            level = max(0, min(8, SHALE_BANDS[y] + (-1, 0, 0, 1)[grain.next(4)]))
            for i in range(run):
                if x + i < 16:
                    t.dot(x + i, y, SHALE, level)
            x += run
        if y in SHALE_STREAKS:              # a pale streak broken in two or three places
            for x in range(16):
                if grain.next(5):
                    t.dot(x, y, SHALE, SHALE_STREAKS[y] - grain.next(2))
    for x, y in ((3, 2), (11, 4), (6, 7), (13, 11), (2, 12), (8, 15)):
        t.dot(x, y, SHALE, 0)               # kerogen specks
    return t


FACES = {f'{metal}_ore': (lambda m=metal: metal_ore(m)) for metal in LAYOUT}
FACES['oil_shale'] = oil_shale
