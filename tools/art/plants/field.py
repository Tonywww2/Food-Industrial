"""Grasses, bulbs, headed greens, climbing fruit, legumes and roots."""
from .ink import Tile, GREENS, RED, GOLD, SNOW, paint
from .motifs import sprig, flower, fruit, seedling

# Rows from top to soil. 'a'–'i' marks the crop, A–I the husk.
GRAINS = {
    'red_rice': ('reed', '9f4532', '...gd.....fg.../..gefe...gefe../.gd.ed.D.d.de../.d..c.DD.C..ced/c..C.C.D.C.C..c/..gf.C.D.C.ge../.gfde.CD.Cefde./.d..c.DCDC...d./c..C.CDCDC.C..c'),
    'glutinous_paddy': ('pea', 'dfc882', '....hg...ggh.../...geef.fefeg../..gf.fedfe..gf./..f..dDCD..e.f./.e.D.CDDC.C..e./..Dgh.DC.Cge.../.DgfefCDCeefe../.df..dDDDd.fed./.d..CDCDDCD..d.'),
    'barley': ('reed', 'd49b40', '......g.g....../..h...feg..h.h./.g.g.gfefg.f.g./.fgf.efgde.fgf./.gef..gef..gef./.fgd..efd..fgd./.efd...d...efd./..d....C....d../..C....C....C..'),
    'sorghum': ('forest', 'ad4526', '.......f......./...f..fgfe....../..gfe.fedf..f../..fed.gfee.gfe./.gefedfdde.fde./..edd..cd.gfed./...c...C..eddc./...C...C...c.../...C...D...C...'),
    'oats': ('reed', 'd3ae64', '.......g......./..g...fD.g...../..Dg.f.D.Dg..g./.gD..d.Dg.e.fD./.dD.g..Dd..g.D./..D.d.DD..gd.Dg/.gD..D.D..d.DD./.d.D...D...gD../...D..D.D..D...'),
}

BULBS = {
    'garlic': ('sage', SNOW, '....5....6.../.6..4..65..../..5.35.4...5./...53354..4../.6.34453.4.../..54334345.../...534534..6./....3543345../.....4443....'),
    'onion': ('herb', 'c48346', '......6....../....6.4...5../.6..5.4..5.../..5.4.4.5..6./..4.4.444.4../...4354434.../...4353434.../....35433....'),
    'scallion': ('herb', SNOW, '....6....5.../..6.5.6..4.../..5.4.5.54.6./5.4.4.4.43.5./.54.434.434../.43.354.453../..43.44.54.../..44.54.54.../..65.65.65...'),
    'leek': ('sage', 'daebba', '...6...65..../.6.54..54..6./.5344.54..54./..543.43.543./6..44354343../.543435443..5/..4543543345./...43545444../....564544...'),
    'chives': ('pea', 'b477c2', '..6..5...6.../..5..4...5.5./5.45.46.54.4./.54354.5434../.44344.434.5./..434534434../..33443343.../...3433323...'),
}

HEADS = {
    'napa_cabbage': ('pea', 'd6ee99', '...gf..gf../.fghgfgfeg./.gfgifgidd./.efgifgiec./.defhghfd../..defifgd../..dehhgdc../...egifc.../...dfhhc..../....efe....'),
    'spinach': ('spruce', '75b741', '....ge..../.gf.ffe.../geefeed.ge/efffeeefed/.ddefgefdc/..deffedd./...dedcd../....dc....'),
    'mustard': ('herb', '8baa2e', '..ef..gg../.fgfeffef./edffeeefef/.eefegfedc/.feffgefde/..cefeefc./...cdfec../....cc....'),
    'red_amaranth': ('6c4f39', 'b92e50', '....fe..../.ee.gef.../effffeedfe/.fgegddefe/..efgedefc/ee.dfeeed./efee.eedc./.deefeed../...cddd...'),
    'celery': ('lime', 'bcd866', '...fe..fg./.gfeg.feeg/fe.eeefe.d/.d.fe.ee../..e.efed../..gedege../...feefd../...gegfd../...fgfed../....eee...'),
    'parsley': ('herb', '60aa37', '..ef..fe../.fegegffef/efgeeff.ge/.df.efg.d./..ddf.ed../.efgegdfe./deffcfeeed/...edd.d../....dd....'),
}

# The edible part breaks through the soil below a crown of leaves. Tall rhizomes unfurl in two ranks.
ROOTS = {
    'red_radish': ('pea', 'd03759', 'frill', 'bulb', 9),
    'horseradish': ('forest', 'dfc996', 'long', 'root', 12),
    'wasabi': ('spruce', '92bb47', 'heart', 'cone', 10),
    'purple_sweet_potato': ('forest', '8c4162', 'heart', 'tuber', 8),
    'peanut': ('pea', 'ca9558', 'oval', 'nut', 9),
    'jerusalem_artichoke': ('pea', 'cb925d', 'saw', 'tuber', 12),
    'ginger': ('herb', 'dcab5f', 'long', 'tuber', 11),
    'turmeric_rhizome': ('pea', 'e78916', 'broad', 'tuber', 11),
    'galangal': ('forest', 'c67246', 'paddle', 'tuber', 12),
    'amomum': ('forest', 'a34530', 'broad', 'hip', 12),
    'cardamom': ('spruce', 'abbb4b', 'long', 'drop', 11),
    'grains_of_paradise': ('forest', 'ca3824', 'paddle', 'oval', 12),
    'angelica': ('forest', 'c89b67', 'fern', 'root', 12),
    'angelica_dahurica': ('pea', 'f1d6a7', 'fans', 'root', 11),
    'lovage': ('herb', 'c89955', 'lobes', 'tuber', 12),
    'costus': ('forest', 'a77c48', 'frill', 'root', 11),
    'gromwell': ('pea', '8f3052', 'pair', 'root', 11),
    'licorice': ('herb', 'bb7e36', 'fern', 'tuber', 9),
    'nardostachys': ('sage', 'ae7b51', 'quill', 'root', 10),
    'atractylodes': ('spruce', 'a36d42', 'saw', 'tuber', 10),
    'sarsaparilla': ('forest', 'a35b33', 'heart', 'root', 12),
    'canadian_snakeroot': ('forest', '8d3842', 'round', 'tuber', 8),
}

PODS = {
    'soybean': ('pea', 'c6ab56', 'round', 'bean'),
    'mung_bean': ('herb', '739a28', 'spade', 'chain'),
    'adzuki_bean': ('pea', 'ab4631', 'paddle', 'snap'),
    'black_soybean': ('forest', '674137', 'oval', 'bean'),
    'broad_bean': ('sage', 'a8ca58', 'round', 'pod'),
    'guar': ('forest', '9fbd4c', 'saw', 'snap'),
    'sesbania': ('herb', 'ab813e', 'fern', 'chain'),
    'sicklepod': ('forest', '987633', 'oval', 'bean'),
    'fenugreek': ('pea', 'd4a73e', 'fans', 'pod'),
    'cucumber': ('forest', '80b939', 'lobes', 'cuke'),
    'monk_fruit': ('herb', '94a936', 'heart', 'oval'),
    'hops': ('herb', 'b1cf50', 'saw', 'cone'),
    'pepper': ('forest', '984032', 'spade', 'grape'),
    'bird_eye_chili': ('pea', RED, 'long', 'chili'),
    # castor (2026-12-17): palmate leaves on a stout stem, spiny capsules in a terminal cluster
    'castor': ('forest', '8a5a3a', 'lobes', 'grape'),
}


def grain(name, stage):
    leaf, seed, heads = GRAINS[name]
    t = Tile(leaf, seed, 'straw')
    if not stage:
        return seedling(t, name)
    straw = t.b if stage == 3 else t.g
    for j, x in enumerate([4, 7, 10]):
        y = [0, 10, 6, 5][stage] + (j != 1)
        tip = x + j-1
        if name == 'barley' and stage != 3:
            tip = x
            y -= 1
        elif name == 'oats' and stage != 3:
            tip += 1
            y -= j%2
        t.stroke([(x, 15), (x, 11), (tip, y)], 4+j%2, straw)
        sprig(t, x, 14+j%2, -1 if j < 2 else 1, 'quill', -1)
        if stage >= 2:
            sprig(t, x, 11-j%2, -1 if j < 2 else 1, 'blade', 0)
            sprig(t, x, 14, 1 if j < 2 else -1, 'spire', 0, straw)
        if stage == 2:
            t.stamp(tip-1, y-2, '.6./.54/.4.')
    if stage < 3:
        if name == 'red_rice':
            sprig(t, 7, 14, 1, 'silk')
            if stage == 2:
                t.stamp(2, 5, '.654/5..4')
        if name == 'sorghum':
            sprig(t, 8, 13, -1, 'long')
            sprig(t, 8, 14, 1, 'pair')
            if stage == 2:
                t.stamp(6, 3, '.6./754/543/32.', GREENS['reed'])
        if name == 'oats':
            sprig(t, 5, 13, -1, 'hook')
        if name == 'barley':
            sprig(t, 7, 13, 1, 'blade')
    if stage == 3:
        t.stamp(0, 0, heads)
        if name in ('red_rice', 'glutinous_paddy'):
            t.stamp(2, 2, '..he./.gf.d/eg..c/.d...')
            t.stamp(9, 5, 'gf..5/.fe.4/..d.3')
        elif name == 'barley':
            t.stamp(5, 2, '.hfe/.efc/.ged/.dec/.fdc/..c.')
        elif name == 'oats':
            t.stamp(7, 4, '..g./..f./.D.g/D..e/..D.')
        else:
            t.stamp(5,2,'.hfg./gdefd/.egdc/eedc./.dc..')
        t.stamp(3, 12, '4.5...6../.536.54.3/.3234532./.323.231.')
    return t.im


def bulb(name, stage):
    leaf, bulb_ink, blades = BULBS[name]
    t = Tile(leaf, bulb_ink)
    if stage == 0:
        return seedling(t, name)
    if stage == 1 and name == 'leek':
        return t.ground('..6.....65./..54...54../...54.54..6/65..454..54/.543443543./...35443.../....564..../....432....')
    if stage == 1 and name == 'garlic':
        return t.ground('...65..../...54..6./.6.44.5../.45434.65/..344553./...654.../...543.../...432...')
    if stage == 1 and name == 'chives':
        return t.ground('..6..6..5/..5..4.54/5.4.54.43/.5434344./..443543./..35343../..34432../..34332..')
    if stage == 1 and name == 'scallion':
        return t.ground('..6...5../..4..54../..45.43.6/5.43.434./.5435443./..43543../..44343../..34332..')
    if stage == 1:
        return t.ground('....6..../..6.5..5./5.4.4.54./.543454../..43543.5/...54435./...4543../...3432..')
    t.stamp(1, 4 if stage == 2 else 2, blades)
    if name == 'chives':
        for x, top in [(3, 4), (7, 2), (10, 3)]:
            t.stroke([(x, 14), (x, top+1)], 4)
            if stage == 3:
                flower(t, x, top, 'button', t.a)
        t.stamp(4, 10, '35443434/34434343/35443443/34433433/34332433/23232323')
    elif name == 'scallion':
        t.stamp(3, 11, '76.65.65/gf.76.ge/hf.gf.gf/fe.he.fe/ec.fd.dc' if stage == 3 else
                '54.54.54/54.54.54/65.65.65/76.76.76/43.43.43')
    elif name == 'leek':
        t.ground('64543/77653/hg6ec/hgfec/gffdc/fedcb' if stage == 3 else '65443/66543/ggfdc/fedcc')
    else:
        t.stamp(5, 10, '.434./.544./.543./.433./.432./..3..')
        if stage == 3:
            if name == 'garlic':
                t.ground('...fe.../.gfhfgf./hgfghfgd/gfeffeec/.ddcdc../..cbc...')
            else:
                t.ground('...ed.../..fged../.hgfefd./ghfdfedc/fgecefdc/.edcddc./..cbbb..')
        else:
            t.ground('.654./67553/.432.')
    return t.im


def head(name, stage):
    leaf, heart, pattern = HEADS[name]
    t = Tile(leaf, heart)
    if stage == 0:
        return seedling(t, name)
    for side in (-1, 1):
        sprig(t, 7, 15, side, 'round' if stage > 1 else 'pair', -1)
        if stage > 1:
            sprig(t, 7+side*2, 13, side, 'paddle', -1)
    if stage == 1:
        shape = {'parsley':'fans','celery':'fern','napa_cabbage':'paddle',
                 'spinach':'round','mustard':'frill','red_amaranth':'heart'}[name]
        sprig(t,7,14,-1,shape)
        sprig(t,8,13,1,shape,1)
        t.stamp(6, 11, '.65/453/32.')
    elif stage == 2:
        t.stamp(3, 15-pattern.count('/'), pattern.replace('g', '5').replace('f', '4').replace('e', '3'))
    else:
        t.stamp(3, 13-pattern.count('/'), pattern)
    if stage > 1:
        t.stamp(2, 12, '65..3..2.564/.454.334543./..3455432.../....2322....')
    return t.im


def roots(name, stage):
    green, accent, leaf, shape, h = ROOTS[name]
    t = Tile(green, accent)
    if stage == 0:
        return seedling(t, name)
    stem = [0, 4, h-4, h-1][stage]
    side = -1 if h%2 or name == 'grains_of_paradise' else 1
    if name in ('sarsaparilla','grains_of_paradise'):
        sprig(t,7,13,-side,'spire',1)
    if name == 'cardamom':
        sprig(t,8,13,1,'paddle')
    if stage == 1 and name in ('red_radish','wasabi','atractylodes','sarsaparilla'):
        sprig(t, 8, 14, -side, leaf, -1)
    if name == 'wasabi' and stage == 1:
        sprig(t, 7, 13, -1, 'round', 1)
    t.stroke([(7, 15), (7, 15-stem), (8, 14-stem)], 4)
    for k in range((2, 3, 5, 6)[stage]):
        y = 15-round(k*stem/6)
        x = 7 if k < 4 else 8
        if stage > 1 and k in (2, 3):
            x += side * (3 if leaf in ('heart','oval','round') else 2)
            t.stroke([(7, y+1), (x, y-1)], 3)
            y -= 1
        sprig(t, x, y, side, leaf if stage > 1 or k == 2 else 'pair', (k//2)-1)
        side *= -1
    if stage == 3:
        if name in ('jerusalem_artichoke', 'atractylodes', 'gromwell', 'nardostachys'):
            blossom = {'jerusalem_artichoke': GOLD, 'atractylodes': 'ab64a1',
                       'gromwell': SNOW, 'nardostachys': 'd299b7'}[name]
            flower(t, 8, max(2, 13-stem), 'star' if name == 'jerusalem_artichoke' else 'brush', paint(blossom))
        if name == 'turmeric_rhizome':
            sprig(t, 7, 12, -1, 'broad', 0, GREENS['reed'])
        if shape in ('tuber', 'nut', 'hip', 'drop', 'oval'):
            fruit(t, 5, 11, shape, t.a, -1, -1)
            fruit(t, 10, 10 if shape == 'drop' else 11, shape, t.a)
        else:
            fruit(t, 7, 10, shape, t.a)
        t.stamp(2, 13, '43........42/.232...323../..233332....')
        if name in ('wasabi', 'cardamom', 'amomum', 'ginger', 'turmeric_rhizome'):
            sprig(t, 7, 10, 1, 'arc', 0)
        if name in ('purple_sweet_potato', 'peanut', 'licorice', 'sarsaparilla'):
            sprig(t, 5, 13, -1, 'pair', 0)
            sprig(t, 10, 13, 1, 'pair', 1)
        if name == 'red_radish':
            t.stamp(5,11,'.54e./hgfed/fedcc/.dcb./..G..')
        if name == 'lovage':
            sprig(t, 8, 9, -1, 'fern', 1)
    return t.im


def climbing(name, stage):
    green, accent, leaf, crop = PODS[name]
    t = Tile(green, accent)
    if stage == 0:
        return seedling(t, name)
    top = [0, 10, 7, 5][stage]
    bend = -1 if crop in ('snap', 'cone', 'chain') or name == 'sicklepod' else 1
    if stage == 1:
        t.stroke([(7,15), (7,top)], 4)
        sprig(t,7,14,-bend,'scale')
        sprig(t,7,top+1,bend,'pair')
        sprig(t,7,top,-bend,leaf)
        if name == 'hops':
            t.stamp(6, 4, '..65/.5.3/.4../.35./.4..')
        if name == 'broad_bean':
            sprig(t,8,13,bend,'round',-1)
        return t.im
    t.stroke([(7, 15), (7+bend, 11), (7-bend, 8), (7, top)], 4)
    vine = name in ('cucumber','monk_fruit','hops','pepper')
    if vine:
        t.stamp(6, top-5, '..65/.5.3/.4../.35./.4..')
        sprig(t, 7, top+5, -bend, leaf, -1)
    if name == 'broad_bean':
        sprig(t,8,top+1,bend,'paddle',1)
    sprig(t, 7, top, -bend, leaf, 1)
    sprig(t, 7, top+2, bend, 'curl' if vine else leaf)
    for side in (-1, 1):
        y = top + (2 if side == bend else 4)
        x = 7+side*4
        t.stroke([(7, y+1), (x, y-1)], 3)
        sprig(t, x, y, side, 'scale' if not vine else 'pair', 0)
        if stage > 1:
            sprig(t, 7, 14+(side == 1), side, 'curl' if vine else leaf, -1)
        if stage == 2:
            flower(t, x, y, 'bud', GOLD if name in ('cucumber', 'monk_fruit') else SNOW)
        elif stage == 3:
            if name == 'bird_eye_chili':
                t.stamp(x-1, y-4, '6../54./454/.43', RED, flip=side == 1)
                t.stamp(x, y+1, '6./54/44/23', RED)
            else:
                fruit(t, x, y, crop, t.a, side)
    if stage == 3:
        sprig(t, 7, 12, bend, 'scale', 1)
        if name in ('pepper', 'hops', 'sesbania', 'soybean'):
            fruit(t, 7, 4, crop, t.a, 1, 1)
    return t.im


DRAW = {key: fn for group, fn in ((GRAINS, grain), (BULBS, bulb), (HEADS, head), (ROOTS, roots), (PODS, climbing))
        for key in group}
