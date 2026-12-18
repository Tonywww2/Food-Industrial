"""Brushes for sprigs, seed heads, blooms and fruit. A sprig starts at the lower left of its stamp."""
from .ink import GOLD, mix

LEAF = {
    'pair':   '...75/.5642/3431',
    'wavy':   '..565/.7654/45632/432',
    'heart':  '.66.5/57865/45632/.531./.2...',
    'mint':   '..65./.7546/64542/3531./32...',
    'spire':  '...6/..54/.53./42..',
    'blade':  '....6/...5./..54./.43../43...',
    'palm':   '....65./..66434/.553.32/43..2..',
    'arc':    '..665../.54.44./43...33/2.....2',
    'silk':   '...656/.654.3/42...2',
    'curl':   '...665./.654435/443.32./32..2..',
    'long':   '...6754/.665332/45321../2......',
    'broad':  '...6655/..77642/.665322/456321./432....',
    'round':  '..665./.75654/565432/45321./32....',
    'fern':   '....6./..5456/.5.4../.4354./454.../2.....',
    'frill':  '..6.65./.576543/635453./.64332./3432...',
    'fans':   '..7.6./.54654/65352./.5432./31....',
    'lobes':  '...55../.656.65/.465553/654442./.4323../32.....',
    'paddle': '...75/..664/.6542/.532./.42../31...',
    'quill':  '....6/..55./.43../3....',
    'needle': '...5/.54./43..',
    'scale':  '..65/5443/32..',
    'oval':   '..675/.6543/45321/32...',
    'tiny':   '.65/43.',
    'saw':    '...6.5/.56542/65532./.432../31....',
    'hook':   '.565./54.33/4...2',
    'cone':   '..54/.543/4332/32..',
    'spade':  '...65/.6754/55453/4543./32...',
}


def sprig(t, x, y, side, shape, tone=0, ink=None):
    data = LEAF[shape]
    w = len(data.split('/')[0])
    t.stamp(x if side > 0 else x-w+1, y-data.count('/'), data, ink, flip=side < 0, bias=tone)


# Terminal accents, positioned by the centre of the blossom or the top of a hanging fruit.
BLOOM = {
    'bead':   '65/43',
    'bud':    '.6./543/.2.',
    'spike':  '.7./.54/74./.36/652/.23',
    'bell':   '..7./.64./.253/752./.364/.12.',
    'wand':   '.6./.47/64./.36/53./.25/.3.',
    'brush':  '5.6.4/67553/.5432/.332.',
    'star':   '..7../.665./75346/.544./.3.3.',
    'rose':   '.765./74365/63842/45632/.321.',
    'double': '.67.5/74663/56834/45362/.231.',
    'daisy':  '.7.6./.756./75.36/.544./.2.2.',
    'button': '.66./7765/6543/.32.',
    'cup':    '6.7.5/67554/56543/.432./..3..',
    'lily':   '.6.6./.756./65456/.453./.333.',
    'crown':  '6.6.5/56564/45443/.332.',
    'umbel':  '.6..65./655.443/.3453.4/...3...',
    'mist':   '.7..6/64.74/.353.',
    'capsule':'..6./.653/.453/.343/..2.',
    'cone':   '.6./764/543/653/.43/.2.',
    'bells':  '.6.5/5434/.54./45.4/.34./..2.',
}

FRUIT = {
    'berry': '.75/642/32.',
    'bead':  '75/32',
    'plum':  '.65./7844/5432/.21.',
    'apple': '.65.5/78564/65443/44322/.221.',
    'oval':  '.65./7844/6543/5432/.21.',
    'nut':   '.65./7643/5422/.21.',
    'cluster':'74.6/3264/.532/752./31..',
    'grape': '.74.6/63574/24732/.635./.272./..3..',
    'hip':   '.5./654/543/.32',
    'cone':  '.75./6534/3762/6523/.42./.2..',
    'pod':   '.65/.54/43./54./43./.2.',
    'snap':  '..6/.54/.43/54./32.',
    'bean':  '.65/54./43./54./.33',
    'chain': '65/43/.4/64/32',
    'drop':  '.5./654/643/543/.32/.2.',
    'chili': '.64/543/43./3..',
    'cuke':  '.54./654./543./454./543./.43./..2.',
    'split': '6.65/5453/4332/.32.',
    'citron':'..5../.765./68543/45432/.321./..2..',
    'bulb':  '..6../.754./76554/65433/.323.',
    'tuber': '..65./.7654/65443/4322.',
    'root':  '.65./7543/5432/.43./.3..',
}


def accent(t, left, top, rows, pigment, tone, flip=False):
    """Let a flower or fruit shade the foliage immediately under its lower edge."""
    lines = rows.split('/')
    for i, line in enumerate(lines):
        for j, c in enumerate(line):
            x, y = left + (len(line)-1-j if flip else j), top+i+1
            if c == '.' or not (0 <= x < 16 and 0 <= y < 16):
                continue
            if i+1 < len(lines) and j < len(lines[i+1]) and lines[i+1][j] != '.':
                continue
            if t.im.getpixel((x, y))[:3] in t.g[2:]:
                t.im.putpixel((x, y), t.g[1])
    t.stamp(left, top, rows, pigment, bias=tone, flip=flip)


def flower(t, x, y, shape, pigment, tone=0):
    rows = BLOOM[shape]
    if min(pigment[5]) >= 172:
        # Pale petals need a cool lower edge against sand, sky and yellow foliage.
        pigment = tuple(mix(p, (48, 49, 81), k) for p, k in
                        zip(pigment, (0, .18, .18, .16, .11, .04, 0, 0, 0)))
    accent(t, x-len(rows.split('/')[0])//2, y-rows.count('/')//2, rows, pigment, tone)
    if shape in ('star', 'daisy', 'lily', 'cup', 'button'):
        t.stamp(x, y, '5' if shape != 'cup' else '64', GOLD)
    if shape == 'daisy':
        t.stamp(x-1, y, '653', GOLD)


def fruit(t, x, y, shape, pigment, side=1, tone=0):
    rows = FRUIT[shape]
    if max(pigment[4]) < 108 and shape in ('grape','bead','berry','cluster','drop','chain'):
        # A blue bloom on the skin keeps dark berries legible beside shaded leaves.
        pigment = pigment[:5] + tuple(mix(pigment[4], (207, 200, 251), a) for a in (.26,.42,.68,.85))
    accent(t, x-len(rows.split('/')[0])//2, y, rows, pigment, tone, side < 0)


# The first true leaf grows between two cotyledons. Each side starts at the stem.
COTYLEDONS = {
    'a': '.76/543',                 # short, cupped
    'b': '..65/.754/432.',
    'c': '.76./6543/32..',         # round
    'd': '..65/5432',
    'e': '...6/..5./.4../3...',    # narrow, raised
    'f': '..6/.54/43.',
    'g': '...65/.7543/432..',     # spreading
    'h': '..6.5/.545./432..',     # divided
    'i': '..65/.75./.43./3...',
    'j': '.65/.54/32.',
    'k': '...6/.65./43..',
    'l': '.75./6645/432.',        # lobed
    'm': '...6/..54/.54./32..',
    'n': '.6./.5./43.',
    'o': '..76./.6554/4322.',
}
# Leaf pair and, where visible, the emerging central shoot. Narrow shoots use their own drawings below.
PAIRS = {
    'napa_cabbage':'lc1', 'spinach':'gb2', 'mustard':'lh', 'red_amaranth':'ca1',
    'celery':'hk2', 'parsley':'hf1', 'red_radish':'oc', 'horseradish':'if',
    'wasabi':'co2', 'purple_sweet_potato':'cb1', 'peanut':'bc2', 'jerusalem_artichoke':'lg2',
    'ginger':'nm', 'turmeric_rhizome':'if2', 'galangal':'mi1', 'amomum':'nj1',
    'cardamom':'je', 'grains_of_paradise':'me2', 'cucumber':'og3', 'monk_fruit':'go2',
    'hops':'hl3', 'pepper':'bi2', 'bird_eye_chili':'mg1', 'castor':'cl2',
    'soybean':'ob3', 'mung_bean':'gc1', 'adzuki_bean':'oj2', 'black_soybean':'cg3',
    'broad_bean':'oo1', 'guar':'bl2', 'sesbania':'he2', 'sicklepod':'bg3',
    'fenugreek':'ch1', 'alfalfa':'ac', 'sesame':'bj1', 'flax':'ek',
    'black_mustard':'lb1', 'white_mustard':'cl3', 'rape':'jc1', 'safflower':'kh2',
    'roselle':'lo1', 'marigold':'gh3', 'mint':'cc1', 'peppermint':'bo2',
    'scotch_spearmint':'ha', 'spearmint':'jl1', 'lemon_balm':'cg2', 'patchouli':'ol1',
    'basil':'oc1', 'stevia':'jd', 'perilla':'ll3', 'thyme':'ad', 'summer_savory':'nf',
    'winter_savory':'fa', 'tarragon':'mk3', 'rosemary':'ef1',
    'angelica':'hm2', 'angelica_dahurica':'hb2', 'lovage':'gl1', 'costus':'lb',
    'chicory':'hk1', 'sweet_fennel':'eh3', 'fennel':'fe', 'cumin':'kf2', 'anise':'ch2',
    'caraway':'fh', 'coriander':'hg1', 'dill':'hh3', 'indigo_plant':'mg', 'clary_sage':'ob2',
    'rose_geranium':'ll', 'crimson_glory_rose':'bh1', 'ambrette':'ol3',
    'lavender':'en', 'lavandin':'ne2', 'tuberose':'mm1', 'sweet_violet':'ca',
    'saffron':'nn', 'marjoram':'ab', 'chrysanthemum':'hl2', 'roman_chamomile':'hf',
    'coreopsis':'ff2', 'german_chamomile':'kh3', 'immortelle':'fk', 'jambu':'ba',
    'canadian_fleabane':'fn1', 'evening_primrose':'ij', 'yucca':'em3',
    'nutgrass':'ee', 'palmarosa':'ke1', 'orris':'im2', 'katemfe':'oa',
    'gromwell':'da1', 'licorice':'hh', 'nardostachys':'kn', 'atractylodes':'hj',
    'valerian':'gh2', 'gentian':'ic1', 'asafoetida':'hi3', 'galbanum':'mh2',
    'opoponax':'la', 'sarsaparilla':'cm', 'canadian_snakeroot':'cd1',
    'sand_sagebrush':'af', 'davana':'dk', 'wormwood':'fh3', 'rue':'ah',
    'damiana':'db', 'rabdosia':'lh3', 'conehead_thyme':'fd', 'spanish_sage':'ji3',
    'pennyroyal':'aj', 'hyssop':'nk', 'spike_lavender':'fm', 'horehound':'ci1',
    'sage':'ii3', 'mexican_oregano':'bd', 'dittany_of_crete':'dc', 'red_clover':'al',
    'tragacanth':'eh2', 'marshmallow':'cl2',
}
BLADES = {
    'red_rice':        '..6..5../..4.5..6/5.434.4./.43343../...32...',
    'glutinous_paddy': '....6..../.6..5.65./..5.434../...434.../...32....',
    'barley':          '...6.../...5.5./.6.4.4./..544../...43../...32..',
    'sorghum':         '...76.../...54.65/.65453../...43.../...32...',
    'oats':            '.....6.../..65.5.../...4.4.65/.6.4354../..5443.../....32...',
    'garlic':          '....65../..6.54../..535.../...44.5./...543../...43.../...32...',
    'onion':           '...65.../..5..4../..4..3.6/...4..5./...434../....32..',
    'scallion':        '..6...../..5..65./..4..54./..3.54../...44.../...53.../...32...',
    'leek':            '..6...65/..54.54./.6.454../..543.../...54.../...32...',
    'chives':          '.....6.../..6..5.6./5.4..4.4./.434434../..3443.../...32....',
}


def seedling(t, name):
    if name in BLADES:
        return t.ground(BLADES[name])
    pair = PAIRS[name]
    for i, code in enumerate(pair[:2]):
        rows = COTYLEDONS[code]
        w = len(rows.split('/')[0])
        t.stamp(8 if i else 8-w, 14-rows.count('/'), rows, flip=not i, bias=-i)
    t.stamp(7, 14, '53/32')
    if len(pair) == 3:
        shoot = {'1': '65/43/.3', '2': '.6/.5/43', '3': '.65/.54/43./32.'}[pair[2]]
        t.stamp(7, 13-shoot.count('/'), shoot)
    return t.im
