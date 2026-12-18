"""Branching and tufted herbs. Each profile chooses the whole habit, blade, inflorescence and pigments."""
from .ink import Tile, GOLD, SNOW, RED
from .motifs import flower, sprig, seedling

# Terminal centres and branch height. Coordinates are tied to the mature blossom, not its top left.
HABITS = {
    'spire': [(7,3), (3,7), (12,6)],
    'tower': [(8,3), (4,9)],
    'spray': [(4,4), (11,3), (8,8)],
    'low': [(4,8), (11,6)],
    'fork': [(4,5), (11,4)],
    'wide': [(3,6), (8,3), (13,8)],
    'crown': [(7,4)],
    'wisp': [(3,8), (6,4), (10,6), (13,3)],
    'tuft': [(4,7), (8,5), (12,8)],
    'thin': [(2,5), (7,3), (12,4)],
    'short': [(7,7)],
    'spires': [(4,6), (7,3), (11,5)],
    'candelabra': [(3,6), (6,3), (11,4), (13,8)],
    'raceme': [(7,2), (10,7), (5,10)],
    'tufted': [(5,5), (11,3), (10,9)],
    'dome': [(3,7), (8,5), (12,8)],
    'arching': [(4,8), (9,3), (13,6)],
    'rosette': [(5,8), (9,6), (12,10)],
    'upright': [(4,5), (8,3), (12,5)],
}

# Empty blooms are deliberate for leaf crops.
PLANTS = {
    'alfalfa': ('tuft','fans','spike','herb','9668bc'),
    'sesame': ('tower','blade','capsule','forest','dac48a'),
    'flax': ('thin','quill','star','sage','6194d8'),
    'black_mustard': ('spray','frill','mist','forest','ddb019'),
    'white_mustard': ('wide','lobes','mist','pea','f1d236'),
    'rape': ('spire','paddle','star','sage','f4cf14'),
    'safflower': ('wide','saw','brush','pea','ef5720'),
    'roselle': ('spire','fans','cup','forest','bc1834'),
    'marigold': ('spray','fern','double','herb','f0990c'),
    'mint': ('fork','mint','','herb',SNOW),
    'peppermint': ('tower','mint','spike','spruce','c093c7'),
    'scotch_spearmint': ('tuft','saw','bud','sage','cdacce'),
    'spearmint': ('spray','saw','wand','herb','d6bedd'),
    'lemon_balm': ('low','round','','pea',SNOW),
    'patchouli': ('crown','mint','wand','forest','d6cad7'),
    'basil': ('crown','round','','herb',SNOW),
    'stevia': ('wide','oval','mist','herb',SNOW),
    'perilla': ('spray','lobes','','763c61','a46075'),
    'thyme': ('tuft','tiny','mist','forest','ca97b8'),
    'summer_savory': ('thin','needle','bud','pea','dabbdc'),
    'winter_savory': ('low','scale','mist','spruce',SNOW),
    'tarragon': ('wisp','blade','','pea','a9bc72'),
    'rosemary': ('arching','needle','bell','sage','8298d8'),
    'chicory': ('wide','frill','star','forest','6a91df'),
    'sweet_fennel': ('spray','fern','umbel','reed','e3c038'),
    'fennel': ('fork','quill','umbel','sage','cdba32'),
    'cumin': ('dome','fern','mist','pea','e7d7bf'),
    'anise': ('crown','fans','umbel','herb',SNOW),
    'caraway': ('low','fern','umbel','forest','efddd5'),
    'coriander': ('fork','fans','mist','herb','f5efcf'),
    'dill': ('wide','fern','umbel','herb','e2d64c'),
    'indigo_plant': ('raceme','long','wand','herb','d88499'),
    'clary_sage': ('spire','round','bell','sage','b889cb'),
    'rose_geranium': ('tuft','lobes','star','pea','e77c97'),
    'crimson_glory_rose': ('fork','saw','rose','forest','a81131'),
    'ambrette': ('crown','lobes','cup','herb','efc758'),
    'lavender': ('spires','needle','spike','sage','8861c9'),
    'lavandin': ('wisp','blade','wand','sage','7961b7'),
    'tuberose': ('raceme','blade','bell','pea',SNOW),
    'sweet_violet': ('low','heart','star','forest','8141bb'),
    'saffron': ('tuft','quill','cup','herb','aa76df'),
    'marjoram': ('low','pair','cone','sage','cb8dab'),
    'chrysanthemum': ('tufted','frill','double','forest',SNOW),
    'roman_chamomile': ('tuft','fern','daisy','pea',SNOW),
    'coreopsis': ('fork','spire','daisy','herb','f6b907'),
    'german_chamomile': ('wide','fern','daisy','herb',SNOW),
    'immortelle': ('tuft','quill','button','sage','f7ba21'),
    'jambu': ('low','oval','button','forest','f9bc25'),
    'canadian_fleabane': ('spire','spire','mist','pea',SNOW),
    'evening_primrose': ('tower','long','star','herb','f9d43c'),
    'yucca': ('crown','blade','bells','sage','f0eacd'),
    'nutgrass': ('spray','quill','brush','pea','a9693e'),
    'palmarosa': ('thin','blade','brush','reed','c78b67'),
    'orris': ('fork','blade','lily','sage','9764cf'),
    'katemfe': ('short','broad','cup','forest','d43925'),
    'valerian': ('candelabra','fern','umbel','herb','dfaec4'),
    'gentian': ('tower','broad','crown','forest','e4b42a'),
    'asafoetida': ('crown','fern','umbel','sage','deb844'),
    'galbanum': ('fork','fern','umbel','reed','cdaa4a'),
    'opoponax': ('tufted','fans','umbel','sage','de9e46'),
    'sand_sagebrush': ('tuft','needle','cone','sage','ad9651'),
    'davana': ('spray','scale','button','sage','d9b562'),
    'wormwood': ('arching','fern','bead','sage','cbaf5c'),
    'rue': ('low','fans','star','sage','e0bc16'),
    'damiana': ('tuft','pair','star','forest','f4c115'),
    'rabdosia': ('raceme','saw','bell','herb','a788d8'),
    'conehead_thyme': ('low','needle','cone','forest','c07cad'),
    'spanish_sage': ('spray','paddle','spike','sage','8688d8'),
    'pennyroyal': ('tuft','oval','bell','herb','af7fc3'),
    'hyssop': ('upright','needle','wand','forest','5263ce'),
    'spike_lavender': ('spire','quill','spike','sage','9d81d7'),
    'horehound': ('fork','mint','bells','sage','e8e5d9'),
    'sage': ('wide','paddle','','sage','849ad9'),
    'mexican_oregano': ('tuft','mint','bud','forest',SNOW),
    'dittany_of_crete': ('low','round','bell','sage','d096a5'),
    'red_clover': ('rosette','fans','double','herb','d55492'),
    'tragacanth': ('tufted','fern','bells','sage','e8e1b5'),
    'marshmallow': ('arching','lobes','cup','herb','ecaac4'),
}

TUFTS = {
    'citronella': ('reed', 'blade', (11, 6, 8, 5, 9, 8, 12)),
    'vetiver': ('herb', 'blade', (10, 5, 7, 4, 5, 6, 9)),
    'aloe': ('sage', 'paddle', (12, 9, 8, 6, 10, 8, 13)),
    'candelilla': ('sage', 'needle', (8, 4, 9, 5, 6, 4, 11)),
}


# A dense stand of thin upright blades (lemongrass: reference sheet I55_crops_bushes_trees, row 2, plant 4, user
# 2026-12-15). Each blade: root x, tip x, height when ripe, row of the bend (counted from the root), depth (0 behind,
# a shade darker; 1 in front). Listed back to front; a stage shows the first STAND_COUNT blades at STAND_SCALE of
# their height.
STANDS = {
    'lemongrass': ('citron', (
        (8, 9, 15, 9, 0), (4, 3, 13, 6, 0), (11, 13, 14, 7, 0), (2, 1, 11, 5, 0),
        (6, 5, 14, 8, 1), (9, 11, 15, 10, 1), (13, 14, 12, 6, 1), (5, 7, 12, 7, 1), (3, 4, 9, 4, 1),
        (11, 10, 10, 5, 1), (7, 6, 10, 6, 1),
    )),
}
STAND_COUNT = (4, 6, 9, 11)
STAND_SCALE = (0.32, 0.55, 0.8, 1.0)


def stand(name, stage):
    """Each blade climbs straight to its bend, then leans towards its tip; dark at the root, pale towards the tip,
    the tip itself catching the light once the stand is grown."""
    green, rows = STANDS[name]
    t = Tile(green)
    for root, tip, height, bend, depth in rows[:STAND_COUNT[stage]]:
        top = 16 - max(2, round(height * STAND_SCALE[stage]))
        knee = 15 - round((15 - top) * bend / height)
        path, x = [], root
        for y in range(15, top - 1, -1):
            aim = root if y >= knee else round(root + (tip - root) * (knee - y) / max(1, knee - top))
            x += max(-1, min(1, aim - x))     # a pixel aside per row at most, so short blades stay joined
            path.append((x, y))
        for i, (x, y) in enumerate(path):
            level = 1 + round(4.6 * i / max(1, len(path) - 1)) + 2 * depth
            if i == len(path) - 1 and stage >= 2:
                level += 1
            t.im.putpixel((x, y), t.g[max(0, min(8, level))])
    return t.im


def blades(name, stage):
    green, blade, tips = TUFTS[name]
    t = Tile(green)
    for i in [0,6,1,5,2,4,3]:
        if abs(i-3) > stage+1:
            continue
        x = 5+i
        y = 15 - round((15-tips[i])*(stage+1)/4)
        side = 1 if i > 3 else -1
        u = x if name == 'candelilla' else x+side
        t.stroke([(x,15), (u,y)], 2 + i%3)
        sprig(t, u, y+1, side, blade if stage else 'needle', (i%3)-1)
        if name == 'aloe':
            t.stroke([(x+1,15), (u+1, y)], 3)
            t.stroke([(x,14), (u,y)], 5)
    if stage >= 2:
        for side in (-1, 1):
            sprig(t, 8, 15, side, 'paddle' if name == 'aloe' else 'silk', 1)
    if stage > 0:
        if name == 'candelilla':
            t.stamp(7,10-stage*2,'65/54/43/43/42/32')
            if stage == 3:
                t.stamp(10, 6, '6..5/54.4/.543/.432/..32')
                t.stamp(4, 5, '6./54/43/42/42/31')
        elif name == 'aloe':
            t.stamp(6,12-stage*2,'..7./.65./.754/.543/6432/542./32..')
        else:
            y = 12-stage*2
            if name == 'vetiver':
                t.stamp(6,y,'...6./6.54./5.43./.5435/.4343/..32.')
                sprig(t,7,14,-1,'blade')
            elif name == 'citronella':
                t.stamp(6,y,'..654/.54.3/.43../43.../32...')
                sprig(t,8,14,1,'quill',1)
            else:
                t.stamp(4,y,'65.../54..6/.434./.43../.32..')
    return t.im


def herb(name, stage):
    habit, leaf, head, green, pigment = PLANTS[name]
    t = Tile(green, pigment)
    tips = HABITS[habit]
    if stage == 0:
        return seedling(t, name)
    # Draw behind the blossoms first. Leave room between laterals, especially on the four-plane crop model.
    buds = []
    for j, (x, y) in enumerate(tips):
        if stage == 1 and j > 1:
            continue
        if stage != 3:
            x = 7+round((x-7)*stage/3)
            y = 15-round((15-y)*(.42 if stage == 1 else .75))
        side = -1 if x < 7 else 1
        root = 7 + max(-2,min(2, x-7))
        bend = (root+x)//2
        mid = (y+15)//2
        t.stroke([(root,15),(bend,mid),(x,y)], 3+(j%2))
        if mid < 13:
            sprig(t, bend, mid+1, -side, leaf, -1)
        if len(tips) < 3 or leaf in ('needle','tiny','scale','quill'):
            sprig(t, bend, mid+2, side, leaf)
        if not head:
            sprig(t, x, y+2, -side, leaf, 1)
            sprig(t, x, y+3, side, leaf)
        elif stage == 3 and mid-y >= 4 and len(tips) < 3:
            sprig(t, x, y+4, -side, 'pair')
        buds.append((x,y))
    for side in (-1,1):
        sprig(t, 7 if side < 0 else 8, 15, side, leaf, -1)
        if stage >= 2:
            sprig(t, 7, 13+(side > 0), side, leaf, 0)
    if name in ('rosemary','indigo_plant','marigold','black_mustard','cumin','dill') and stage < 3:
        sprig(t, 7, 12, -1, 'spire' if name == 'rosemary' else 'pair', 1)
    if name in ('tuberose','hyssop','lavandin','spike_lavender','rosemary'):
        sprig(t, 8, 14, 1, 'blade', 1)
        sprig(t, 6, 14, -1, 'needle')
    if name == 'valerian' and stage == 1:
        sprig(t, 7, 12, -1, 'fans')
    if name in ('yucca', 'orris', 'saffron', 'nutgrass', 'palmarosa'):
        for x in (4,6,9,11):
            t.stroke([(x,15),(x+(1 if x>7 else -1), 13-stage*2+x%3)], 4+(x%2))
    for j, (x,y) in enumerate(buds):
        if stage == 3 and head:
            flower(t,x,y,head,t.a, -1 if j == 1 and len(tips) > 2 else 0)
            if name in ('jambu','saffron','ambrette','roselle'):
                t.stamp(x-1,y-1,'54' if name != 'saffron' else '5.4/.4.',RED)
            if name == 'sesame':
                t.stamp(x+1,y+2,'56/43/.3', t.a)
        elif head and stage == 2:
            if head in ('bell','spike','wand','bells','cone','capsule'):
                t.stamp(x-1, y-1, '.f./.e5/432')
            elif head in ('umbel','mist','bead','brush'):
                t.stamp(x-1, y, '6.5/.43')
            else:
                t.stamp(x-1, y, '.f./654/.3.')
        elif head:
            t.stamp(x-1, y, '54')
    if name == 'perilla' and stage >= 2:
        t.stamp(5,9,'6..75/.6754/.5432/53.2./32...')
    elif name == 'tarragon' and stage >= 2:
        sprig(t, 6, 13, -1, 'quill', 1)
        sprig(t, 7, 11, 1, 'blade', 1)
    return t.im
