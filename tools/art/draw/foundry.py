"""16x pixel motifs for cast housings, instruments and functional machine fittings.

Coordinates are in the face's UV space, ranges are half open. Each swatch is an
integer stop in a nine-colour ramp. Only the material changes at tier boundaries.
"""
from .cast_steel import CASING, INSTRUMENT
from .pixels import Canvas, Ramp

IRON = Ramp(*CASING)
GOLD = Ramp(*INSTRUMENT)
TIN = Ramp('#22232f', '#393949', '#535364', '#67697a', '#858798', '#a4a5af', '#bfc1c5', '#dbdcd7', '#fff4d8')
TEAL = Ramp('#0b1c27', '#132c36', '#1f434c', '#2a6268', '#377f82', '#56aba6', '#80d7bf', '#a4f4d5', '#e2fff0')
BLUE = Ramp('#111525', '#19263b', '#273952', '#33516a', '#427394', '#568fba', '#80bde1', '#b8e8f6', '#f0fff9')
VIOLET = Ramp('#22172b', '#3b2745', '#554066', '#6b5183', '#89679d', '#ae88c8', '#d2a1da', '#f4bdeb', '#fff1ff')
FROST = Ramp('#202138', '#32344b', '#46516d', '#677a98', '#849eb6', '#a1c0d9', '#c0deef', '#e2f8ff', '#ffffff')
ENAMEL = Ramp('#292733', '#39424f', '#546071', '#748694', '#93a6ac', '#b4c2c1', '#d1d8ce', '#e6e9da', '#fffbe8')
SLATE = Ramp('#0d111f', '#191e2c', '#26303c', '#303e4d', '#415563', '#516b77', '#688897', '#87a3aa', '#b9cdc9')
COPPER = Ramp('#351820', '#53232a', '#73352e', '#964433', '#b65e41', '#d88054', '#ef9b63', '#ffbf83', '#ffdf9c')
HEAT = Ramp('#291323', '#501c24', '#842524', '#ac3421', '#e55524', '#ff862d', '#ffb835', '#ffe675', '#fff8d7')
CLAY = Ramp('#281622', '#4e2630', '#6f3433', '#864438', '#a25642', '#c17551', '#dc9163', '#f3b681', '#ffd798')
LEAF = Ramp('#1a2223', '#293936', '#425740', '#567743', '#739646', '#9db853', '#c2db6e', '#e0ec9b', '#fffbdc')
OAK = Ramp('#37212a', '#4f2d26', '#65412c', '#795133', '#906338', '#a77441', '#bf914f', '#d8aa64', '#f0ca82')


def ink(ramp, n):
    return ramp.at((n - 4) / 2)


class Tile(Canvas):
    def __init__(self, material=IRON, level=4):
        super().__init__(ink(material, level))

    def render(self):
        return self

    def dot(self, x, y, mat, n):
        self.px(x, y, ink(mat, n))

    def fill(self, x, y, r, b, mat, n):
        assert 0 <= x < r <= 16 and 0 <= y < b <= 16, (x, y, r, b)
        self.rect(x, y, r, b, ink(mat, n))

    def edge(self, x, y, r, b, mat=IRON, hi=6, lo=2):
        self.bevel(x, y, r, b, ink(mat, hi), ink(mat, lo))

    def stamp(self, x, y, rows, palette):
        for j, row in enumerate(rows):
            for i, c in enumerate(row):
                if c != '.':
                    self.dot(x+i, y+j, *palette[c])

    def pin(self, x, y, rim=IRON):
        self.dot(x, y+1, rim, 1)
        self.dot(x, y, rim, 7)

    def slats(self, x, y, r, count, mat=IRON):
        for j in range(y, y+2*count, 2):
            self.fill(x, j, r, j+1, mat, 0)
            self.fill(x, j+1, r, j+2, mat, 5)
            self.fill(x, j+1, x+2, j+2, mat, 6)
            self.dot(r-1, j, mat, 2)

    def stripes(self, x, y, count, mat=GOLD):
        self.fill(x, y, x+3*count, y+2, IRON, 1)
        for i in range(count):
            u = x+3*i
            self.fill(u+1, y, u+3, y+1, mat, 5)
            self.fill(u, y+1, u+2, y+2, mat, 3)

    def light(self, x, y, lit, mat=TEAL, length=3):
        self.fill(x-1, y-1, x+length+1, y+2, IRON, 1)
        self.fill(x, y, x+length, y+1, mat, 6 if lit else 3)
        self.dot(x, y, mat, 8 if lit else 4)
        self.fill(x, y+1, x+length, y+2, mat if lit else IRON, 3 if lit else 2)

    def window(self, x, y, r, b, lit, mat=TEAL):
        self.fill(x, y, r, b, mat, 3 if lit else 1)
        self.edge(x-1, y-1, r+1, b+1, IRON, 1, 6)
        self.fill(x, y, x+1, b, mat, 2 if lit else 0)
        self.fill(x, y, r, y+1, mat, 1 if lit else 0)
        self.fill(x+1, b-1, r, b, mat, 4 if lit else 2)
        if r-x >= 3:
            self.dot(x+1, y+2, mat, 6 if lit else 4)
            self.dot(x+2, y+1, mat, 7 if lit else 5)

    def circle(self, cx, cy, radius, mat, n, cut=None):
        """Even diameter with stepped corners, centred on the pixel boundary."""
        cut = max(1, radius//2) if cut is None else cut
        for y in range(2*radius):
            dx = max(0, cut-min(y, 2*radius-1-y))
            self.fill(cx-radius+dx, cy-radius+y, cx+radius-dx, cy-radius+y+1, mat, n)


def plate(mat=IRON, seed=0, level=4):
    t = Tile(mat, level)
    # Metal catches the light in broad broken patches. The lower lip holds a short cast shadow.
    for y in range(1, 15):
        for x in range(1, 15):
            k = (x+2*y+seed*3) % 23
            v = level + int(k in (3, 4, 5) and x+y < 21) - int(k in (14, 15, 16) and x+y > 9)
            if x == 1 or y == 1:
                v = level-1
            elif x == 14 or y == 14:
                v = level - (1 if x+y > 19 else 0)
            t.dot(x, y, mat, v)
    t.edge(0, 0, 16, 16, IRON, 6, 2)
    for x, y in ((0, 0), (0, 15), (15, 0), (15, 15)):
        t.dot(x, y, IRON, 3)
    for x in (1, 14):
        for y in (1, 13):
            t.pin(x, y)
    t.fill(3, 0, 8, 1, TIN, 4)
    t.fill(0, 3, 1, 6, IRON, 7)
    return t


def hatch(t, metal, trim, size=6, latch=True):
    t.circle(8, 8, size, IRON, 1)
    t.circle(8, 8, size-1, trim, 5)
    t.circle(8, 8, size-2, IRON, 2)
    t.circle(8, 8, size-3, metal, 5)
    t.fill(6, 9-size, 10, 10-size, trim, 7)
    t.fill(6, 6+size, 10, 7+size, trim, 3)
    if latch:
        t.fill(5, 7, 11, 10, IRON, 2)
        t.fill(6, 7, 10, 8, TIN, 6)
        t.fill(6, 8, 10, 9, TIN, 3)


def pipe(t, x, y, bottom, mat=COPPER):
    t.fill(x, y, x+4, bottom, IRON, 1)
    t.fill(x, y, x+1, bottom, mat, 4)
    t.fill(x+1, y, x+2, bottom, mat, 6)
    t.fill(x+2, y, x+3, bottom, mat, 3)
    for j in (y, bottom-2):
        t.fill(x-1, j, x+4, j+2, IRON, 2)
        t.fill(x-1, j, x+4, j+1, TIN, 4)
        t.dot(x, j, TIN, 6)


def furnace(t, mask, lit, mat=HEAT):
    """Paint the *recessed* firebed, never spill onto the frame or the arch."""
    yy, xx = mask.nonzero()
    y1 = int(yy.max())
    for y, x in zip(yy, xx):
        d = y1-y
        tongues = (1, 3, 2, 5, 3, 1, 4, 2, 1)[(x-4) % 9]
        if lit and d < tongues:
            t.dot(x, y, mat, min(8, 4+int(tongues-d)))
        elif lit:
            t.dot(x, y, mat, max(0, 3-int(d-tongues)))
        else:
            t.dot(x, y, HEAT if d <= 1 else IRON, 2 if d == 0 and x%3 else 1 if d < 2 else 0)
