"""The rubber wood door, drawn on a 16 × 32 face and cut into its top and bottom textures.

Layout from the approved reference sheet (rubber_wood_2, view A; user 2026-12-15: the door faces sampled from the
sheet did not come out square): a pale cream door, four square window panes in the upper part and six recessed
panels below, three hinges on the left edge and a lever handle on the right, as the vanilla oak door places them.
Every recess repeats one 6 × 6 cell: a shaded row and column under the frame's upper and left edges (CONVENTIONS.md
§11: recesses darkest under the top and left), the lit row and column on the far side. The window panes are holes
(the model is cut out). The wood is drawn flat, as the vanilla doors and planks are; its colours are those of the
rubber trapdoor and planks taken from the same sheet, on nine light levels.
"""
from art.palette import DOOR_IRON, RUBBER_WOOD

from .foundry import Tile
from .pixels import Ramp

RUBBER = Ramp(*RUBBER_WOOD)   # shared with the item icon (art/item_art.py)
HINGE = Ramp(*DOOR_IRON)

W, H = 16, 32
COLUMNS = (2, 8)            # the left column of each 6-wide recess
PANES = (1, 7)              # top rows of the window cells (holes 4 × 4)
PANELS = (13, 19, 25)       # top rows of the panel cells (flat 4 × 3, lit sill)
HINGES = (2, 14, 26)        # top rows of the hinges (3 rows on the left edge)


def face():
    """{(x, y): (ramp, level) or None for a hole} over the whole door, y = 0 at the top."""
    px = {(x, y): (RUBBER, 4) for x in range(W) for y in range(H)}

    def put(x, y, level, ramp=RUBBER):
        px[(x, y)] = (ramp, level)

    for y in range(H):              # the edges the door shows when it stands open: lit left, shaded right
        put(0, y, 5)
        put(W - 1, y, 2)
    for x in range(W):
        put(x, 0, 5)
        put(x, H - 1, 2)
    put(W - 1, 0, 4)
    put(0, H - 1, 3)
    for x0 in COLUMNS:
        for y0 in PANES:            # window: shaded row and column, a 4 × 4 hole, lit sill and right edge
            for x in range(x0, x0 + 6):
                put(x, y0, 3)
                put(x, y0 + 5, 5)
            for y in range(y0, y0 + 6):
                put(x0, y, 3)
                put(x0 + 5, y, 5)
            put(x0 + 5, y0, 4)
            put(x0, y0 + 5, 4)
            for x in range(x0 + 1, x0 + 5):
                for y in range(y0 + 1, y0 + 5):
                    px[(x, y)] = None
        for y0 in PANELS:           # panel: shaded row and column, flat field, lit sill and right edge
            for x in range(x0, x0 + 6):
                put(x, y0, 3)
                put(x, y0 + 4, 5)
            for y in range(y0, y0 + 5):
                put(x0, y, 3)
                put(x0 + 5, y, 5)
            put(x0 + 5, y0, 4)
            put(x0, y0 + 4, 4)
    for y0 in HINGES:               # hinge knuckles: lit on top, the lowest in shadow, a short shadow on the stile
        for k, level in enumerate((6, 4, 2)):
            put(0, y0 + k, level, HINGE)
        put(1, y0 + 2, 3)
    for x, level in ((11, 6), (12, 4), (13, 3)):   # lever handle: the bar, its rose below the left end
        put(x, 14, level, HINGE)
    put(11, 15, 2, HINGE)
    put(12, 15, 3)
    put(13, 15, 3)
    return px


def half(top):
    t = Tile()
    px = face()
    for y in range(16):
        for x in range(W):
            p = px[(x, y if top else y + 16)]
            if p is None:
                t.a[y, x, 3] = 0
            else:
                ramp, level = p
                t.dot(x, y, ramp, level)
                t.a[y, x, 3] = 255
    return t


FACES = {'rubber_door_top': lambda: half(True), 'rubber_door_bottom': lambda: half(False)}
