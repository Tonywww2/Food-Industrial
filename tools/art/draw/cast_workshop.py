"""Workshop joinery, furnaces, stonework and copper vessels. North is the working face."""
from . import crafts, kilns
from .foundry import Tile, furnace, IRON, TIN, HEAT, GOLD, FROST, BLUE, TEAL, ENAMEL
from .pixels import (STONE, BRICK, KILN, MORTAR, KILN_MORTAR, COPPER, BAND, PLASTER, TERRA as CLAY,
                     WOOD as OAK, WOOD_DARK, Grain)

BARRELS = ('steeping_vat', 'mixing_churn', 'ice_salt_freezer')
COPPERS = ('pot_still', 'seawater_pump')
CABINETS = ('screw_press', 'noodle_press', 'meat_grinder', 'filling_sealer')


def planks(t, seed, horizontal=False, dark=0):
    """Four tight staves. Break short grain marks along the boards, never across a join."""
    g = Grain(53 + seed)
    for i in range(4):
        off = i*4
        tone = 6 - dark - int((i + seed) % 3 == 0)
        knot = 2 + g.next(11)
        for y in range(16):
            seam = tone - (1 if horizontal or i == 3 else 2) - int(g.next(5)==0)
            row = [tone + int(g.next(4)>0), tone - int(knot <= y < knot+3),
                   tone - int(y == knot+1 or g.next(9)==0), seam]
            for dx, value in enumerate(row):
                x = off+dx
                t.dot(y if horizontal else x, x if horizontal else y, OAK, value)


def strap(t, y):
    g = Grain(359 + y)
    for x in range(16):
        t.dot(x, y, BAND, 6 if g.next(3) else 5)
        t.dot(x, y+1, BAND, 3 if g.next(4) else 4)
        t.dot(x, y+2, OAK, 4 if x%4 != 3 else 3)


def lid(t, seed, inset=2):
    """Warm end-grain rim around a tightly fitted horizontal lid."""
    planks(t, seed)
    boards = Tile()
    planks(boards, seed+4, True)
    for y in range(inset, 16-inset):
        step = max(0, 3-min(y-inset, 15-inset-y))
        lo, hi = inset+step, 16-inset-step
        t.a[y,lo:hi] = boards.a[y,lo:hi]
        t.dot(lo-1, y, OAK, 3)
        t.dot(hi, y, OAK, 4)
    for y in (inset-1, 16-inset):
        t.fill(inset+2, y, 14-inset, y+1, OAK, 4)


def bricks(seed, burnt=False):
    mat, mortar = (KILN, KILN_MORTAR) if burnt else (BRICK, MORTAR)
    t = Tile(mortar, 3)
    for row in range(4):
        y = row*4
        for x in range(16):
            u = x+row*4+(seed%2)*2
            dx = u%8
            c = (u//8+row+seed)%3+3+int(burnt)
            if dx == 7:
                t.fill(x, y, x+1, y+3, mortar, 4+(row%2))
                continue
            t.dot(x, y, mat, c+1+(dx in (1, 2) and c<6))
            t.dot(x, y+1, mat, c+(dx==0)-(dx==6))
            t.dot(x, y+2, mat, c-1-(dx==6))
            t.dot(x, y+3, mortar, 5 if dx in (1, 2, 5) else 4)
    return t


def stone(seed):
    t = Tile(STONE, 4)
    for i in range(4):
        y = i*4
        for x in range(16):
            k = (x+i*4+seed*2)%8
            if k == 7:
                t.fill(x, y, x+1, y+4, STONE, 1)
            else:
                t.dot(x, y, STONE, 6+(k==1))
                t.dot(x, y+1, STONE, 4+(k < 2))
                t.dot(x, y+2, STONE, 3+(k in (1, 2, 3)))
                t.dot(x, y+3, STONE, 2)
    return t


def mill(face, lit):
    t = stone(1)
    if face == 'top':
        for r, n in ((8, 2), (7, 6), (6, 4), (5, 3), (4, 5), (3, 4), (2, 1)):
            t.circle(8, 8, r, STONE, n)
        for x, y in ((6, 2), (3, 6), (12, 8), (7, 13)):
            t.fill(x, y, x+2, y+1, STONE, 7)
        t.fill(7, 7, 9, 9, IRON, 0)
        return t
    for y, n in enumerate((6, 5, 5, 4, 4, 3, 1, 0, 6, 4, 3)):
        t.fill(0, y, 16, y+1, STONE, n)
    for x, y, w in ((0,2,3), (4,4,2), (5,1,4), (10,3,3), (12,1,2), (14,4,2)):
        t.fill(x, y, x+w, y+1, STONE, 4 if y==1 else 5)
        t.dot(x, y+1, STONE, 3)
    if face == 'front':
        t.fill(4, 10, 10, 16, WOOD_DARK, 5)
        t.fill(5, 11, 9, 15, IRON, 1)
        t.fill(5, 14, 9, 15, OAK, 4)
        if lit:
            t.fill(6, 12, 8, 15, ENAMEL, 6)
            t.fill(5, 14, 9, 15, GOLD, 8)
    return t


def kiln(mid, face, lit):
    seed = list(kilns.OPENINGS).index(mid)
    t = bricks(seed, mid=='earth_kiln')
    if mid == 'stone_mill':
        return mill(face, lit)
    if mid == 'candy_table':
        t.fill(0, 0, 16, 2, ENAMEL, 6)
        t.fill(0, 2, 16, 3, TIN, 2)
    if face == 'top':
        if mid == 'candy_table':
            t = Tile(ENAMEL, 6)
            t.edge(0, 0, 16, 16, TIN, 6, 3)
            for x,y in ((2,4),(5,3),(9,11),(11,10)):
                t.fill(x, y, x+3, y+1, ENAMEL, 5)
            t.fill(3, 13, 13, 14, TIN, 4)
        elif mid == 'brick_oven':
            t = stone(0)
            t.edge(0, 0, 16, 16, IRON, 5, 2)
            t.slats(5, 5, 11, 3)
        elif mid == 'boiling_stove':
            t.circle(8, 8, 7, IRON, 1)
            t.circle(8, 8, 6, TIN, 4)
            t.circle(8, 8, 5, IRON, 3)
            t.mask(kilns.hole(mid, 'top'), (32, 32, 41))
            t.fill(6, 9, 10, 10, IRON, 3)
        elif mid == 'drying_room':
            t.fill(3, 3, 14, 14, OAK, 4)
            t.fill(4, 4, 13, 13, IRON, 0)
        else:
            t.edge(5, 5, 11, 11, IRON, 2, 5)
            t.fill(6, 6, 10, 10, IRON, 0)
        return t
    if face == 'side':
        if mid in ('brick_oven', 'drying_room', 'boiling_stove'):
            t.fill(0, 0, 16, 1, IRON, 5)
            t.fill(0, 1, 16, 2, IRON, 2)
            for x in (1, 14):
                t.pin(x, 0)
        if mid == 'drying_room':
            t.fill(3, 3, 13, 9, OAK, 2)
            t.slats(4, 4, 12, 2, OAK)
        if mid == 'brick_oven':
            t.slats(5, 10, 11, 2)
        return t
    if mid == 'drying_room':
        t.fill(2, 1, 14, 7, OAK, 3)
        t.slats(3, 2, 13, 2, OAK)
    if mid in ('brick_oven', 'boiling_stove'):
        t.fill(0, 0, 16, 2, STONE, 1)
        t.fill(0, 0, 16, 1, STONE, 5)
        t.fill(3, 0, 8, 1, STONE, 6)
    for i, (mask, *_) in enumerate(kilns.OPENINGS[mid]['front']):
        yy, xx = mask.nonzero()
        for x,y in zip(xx,yy):
            if not mask[y-1,x]:
                t.dot(x, y-1, IRON, 2)
                t.dot(x, y-2, STONE if mid != 'earth_kiln' else KILN, 5 if x < 8 else 3)
            for dx in (-1, 1):
                if not mask[y,x+dx]:
                    t.dot(x+dx, y, IRON, 4 if dx < 0 else 2)
        furnace(t, mask, lit)
    return t


def vat(mid, face, lit):
    t = Tile()
    seed = BARRELS.index(mid)+4
    planks(t, seed)
    icy = mid == 'ice_salt_freezer'
    if face == 'top':
        if mid == 'steeping_vat':
            lid(t, seed)
            t.fill(4, 7, 6, 9, STONE, 4)
            t.dot(4, 7, STONE, 6)
            t.dot(5, 8, STONE, 1)
        else:
            t.circle(8, 8, 7, OAK, 5)
            t.circle(8, 8, 6, FROST if icy else OAK, 5 if icy else 4)
            t.mask(crafts.OPENINGS[mid]['top'][0][0], (BLUE if icy else WOOD_DARK).at(0.5))
        return t
    strap(t, 3)
    strap(t, 11)
    if icy:
        for x,h in enumerate((2,2,3,4,3,2,2,2,3,3,2,2,4,5,3,2)):
            t.fill(x, 0, x+1, h, FROST, 6+(x%4==1))
            t.dot(x,h,FROST,5)
    if face == 'front':
        if mid == 'steeping_vat':
            t.circle(8, 10, 2, BAND, 4)
        else:
            t.fill(6, 6, 10, 10, BAND, 4)
            t.fill(7, 7, 9, 9, FROST if icy else OAK, 5)
        t.fill(2, 6, 4, 8, BLUE if icy else GOLD, 7 if lit else 3)
        t.dot(2, 6, FROST if icy else GOLD, 8 if lit else 5)
    return t


def copper(mid, face, lit):
    t = Tile(COPPER, 4)
    for y in range(1,15):
        for x in range(1,15):
            k = (x + y + (2 if face=='side' else 0)) % 17
            t.dot(x, y, COPPER, 4 + int(7 <= k <= 9) - int(x >= 12 or y >= 13))
    t.edge(0, 0, 16, 16, COPPER, 6, 2)
    if face == 'top':
        t.circle(8, 8, 5, COPPER, 2)
        t.circle(8, 8, 4, COPPER, 6)
        t.circle(8, 8, 3, IRON, 0, 2)
        return t
    for y in (2,12):
        t.fill(0, y, 16, y+1, COPPER, 2)
        t.fill(0, y+1, 16, y+2, COPPER, 6)
    if face == 'flank':
        t.circle(8, 8, 4, IRON, 3)
        t.fill(6, 6, 10, 10, BLUE, 1)
    elif face == 'front':
        if mid == 'seawater_pump':
            t.window(11, 5, 13, 11, lit)
            t.fill(11, 7 if lit else 9, 13, 11, TEAL, 6 if lit else 4)
        else:
            t.fill(6, 12, 10, 14, BAND, 3)
            t.fill(7, 12, 9, 14, HEAT, 7 if lit else 3)
    return t


def crate(mid, face, lit):
    t = Tile()
    planks(t, 5+sorted(crafts.OPENINGS).index(mid) if mid in crafts.OPENINGS else 8,
           face=='top' or mid=='meat_grinder')
    t.edge(0, 0, 16, 16, BAND, 6, 4)
    for x in (1,14):
        for y in (1,13):
            t.pin(x, y, BAND)
    if face == 'top':
        if mid == 'meat_grinder':
            t.edge(2, 2, 14, 14, TIN, 6, 3)
            t.fill(3, 3, 13, 13, IRON, 1)
            t.slats(5, 6, 11, 2)
        else:
            t.circle(8, 8, 3, BAND, 5)
            t.circle(8, 8, 2, STONE, 5)
            t.fill(7, 7, 9, 9, IRON, 0)
        return t
    if face == 'side':
        t.fill(1, 3, 15, 4, OAK, 3)
        t.fill(1, 12, 15, 13, OAK, 3)
        if mid == 'screw_press':
            for x in range(3, 13):
                t.fill(x, 14-x, x+1, 16-x, OAK, 3)
                t.dot(x, 14-x, OAK, 7)
        elif mid in ('noodle_press','meat_grinder'):
            t.circle(8, 8, 3, BAND, 3)
            t.circle(8, 8, 2, STONE, 4)
            t.fill(7, 7, 9, 9, BAND, 4)
    elif mid == 'meat_grinder':
        t.circle(7, 8, 5, IRON, 1)
        t.light(11, 3, lit, GOLD, 2)
    else:
        height = {'screw_press': 13, 'noodle_press': 11, 'filling_sealer': 14}[mid]
        t.fill(2, 2, 14, height+1, IRON, 2)
        t.fill(3, 3, 13, height, OAK, 0)
        t.fill(1, 6, 2, 9, GOLD, 6 if lit else 2)
        t.dot(1, 6, GOLD, 8 if lit else 4)
    return t


def workshop(mid, face, lit):
    if face in ('inner', 'pot'):
        t = Tile(IRON, 1)
        if mid in CABINETS or mid == 'mixing_churn':
            planks(t, 1, dark=2)
        elif mid in kilns.OPENINGS and face != 'pot':
            t = bricks(2, True)
        elif mid == 'ice_salt_freezer':
            t = Tile(FROST, 5)
            t.slats(3, 5, 13, 2, BLUE)
        elif mid == 'crystallizing_tank':
            t = stone(0)
        else:
            t.edge(0, 0, 16, 16, IRON, 0, 3)
            t.fill(2, 10, 14, 12, IRON, 2)
        return t
    if mid in kilns.OPENINGS:
        return kiln(mid, face, lit)
    if mid in BARRELS:
        return vat(mid, face, lit)
    if mid in COPPERS:
        return copper(mid, face, lit)
    if mid in CABINETS:
        return crate(mid, face, lit)
    if mid=='fermentation_vat':
        if face=='top':
            t = Tile(CLAY, 5)
            t.fill(1, 1, 15, 15, CLAY, 3)
            cover = Tile()
            planks(cover, 6, True)
            t.a[2:14,2:14] = cover.a[2:14,2:14]
            return t
        t = Tile(CLAY)
        for x,c in enumerate((3,4,5,6,6,5,5,5,5,5,5,4,4,4,3,3)):
            t.fill(x, 1, x+1, 16, CLAY, c)
        for y in (2,12):
            t.fill(0, y, 16, y+2, CLAY, 2)
            t.fill(0, y, 16, y+1, CLAY, 7)
        if face=='front':
            t.stamp(6,5,['.xx.', 'x..x','x..x','.xx.'],{'x':(GOLD,7 if lit else 5)})
            if lit:
                t.fill(7, 6, 9, 8, GOLD, 8)
        return t
    if mid=='koji_room':
        t = Tile(PLASTER, 6)
        t.edge(0, 0, 16, 16, OAK, 5, 3)
        for x in (1, 14):
            t.fill(x, 1, x+1, 15, OAK, 5)
        t.fill(2, 13, 14, 15, OAK, 3)
        if face=='front':
            t.fill(4, 2, 12, 15, OAK, 3)
            for x in (5, 7, 9):
                t.fill(x, 3, x+1, 14, OAK, 5)
            t.fill(6, 4, 10, 7, IRON, 1)
            t.fill(7, 5, 9, 7, GOLD, 7 if lit else 3)
            t.fill(6, 7, 10, 8, IRON, 1)
        elif face=='side':
            t.slats(4, 4, 12, 3, OAK)
        else:
            planks(t, 3, True)
            t.edge(0, 0, 16, 16, OAK, 6, 2)
        return t
    assert mid=='crystallizing_tank'
    t = stone(0)
    t.edge(0, 0, 16, 16, OAK, 6, 2)
    if face=='top':
        t.fill(3, 3, 13, 13, TEAL, 3)
        t.circle(8, 8, 4, TEAL, 4)
        for x,y in ((4,5),(7,9),(10,6),(9,10)):
            t.fill(x,y,x+2,y+2,FROST,6)
            t.dot(x,y,FROST,8)
    else:
        for x in range(2,14):
            h = (x*5+x//3)%4+2
            t.fill(x, 1, x+1, h, FROST, 7 if lit else 6)
            t.dot(x, h, FROST, 5)
        t.fill(1, 12, 15, 14, IRON, 2)
        t.fill(1, 12, 15, 13, IRON, 4)
        if face=='front':
            t.light(9, 9, lit)
    return t
