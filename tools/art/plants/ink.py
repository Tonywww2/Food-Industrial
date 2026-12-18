"""Hard-edged drawing on the block's own 16 x 16 grid. Stamps use 0 (occlusion) to 8 (glint)."""
from functools import lru_cache

from PIL import Image, ImageDraw

from art.palette import rgb


def mix(a, b, amount):
    return tuple(round(x + (y-x)*amount) for x, y in zip(a, b))


@lru_cache(maxsize=None)
def ramp(color):
    """Nine steps, cool in shade, warm in light. Keep dark berries and pale flowers distinct."""
    if isinstance(color, tuple):
        return color
    mid = rgb(color)
    shade = mix(tuple(int(c * .22) for c in mid), (18, 22, 35), .45)
    dark = mix(mid, (12, 22, 36), .49)
    glint = mix(mid, (255, 250, 188), .85)
    light = mix(mid, (253, 234, 142), .41)
    return (shade, mix(shade, dark, .5), dark, mix(dark, mid, .55), mid,
            mix(mid, light, .48), light, mix(light, glint, .45), glint)


def colors(values):
    return tuple(map(rgb, values.split()))


# Shaded undersides and warm blade tips. Adjacent plants in a field share a value range.
GREENS = {
    'pea':    '152e20 1c4224 29592a 41762a 58952b 79b333 9acb42 bdda5b dfed92',
    'herb':   '112c24 164129 225832 34763b 499640 65af44 8ac452 b3d76a d9ed9d',
    'spruce': '13262a 163735 1e4e3f 28674c 378452 52a061 77b769 a3ce7a d0e5a7',
    'reed':   '262e19 35471d 4d6123 678026 84a132 a5bf3b c5d251 dfdf77 f4eda2',
    'sage':   '1c3031 253f3d 355b51 4f7864 6a9472 88ab7a aac689 cddd9b e5edbc',
    'forest': '112720 163c26 1e5027 31682b 478333 65a038 87b447 accd60 d2e48c',
    'lime':   '193626 284f28 426b31 609137 84b43f a2ce4a c5e261 e2ee87 f5f8b0',
    'straw':  '452b20 69411f 825721 a17123 c59730 e2b942 f5d765 ffe887 fff6bd',
    'umber':  '26171b 3c231d 553222 744927 926135 b07941 ca9554 dfb674 f7d893',
    'citron': '2c2b10 474213 5c6024 737b31 949b3e aaad4b bdc057 cdcd5d e0df8c',
}
GREENS = {name: colors(values) for name, values in GREENS.items()}
RED = colors('4c1421 731425 941520 b6251c dd361b f35120 ff762e ffa759 ffd594')
SNOW = colors('423838 625363 887584 a6a0aa c6c3be e0dbcb f4efd8 fff8e7 fffff4')
GOLD = colors('5d2d1d 843d13 ac5410 c87a10 de9710 f5b921 ffd64b ffeb7f fff6b5')


def paint(value):
    return GREENS[value] if value in GREENS else ramp(value)


class Tile:
    def __init__(self, leaf='herb', accent=RED, extra=GOLD):
        self.im = Image.new('RGBA', (16, 16))
        self.draw = ImageDraw.Draw(self.im)
        self.g, self.a, self.b = map(paint, (leaf, accent, extra))

    def stroke(self, points, level, ink=None):
        self.draw.line(points, fill=(ink or self.g)[level])

    def stamp(self, x, y, rows, ink=None, *, flip=False, bias=0, wrap=False):
        """Place authored clusters. Dots leave the layer underneath intact. Wrap only on continuous faces."""
        palette = ink or self.g
        for v, row in enumerate(rows.split('/')):
            for u, ch in enumerate(row[::-1] if flip else row):
                if ch == '.':
                    continue
                i, j = x + u, y + v
                if wrap:
                    i, j = i % 16, j % 16
                if 0 <= i < 16 and 0 <= j < 16:
                    if ch.isdigit():
                        color = palette[max(0, min(8, int(ch) + bias))]
                    elif ch in 'abcdefghi':
                        color = self.a[ord(ch)-97]
                    else:
                        color = self.b[ord(ch)-65]
                    self.im.putpixel((i, j), color)

    def ground(self, rows):
        """Centre a plant on the bottom edge. Keep its root fixed as the outer leaves unfurl."""
        lines = rows.split('/')
        width = max(map(len, lines))
        assert width <= 16 and len(lines) <= 16, rows
        self.stamp((16-width)//2, 16-len(lines), rows)
        return self.im
