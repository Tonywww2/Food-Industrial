"""Leaf types and fruit silhouettes for the orchard and wild trees."""
from .ink import Tile, GREENS, mix, paint, rgb
from .motifs import sprig, fruit, flower, LEAF as LEAF_BRUSH

# Each collection shares a brush and canopy grain, not a finished recolour.
LEAVES = {
    'round': 'bayberry jujube fig gum_ghatti cascarilla amyris bitter_almond apricot mate',
    'lobes': 'mulberry hawthorn sugar_maple mountain_maple oriental_sweetgum karaya',
    'saw': 'ume quillaja cascara black_cherry american_chestnut tallow_tree peach',
    'fan': 'papaya carnauba',
    'palm': 'oil_palm coconut',
    'fern': 'tamarind carob honeylocust pagoda_tree peruvian_pepper mimosa gum_arabic frankincense myrrh copaiba catechu',
    'long': 'broadleaf_peppermint blue_gum tea_tree cajeput michelia ylang_ylang cananga sandalwood massoia',
    'fir': 'thuja torreya chinese_cypress pine balsam_fir',
    'spade': 'kola nutmeg camphor elemi balata rubber jelutong quassia benzoin',
    'pair': 'longan walnut guaiac hickory rosewood tolu peru_balsam angostura malania',
    'paddle': 'star_anise clove bay_laurel pimento west_indian_bay cinchona ceylon_cinnamon cassia sorva sapodilla',
    'oval': 'fingered_citron pummelo lemon bergamot daidai bitter_orange mandarin tangerine tangelo yuzu orange grapefruit lime osmanthus',
}
LEAF = {name: key for key, names in LEAVES.items() for name in names.split()}
CROPS = {
    'mulberry': 'grape', 'bayberry': 'berry', 'coconut': 'oval', 'oil_palm': 'cluster',
    'tamarind': 'bean', 'carob': 'snap', 'honeylocust': 'pod', 'tallow_tree': 'bead',
    'malania': 'nut', 'star_anise': 'split', 'hawthorn': 'berry', 'ume': 'plum',
    'nutmeg': 'oval', 'jujube': 'hip', 'fingered_citron': 'split', 'pummelo': 'apple',
    'lemon': 'citron', 'bergamot': 'plum', 'torreya': 'nut', 'longan': 'cluster',
    'bitter_orange': 'plum', 'daidai': 'apple', 'kola': 'bulb', 'peruvian_pepper': 'cluster',
    'pimento': 'bead', 'mandarin': 'plum', 'tangerine': 'plum', 'apricot': 'plum',
    'bitter_almond': 'nut', 'tangelo': 'oval', 'yuzu': 'plum', 'walnut': 'nut',
    'orange': 'apple', 'papaya': 'drop',
    # 2026-12-17: the grapefruit is as big and round as the pummelo, the lime small and round
    'grapefruit': 'apple', 'lime': 'plum',
}
FLOWERS = {
    'clove': 'brush', 'michelia': 'lily', 'ylang_ylang': 'star', 'cananga': 'cup',
    'osmanthus': 'mist', 'pagoda_tree': 'bells', 'bitter_orange': 'star', 'mimosa': 'button',
}
PIGMENTS = {
    'fern':'pea', 'long':'sage', 'round':'herb', 'palm':'forest', 'fir':'spruce', 'fan':'pea',
    'oval':'forest', 'saw':'pea', 'spade':'forest', 'pair':'herb', 'paddle':'spruce', 'lobes':'pea',
}
BRANCHES = [
    [(6,5), (10,7), (5,9), (11,11)],
    [(9,5), (5,7), (11,9), (6,11)],
    [(7,6), (11,8), (4,8), (8,10)],
    [(8,5), (4,8), (10,9), (5,11)],
    [(8,6), (5,7), (10,7), (6,10), (10,11)],
]
TRUNKS = [
    [(7,15),(7,11),(8,8),(7,5)], [(8,15),(7,12),(7,10),(8,7),(8,5)],
    [(7,15),(8,13),(8,10),(7,7),(7,5)], [(8,15),(8,11),(7,10),(7,5)],
]


def palette(row):
    name = row['id']
    brush = LEAF[name]
    tint = rgb(row.get('leaves','3e7b3b'))
    family = GREENS[PIGMENTS[brush]]
    # Use the source-table green as the undertone. Keep the brighter face of the leaf warm.
    return tuple(mix(c,tint,.12 if i in (0,7,8) else .36) for i,c in enumerate(family))


def sapling(row, rng):
    name = row['id']
    leaf = LEAF[name]
    t = Tile(palette(row))
    wood = paint(row.get('bark') or 'umber')
    if leaf == 'fir':
        t.stamp(7, 3, '42/43/42/32/42/31/42/52/42/43/32/52/42', wood)
        # Open pine whorls, dense flattened scales or tiered boughs with low hanging needles.
        whorls = {'thuja': [(3,2),(5,3),(8,4),(10,4),(12,5)],
                  'torreya': [(4,3),(8,5),(11,6)],
                  'chinese_cypress': [(3,1),(5,2),(7,3),(9,3),(11,3),(13,2)],
                  'pine': [(4,3),(7,4),(11,6)], 'balsam_fir': [(3,2),(6,4),(9,5),(12,6)]}
        for y, w in reversed(whorls[name]):
            for side in (-1,1):
                length = w - (side == 1 and y%2 and w > 2)
                for i in reversed(range(length)):
                    x = 7 + (side == 1) + i*side
                    slope = (i+1)//2 if name != 'torreya' else i//3
                    if name in ('thuja','chinese_cypress'):
                        slope = -(i//2)
                    needle = '5/4/2' if i%2 else '6/4/3/1'
                    t.stamp(x,y+slope-1,needle,bias=-(side>0))
                t.stamp(x, y, '42/31', flip=side<0)
        t.stamp(6,0,'.7./.54/653/432')
        return t.im
    if leaf in ('palm','fan'):
        t.stamp(6,5,'..43/..42/.532/.431/.542/.432/542./432./532./432./321.',wood)
        heads = {'coconut':('..65.../.67454./55.3.43/3..2..2','...6654/.654.32/53.3..2/2......'),
                 'oil_palm':('.6..65./.55454./43.4.43/3..2..2','..765.5/.643.43/553.32./42.2...'),
                 'papaya':('..6.65./.65454./5654532/23.42.2','...6.65/.646453/454532./32.2...'),
                 'carnauba':('6.6..6./564.65./.65443./..432..','..6..65/5.6.543/454543./.342...')}
        for i,side in enumerate((-1,1)):
            t.stroke([(8,7),(8+side*4,3)],4)
            t.stamp(1 if i==0 else 8,1+i,heads[name][0],flip=bool(i))
            t.stamp(1 if i==0 else 8,5+i,heads[name][1],flip=not i,bias=-i)
        t.stamp(6,2,'.65./.54./.443/5432/432.')
        return t.im
    stem = rng.choice(TRUNKS)
    ends = rng.choice(BRANCHES)
    t.stroke(stem, 2, wood)
    t.stroke([(x-1,y) for x,y in stem], 5, wood)
    t.stamp(stem[0][0]-1,13,'53/42/31', wood)
    # Keep a length of the stem visible between the pairs, with a shaded rear leaf.
    for j,(x,y) in enumerate(ends):
        side = -1 if x<8 else 1
        y += rng.choice([-1,0,0,1])
        if j >= 2:
            y = min(13,y+1)
        t.stroke([(7,y+2),(x,y)], 3, wood)
        if j < 2:
            sprig(t,x,y+1,-side,'scale',-2)
        tip = leaf if j < 3 else rng.choice(('pair','scale',leaf))
        w = len(LEAF_BRUSH[tip].split('/')[0])
        anchor = max(w-1,min(16-w,x-side))
        sprig(t,anchor,y,side,tip,0 if j<2 else -1)
        if j == 0:
            sprig(t,7,y+1,-side,leaf,1)
        elif j == 1 or leaf == 'fern':
            sprig(t,x,y+1,-side,'pair',0)
    return t.im


# Cluster stamps wrap across both seams. The negative space between overlapping twigs is transparent.
CLUSTERS = {
    'fir': ('..5.4./.64532/454232/32.21.', '.4.65./54432./.43432/.2.21.'),
    'fan': ('.5.65./.45543/54332./.322..','...6.5/.55443/44332./.32...'),
    'palm': ('...65./..5432/.54.32/43.2..','..6.5./.54543/432.32/.2....'),
    'long': ('...65./.65443/54332./.21...', '..65../.54332/43.2..'),
    'round': ('.565./65443/54332/.321.', '..65./.6543/.5432/..22.'),
    'lobes': ('..5.6./.64543/544332/.32.2.', '.65.5./554432/.4332./..2.1.'),
    'saw': ('..6.5/.5543/54332/.322.', '..65./.54.3/45332/32.2.'),
    'fern': ('..5.65/65.44./.443.3/32.2..','...56./.54.4./443.32/.2.1..'),
    'spade': ('...65/.6544/55432/.432./..2..', '..65./.6543/54432/.322.'),
    'pair': ('.65.5/54354/.2.32', '..65./.5432/54.2./32...'),
    'paddle': ('...65/..654/.5432/432..','..54./.6543/.432./.32..'),
    'oval': ('..65./.6543/54332/.22..','..65./.5543/4432./32...'),
}


TIPS = {
    'fir': '5.6./.54./43.4/.2.2', 'fan': '6.5.6/55443/.432./..2..',
    'palm': '...65/..553/.43.2/32...', 'long': '...665/.65432/432...',
    'round': '.65./6543/5422/.21.', 'lobes': '..6.5/65454/.5432/..21.',
    'saw': '.6.5/5653/.432/32..', 'fern': '5.65./.5435/43.32/.2...',
    'spade': '..65/.654/5432/32..', 'pair': '65.6/4354/.32.',
    'paddle': '...6/..65/.543/432.', 'oval': '..65/.654/5432/32..',
}


def banding(tile):
    """Penalise repeated bands of bright leaf tips and long runs of sky on a tiled canopy."""
    values = {rgb:level for level,rgb in enumerate(tile.g)}
    light = [[0]*16 for _ in range(6)]
    holes = [[0]*16 for _ in range(6)]
    for y in range(16):
        for x in range(16):
            px = tile.im.getpixel((x,y))
            level = values.get(px[:3], 3)
            for i,k in enumerate((x,y,x+y,x-y,x+2*y,x-2*y)):
                light[i][k%16] += level
                holes[i][k%16] += px[3] == 0
    contrast = sum((max(line)-min(line))**2 for line in light)
    gaps = sum(max(line)**2 for line in holes)
    return contrast + gaps*16


def canopy(row, rng):
    # Stable candidates from the same species seed, independent of batch order.
    return min((leaf_layer(row, rng) for _ in range(5)), key=banding)


def leaf_layer(row, rng):
    leaf = LEAF[row['id']]
    t = Tile(palette(row))
    a,b = CLUSTERS[leaf]
    # Dark interlocking twigs in the interior, split into irregularly spaced bunches.
    for y in range(0,16,3):
        offset = rng.randrange(4)
        for x in range(offset,offset+16,4):
            t.stamp(x,y+rng.randrange(-1,2),rng.choice((a,b)),bias=-2,flip=rng.choice((True,False)),wrap=True)
    # Distribute reflected light in patches. Each patch continues into the adjacent tile.
    pattern = rng.choice((
        [(1,1),(7,0),(12,4),(4,6),(10,10),(0,12),(6,14)],
        [(0,3),(8,1),(5,7),(13,7),(0,10),(9,12),(14,15)],
        [(2,2),(9,0),(13,6),(6,5),(1,9),(9,11),(4,14)]))
    dx,dy = rng.randrange(16),rng.randrange(16)
    for j,(x,y) in enumerate(pattern):
        x,y = x+dx+rng.randrange(-1,2),y+dy+rng.randrange(-1,2)
        flip = rng.choice((True,False))
        t.stamp(x-2,y+rng.choice((1,2,3)),b,flip=not flip,wrap=True,bias=-1)
        t.stamp(x+2,y+rng.choice((1,2,3)),a,flip=flip,wrap=True,bias=-1)
        t.stamp(x,y,a if j%3 else b,flip=not flip,wrap=True,bias=0 if j%4 else 1)
        if j%2 == 0:
            t.stamp(x+2,y+1,TIPS[leaf],flip=flip,wrap=True)
    # Break up wide gaps with a dark twig before cutting skylights into the undergrowth.
    for y in range(16):
        for x in range(16):
            if not any(t.im.getpixel(((x+i)%16,(y+k)%16))[3] for i in range(2) for k in range(2)):
                t.stamp(x,y,'32/2.',wrap=True)
    dark = [(x,y) for y in range(16) for x in range(16) if t.im.getpixel((x,y))[:3] in t.g[:3]]
    rng.shuffle(dark)
    left = 13 if leaf in ('fir','fern','pair','palm') else 8
    for x,y in dark:
        if all(t.im.getpixel(((x+i)%16,(y+k)%16))[3] for i,k in ((0,-1),(-1,0),(1,0),(0,1))):
            t.im.putpixel((x,y),(0,0,0,0))
            left -= 1
            if not left:
                break
    return t


def harvest(t, row, flowering, rng):
    name = row['id']
    positions = rng.choice([[(4,3),(12,5),(6,10)],[(10,2),(3,6),(11,10)],[(3,2),(11,4),(7,10)],
                            [(7,3),(12,9),(3,9)],[(10,5),(3,2),(5,10)]])
    if flowering:
        for j,(x,y) in enumerate(positions):
            bloom = FLOWERS[name]
            if j == 1 and bloom in ('star','button','lily','cup'):
                bloom = 'bud'
            flower(t,x,y+1,bloom,paint(row['bloom']),-1 if j == 1 else 0)
    else:
        motif = CROPS[name]
        pigment = paint(row['colour'])
        if name in ('walnut','malania','ume','torreya','bitter_almond','star_anise'):
            pigment = tuple(mix(c,(255,228,137),a) for c,a in
                            zip(pigment,(0,0,0,0,0,.28,.38,.43,.48)))
        # Stalk, fruit, then one short overlapping leaf. Keep most of the fruit exposed.
        for j,(x,y) in enumerate(positions):
            t.stamp(x-1,y-2,'43/32')
            if j == 1:
                # One smaller fruit recedes into the crown. Preserve the two full fruit silhouettes.
                young = {'citron':'plum','apple':'plum','plum':'berry','oval':'nut','grape':'cluster',
                         'split':'hip','drop':'hip','cluster':'berry','nut':'berry','bulb':'nut',
                         'pod':'snap'}.get(motif,motif)
                shaded = tuple(mix(c,t.g[3],.23) for c in pigment)
                fruit(t,x,y+1,young,shaded,-1)
                t.stamp(x-2,y,'..65/.43.')
                continue
            fruit(t,x,y,motif,pigment,-1 if j == 2 else 1)
            if motif in ('bead','berry'):
                fruit(t,x+2,y+2,'berry',pigment)
                fruit(t,x-1,y+3,'bead',pigment, tone=-1)
            elif motif in ('bean','snap','pod'):
                fruit(t,x+2,y+1,'snap',pigment, -1, 1)
            elif name == 'fingered_citron':
                t.stamp(x-2,y+3,'64545/5.4.3/3.3..',pigment)
            t.stamp(x-2,y-1,'653./..3.' if j==0 else '..65/.43.')
    return t.im
