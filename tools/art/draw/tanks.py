"""Block-space 16px tank faces. The model selects the frame, glass and inner walls by position."""
from .cast_workshop import planks, strap
from .foundry import Tile, plate, IRON, TIN, SLATE, GOLD, ENAMEL
from .pixels import WOOD, WOOD_DARK, BAND


def wooden_side():
    t = Tile()
    planks(t, 7)
    for y in (2, 12):
        strap(t, y)
        for x in (1, 13):
            t.dot(x, y, BAND, 7)
            t.dot(x, y+1, BAND, 5)
    for x in range(16):
        t.dot(x, 0, WOOD, 6 if x % 4 == 3 else 8)
        t.dot(x, 15, WOOD, 3 if x % 4 == 3 else 5)
    return t


def wooden_inside():
    # The same stave spacing continues into the tub, with no hoops inside.
    t = Tile()
    planks(t, 1, dark=2)
    for x in range(16):
        seam = x % 4 == 3
        t.dot(x, 0, WOOD, 3 if seam else 5)
        t.dot(x, 13, WOOD, 1 if seam else 2)
        t.dot(x, 14, WOOD_DARK, 6 if seam else 8)
    return t


def wooden_base():
    t = Tile()
    planks(t, 4, horizontal=True, dark=2)
    t.edge(2, 2, 14, 14, WOOD_DARK, 6, 7)
    # Only the outer two rings appear at the open rim. Mitre the corners.
    for x in range(16):
        for y in range(16):
            d = min(x, y, 15-x, 15-y)
            if d < 2:
                u = x if d in (y, 15-y) else y
                joint = u % 4 == 3 or u in (d, 15-d)
                t.dot(x, y, WOOD, 7 - d - 2*joint + int(u in (4, 9)))
    return t


def metal_side():
    # Thin casting highlights and the shadow under each cap carry around the corners.
    t = Tile(IRON, 3)
    for y, level in ((0, 6), (1, 2), (14, 5), (15, 2)):
        t.fill(0, y, 16, y+1, IRON, level)
    for x in (0, 14):
        t.fill(x, 2, x+1, 14, IRON, 5)
        t.fill(x+1, 2, x+2, 14, IRON, 2)
        t.fill(x, 2, x+2, 3, IRON, 3)
        t.fill(x, 4, x+1, 8, IRON, 7)
        t.fill(x, 12, x+1, 14, IRON, 4)
        for y in (0, 14):
            t.fill(x, y, x+2, y+2, IRON, 4)
            t.pin(x+1, y)
    t.fill(3, 0, 8, 1, TIN, 4)
    t.fill(9, 14, 13, 15, IRON, 6)
    # The panes sit behind the frame. Keep the centre clear even when stacked.
    t.a[2:14, 2:14] = 0
    for x, y, mat, tone in (
        (3, 5, SLATE, 8), (4, 4, ENAMEL, 7), (5, 3, SLATE, 7),
        (3, 7, SLATE, 7), (4, 6, SLATE, 6),
        (13, 5, TIN, 4), (12, 5, TIN, 6),
        (13, 8, GOLD, 3), (12, 8, GOLD, 5), (11, 8, GOLD, 7),
        (13, 11, TIN, 4), (12, 11, TIN, 6),
    ):
        t.dot(x, y, mat, tone)
        t.a[y, x, 3] = 255
    return t


def metal_cap():
    # Flush pipe socket. Leave the rest of the plate quiet next to a machine.
    t = plate(IRON, seed=2)
    t.circle(8, 8, 5, IRON, 2)
    t.circle(8, 8, 4, IRON, 6)
    t.fill(6, 4, 10, 5, TIN, 5)
    t.fill(6, 11, 10, 12, IRON, 4)
    t.circle(8, 8, 3, IRON, 1)
    t.circle(8, 8, 2, SLATE, 4)
    t.fill(7, 6, 9, 7, SLATE, 6)
    t.fill(7, 9, 9, 10, SLATE, 3)
    return t


def metal_inside():
    # Inward post faces map to the left and right strips. The middle is the floor/ceiling.
    t = Tile(IRON, 3)
    t.edge(2, 2, 14, 14, IRON, 2, 4)
    for x in (0, 14):
        t.fill(x, 0, x+1, 16, IRON, 4)
        t.fill(x+1, 0, x+2, 16, IRON, 2)
        t.fill(x, 3, x+1, 7, IRON, 5)
        t.fill(x, 2, x+2, 3, IRON, 1)
        t.fill(x, 13, x+2, 14, IRON, 2)
    t.fill(4, 12, 9, 13, IRON, 4)
    t.fill(9, 11, 12, 12, IRON, 4)
    return t


FACES = {
    'wooden_tank_side': wooden_side, 'wooden_tank_inner': wooden_inside,
    'wooden_tank_bottom': wooden_base, 'metal_tank_side': metal_side,
    'metal_tank_top': metal_cap, 'metal_tank_inner': metal_inside,
}
