"""Cross-plane shrubs. Layer branches, shadow fans and lit sprigs before placing the harvest."""
from .ink import Tile, GREENS, SNOW, paint
from .motifs import sprig, flower, fruit

# Habit, leaf, pigment and harvest motif. Dot prefixes stand for blossoms. No extra flower/fruit on leaf crops.
BUSH = {
    'gardenia': ('round', 'oval', 'forest', 'hip'),
    'blackcurrant': ('round', 'lobes', 'herb', 'cluster'),
    'sea_buckthorn': ('open', 'quill', 'sage', 'cluster'),
    'cherokee_rose': ('cane', 'saw', 'forest', 'hip'),
    'haskap': ('round', 'pair', 'spruce', 'drop'),
    'annatto': ('high', 'heart', 'forest', 'split'),
    'tara': ('open', 'fern', 'pea', 'bean'),
    'coffee': ('high', 'long', 'spruce', 'berry'),
    'murraya': ('vase', 'pair', 'forest', '.star'),
    'buchu': ('low', 'pair', 'pea', ''),
    'wintergreen': ('low', 'round', 'spruce', ''),
    'juniper': ('high', 'needle', 'sage', 'bead'),
    'vitex': ('fan', 'fans', 'herb', ''),
    'rockrose': ('open', 'oval', 'sage', ''),
    'cassie': ('vase', 'fern', 'herb', '.button'),
    'jasmine_grandiflorum': ('cane','oval','forest','.double'),
    'jasmine_sambac': ('round','round','spruce','.rose'),
    'jasmine_officinale': ('fan','pair','herb','.star'),
    'aglaia': ('high','oval','herb','.mist'),
    'wild_rose': ('arching','saw','herb','.rose'),
    'dog_rose': ('open','saw','herb','hip'),
    'boronia': ('round','needle','forest','.cup'),
    'cubeb': ('cane','spade','forest','chain'),
    'elder': ('high','fern','pea','.umbel'),
    'broom': ('vase','needle','pea','.bell'),
    'guarana': ('fan','long','forest','split'),
    'yerba_santa': ('high','paddle','sage',''),
    'sichuan_pepper': ('round','fern','pea','cluster'),
    'mountain_pine': ('low','needle','spruce',''),
    'grape': ('cane','lobes','pea','grape'),
    'tea': ('round','saw','forest',''),
    'litsea': ('round','paddle','herb','berry'),
}

# Branch tips, and the fruiting laterals they support.
HABITS = {
    'fan': ([(3,8),(7,6),(11,5),(13,10),(6,11)], [(4,7),(10,5),(11,10)]),
    'low': ([(3,11),(8,9),(12,10),(9,13),(5,13)], [(3,10),(8,9),(11,11)]),
    'round': ([(4,8),(7,5),(12,8),(10,12),(5,12)], [(4,7),(10,6),(8,10)]),
    'high': ([(7,4),(4,7),(10,8),(4,11),(12,12)], [(7,3),(4,8),(11,9)]),
    'open': ([(2,7),(6,5),(12,6),(10,11),(4,12)], [(3,6),(11,5),(8,10)]),
    'cane': ([(9,4),(4,6),(12,7),(5,11),(11,12)], [(4,6),(11,4),(9,10)]),
    'vase': ([(5,4),(11,6),(3,9),(8,10),(12,11)], [(4,4),(11,5),(7,9)]),
    'arching': ([(3,6),(10,7),(7,4),(4,11),(13,10)], [(3,6),(8,3),(11,8)]),
}


def draw(row, stage):
    name = row['id']
    habit, leaf, green, harvest = BUSH[name]
    tips, crop = HABITS[habit]
    t = Tile(green)
    wood = GREENS['umber']
    # Retain the fork above the soil line as the crown spreads.
    t.stamp(6, 12, '.54./.43./.432/3432', wood)
    ends = []
    for k,(x,y) in enumerate(tips[:(2,3,5,5)[stage]]):
        spread = (.43,.68,.93,1)[stage]
        x = 7 + round((x-7)*spread)
        y = 15-round((15-y)*spread)
        sign = -1 if x < 7 else 1
        t.stroke([(7,14),(x-sign,y+2),(x,y)], 3, wood)
        sprig(t, x, y+2, -sign, leaf, -2)
        ends.append((x,y,sign))
    for k,(x,y,sign) in enumerate(ends):
        shape = 'scale' if not stage else leaf
        sprig(t, x-sign, y+1, sign, shape, 0 if k<3 else -1)
        sprig(t, x, y, -sign, 'pair' if stage else 'tiny', 1 if k<2 else 0)
        if stage and k < 3:
            sprig(t, x-sign, y+3, sign, 'needle' if leaf == 'needle' else 'scale', -1)
    if stage == 2 and name == 'gardenia':
        for x,y in crop[:2]:
            flower(t, x,y,'star', SNOW)
    elif stage == 2 and harvest and not harvest.startswith('.'):
        for x,y in crop[:2]:
            t.stamp(x-1,y,'65./543/.21',GREENS['reed'])
    if stage == 3:
        if not harvest:
            for x,y in crop:
                sprig(t,x,y,1 if x<8 else -1,'needle' if leaf == 'needle' else 'pair',1,
                      GREENS['lime'] if green in ('herb','pea','forest') else GREENS['sage'])
        elif harvest.startswith('.'):
            for j,(x,y) in enumerate(crop):
                flower(t,x,y-1,harvest[1:],paint(row['bloom']),-1 if j==2 else 0)
        else:
            pigment = paint(row.get('colour','ed822a'))
            for j,(x,y) in enumerate(crop):
                if name == 'grape':
                    y -= 1
                fruit(t,x,y,harvest,pigment,1 if j != 1 else -1)
                if harvest in ('berry','bead'):
                    fruit(t,x+2,y+2,'bead',pigment,1,-1)
                if name == 'guarana':
                    t.stamp(x-1,y+1,'77/71',SNOW)
                t.stamp(x-1, y-1, '43.5/.32.')
    return t.im
