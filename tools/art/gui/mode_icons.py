"""Native-size cast-steel switch pictograms, drawn at one texel per GUI pixel.

Each non-empty cell is one pixel. Dots are negative space. The ink contour
occupies one more pixel on each side. Keep motifs under 10 x 10 for the
toolbar, 8 x 8 for port/plate controls and 6 x 6 for the I/O scope selectors.
A mode is addressed by its recipe ID, independent of the order on a machine.
"""
from PIL import Image, ImageColor

from art.draw.cast_steel import CASING, INSTRUMENT

# Uppercase = light, lowercase = body, digit = shadow. A warm key light,
# cool steel in shade, and coloured glass that stays legible on a brown hover.
INK = CASING[0]
PALETTE = {
    '_': INK, 'W': '#fffbea', 'S': '#dae3ec', 's': '#96a6bc', '0': '#54607b',
    'Y': INSTRUMENT[8], 'y': INSTRUMENT[7], '1': INSTRUMENT[4],
    'O': '#ffb356', 'o': '#ec7734', '2': '#a5442b',
    'R': '#ff9a89', 'r': '#ef5248', '3': '#932c41',
    'P': '#ffd3ec', 'p': '#f587bb', '4': '#b94778',
    'V': '#e1c2ff', 'v': '#ac81ee', '5': '#6545ad',
    'B': '#a6e0ff', 'b': '#519bf7', '6': '#2e51a6',
    'C': '#bcfff2', 'c': '#4ae1cc', '7': '#208788',
    'G': '#e1ffa5', 'g': '#93d851', '8': '#428346',
    'T': '#ffdcaa', 't': '#ce8852', '9': '#774431',
}


_RGB = {color: ImageColor.getcolor(color, 'RGBA') for color in PALETTE.values()}


def sprite(pattern, size=12):
    """Centre the visible design, then ink the four exposed edges of each cell."""
    cells = {(x, y): PALETTE[c] for y, row in enumerate(pattern.split())
             for x, c in enumerate(row) if c != '.'}
    xs, ys = zip(*cells)
    w, h = max(xs) - min(xs) + 1, max(ys) - min(ys) + 1
    if max(w, h) > size - 2:
        raise ValueError(f'{w}x{h} art does not fit {size}px control: {pattern}')
    x0, y0 = (size - w) // 2 - min(xs), (size - h) // 2 - min(ys)
    image = Image.new('RGBA', (size, size))
    pixels = image.load()
    for x, y in cells:
        for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
            pixels[x0 + x + dx, y0 + y + dy] = _RGB[INK]
    for (x, y), color in cells.items():
        pixels[x0 + x, y0 + y] = _RGB[color]
    return image


MODES = {
    # Culture bench. Petri dish, polished droplet, flash, helix and growth flask.
    'isolation': """
        ..WSSSSS
        .SCcccccS
        SCcc77cYyS
        WcRRrc71cs
        Scc3ccGc7s
        bScccggcSs
        6bSSSSSSb6
        .6bbbbbb6
        ..666666
    """,
    'purification': """
        ...C....Y
        ..Cc...YWY
        ..Cc7...Y
        .CCcc7
        .CWcc7
        CCWccc7
        CCWccc7
        cCccc77
        .c7c77
        ..777
    """,
    'mutagenesis': """
        .....YY
        ..R.YYy..V
        .pr.Yy..v
        ...Yy
        ..YWYYYy
        ..yyyy1
        .v..y1
        VP.y1.Rr
        ...1...4
    """,
    'recombination': """
        BC....pP
        cCSssPp4
        .7c.Pp4
        ..cPp4
        ...pC
        ..p4cC
        .Pp..cC
        PpSsSscC
        p4....7c
    """,
    'expansion': """
        ...WSSS
        ....Ws..G
        ....Ws.GGg
        ...SWss.G
        ..SCcg7s
        ..Wggcg8
        .SCgGgcg8
        .WgGgggg8
        .sggg8888
        ..s77777
    """,
    # Fermentation, filtration, distillation.
    'aerated': '...CC..C ...c7.C.c .C.....7 ......C ...C ....C..C WgggggggS ScGgcccg7 s7ccc7770 .0777770',
    'sealed': '...yy ...11 .WSSSSSS .s00000s .TTtttt9 .Tt9WSt9 .Tt9yy19 .tt9yy19 .9tttt99 .0ssss00',
    'enzymolysis': '..GG...YY .Ggg8..y1 Ggg88.Y.. Gg88..y GGg8...YY .ggg8..y1 ..888....',
    'ultrafiltration': '.CC...B .cc7.BBb ..7..66 SSS.SS.SSS ss0.s0.ss0 ...c..b ...7..6',
    'nanofiltration': '.C..CC..V .7..77..5 ...V.V ..W.W.W.W Ss0s0s0s0S S0s0s0s0sS .0.0.0.0 ....c ....7',
    'reverse_osmosis': '.Ws.....B .Ws.Y..Bb .WsYY.BBb YYWYYYYybb yySyyyy166 .WsY..b66 .Ws....6 .Ws',
    'bipolar_electrodialysis': '.R..S..BBB RRR.S..666 .r..S ...S.cS .c.S.cS ...S.cS..Y ..v.S...YY ..5.S..Yy .Vv.S...1',
    'atmospheric_distillation': '.SSS ..Ws .BWWsS .bss0.W .yyY1.S .Tss0.B .yyY1.Bb .Tss0.66 .yyY1 .sss0',
    'vacuum_distillation': '..SSS ..Ws...Cc .sWs..ccc .vvs0.ccc .Ws0..ccc .vvs0..c. .Ws0.Cccc7 .vvs0.cc7 .ss00..7',
    'cryogenic_separation': '...B..B .B.BW.B.b ..BSWWBb .Bb.WB.6 CCBWWWBBbb ..B.Wb .BB.WBb Bb..b.Bb ...B..b',
    'stripping': '..ss..ss. .S..S.S.. .s.S...s ...s..S .SSSSSSS Wb6bbbbbbs sbbB66bbs s66bb6660 .0000000',
    # Pressure reactions. Small lattice symbols use the same colours throughout.
    'hydrogenation': '.WW...WW WBCb.WBCb bBbb.bBbb .66.S.66 ....S. ...SSs ..WSSss ..Sss00 ...000',
    'carbonylation': '.SS....RR WSSs..Rrrr Ss00SSrrr3 .00.ss.33 ....s ....s ...WWs ...Ss0',
    'ammonia_synthesis': '....WW ....Ss ...Bb66 ..BbBB66 ..Bb6666 ...66b6 ..S...S .WW...WW WSs...WSs ss0...ss0',
    'pressure_oxidation': 'SSSSSSSSS ...SSs ...SSs .SSSSSSs. ..sssss .RR...RR Rrrr.Rrrr rr33Srr33 .33...33',
    'epoxidation': '...RRR ...Rrr ...rr3 ..S...s .S.....s WWs....WWs Ss0SSSsSs0 s00....s00',
    'ethoxylation': '.WW...RR WSss..Rrr Ss00SSrr3 .00....3 .......s ......WWs ......Ss0 ...CC..00 ...c7',
    'polymerization': '.....VV..s ....VvvSSs ....vv5..0 ..SS..5 .Ss..s SS..Vv5 0..Vvv sSSvv5 0...5',
    'chlor_alkali': '.S....G .S..GGg .S...8 ...Yy ..YYy..C WWYYyyYcc ccyyy1ccc bbc11c776 666666666',
    'electroreduction': 'SSSS..YYY 0000..Yy ....YYy ..B.YYYYy ..b..yy1 BBbbb.1 .bb6 ..6',
    'electrooxidation': '..R....YY .RRr..YYy RRRrr.Yy ..R..YYYy ..3...y1 .SSSS.1 .0000',
    'water_electrolysis': '....B ...BBb ...Bb6.YY ..BWb6.Y .BWBb6Y1 .BWbYYyyy BbWbbby1. bbbbby1 .b66y1 ..66',
    'molten_salt': '.s.Ws.Ws .s.Ss.S0 .0.Ss.S0 ...S..S. .yyYoyYY. Oyo1oOyry ooo2ooo22 .r232rr3 .3333333',
    'adsorption': 'CCC...YY ccc...yy .7..s..1 ...SsS .S.ss0.S .0s0ss00s s00s0s00s 000000000',
    'fractionation': '.WSSSSSS .sBBBBBb .sbbbb66 .s666666 .Sssssss .sYYYYy1 .syy1111 .s111111 .0000000',
    'burning': '....O ....YO ...YYo ..oYYo.O .ooYYyoO. OooYYyyoo ooYYWY1o2 2oyYYy122 .2ooyo22 ..22333',
    'gas_catalysis': '...G..GG G.gg..g8 g....G. .YY..8 .y1...YY ...YY.y1 .SYy1ssssS .s0ssss0s0 ...7.7',
    'cracking': '.....Yy VV..Yy..O Vv.Yy..Oo v5.Y1..22 .5YYYYyy ...yy1 Rr.y1..Cc r3.1..Cc7 ...7..77',
    'fluidized_bed': '..O..Y .oy...1 ....o .Y..1..Y .1.y..y1 .oy1oYo2 .WSSSSSs .0s0s0s0 ..o..o',
    # Kitchen equipment and production lines share these silhouettes.
    'dough_mixing': '.......tT ......tT ......T ...YYT. .YYyTyy .YtyYyy1 WTTTtttttS sTtttttt90 .st999990 ..000000',
    'sheeting': '.....9Tt .....Ttt ...YYYt1 ..YyY1t9 .Yyyy19 Ttyy19 tT119 9t9..WWss ...YYYYyy ..yyyyy11',
    'slitting': 'WSSSSSSSSs ss0s0s0s00 .YY.YY.YY .Yy.Yy.Yy .Yy.Yy.Yy Yy.Yy.Yy Yy.Yy.Yy y1.y1.y1 .1.1..1',
    'molding': '..sssss ...Ss0 ...Ss0 .WSSSSSs .s000000 ...yy ..Yyy1 .Yyyyy1 .111111',
    'blending': '.pP....Cc .pp...Cc7 ..4...7 ..4.YYc ....y1 WSyyyyyySs s0O111oo0s .s0oooo0s ..s0000s',
    'whipping': '.......tt ......tT9 .....Tt9 ....s0 ..SSs0 .S.s.S S.Ss.S Ws.s.S Wss.S .SSS',
    'churning': '...TT ..Tttt ...T9 ...T9 WSST9SSs .YTYtyt9 .TTtttt9 .sssss00 .Ttttt99 .9999999',
    'high_pressure_homogenizing': 'SSSSSSSS ...Ss ...00 .SSSSSS. ..bb.bb SS.BB.SS Ss.bb.s0 ..B..B Ccccccc7 77777777',
    'pasteurizing': '..WS ...s..YY ..Ss..Y1 ..Sy ..Sy..B ..Sy.BBb .Syyyb6 .SYYy0 .sy110 ..000',
    'uht': '.SS..YY .Sr.YYy .Sr.Yy .SrYYYYy .Sr.yy1 .Sr.y1 .rrr1 SRRrr srr33 .033',
    'baking': '...yyyy ..ytYtyy .YtyYtYty TyYtyYtyy1 yytyytyy11 1yyyyy1112 .11111122 WSSSSSSSSs .00000000',
    'pan_roasting': '...S..s ...s.S ....s ...Oyy...T ..yoyo1.t9 WsssssSt9 s0000000 .000000',
    'water_boiling': '...B..BB .BB...b6 .b6..B ...B.b.bb BWWbbbBBbb Sbbbbbbbbs sS666666s0 .Sssssss0 .0000000',
    'steaming': '..S..s..S .S..S..S ..s..s..s ......S ..Ttttt .TTYttttt9 .t9999999 .TTttttt9 .t9999999',
    'braising': '...OOo ..22222 .TTttttt9 Rroooooo22 .Tt99ttt9 .Tt9Ttt99 .ttttt999 ..999999',
    'frying': '.Y.Y..y..S .y.y.yy.S0 ..1y.11S0 .YY1Yyys Oooooooo2 SsSsSsSss .0s0s0s0 ..00000',
    'proofing': '....Y ...YYY ..YyYyY ....y ....1 ...WYYY ..YYYyyy .YYyyyyy1 .y1111111 ttttttttt9',
    'marinating': '.WSSSSSs .S....0s .SCYyccc .Scy1rr7 .ScRrrg7 .Srr3gg7 .s7c8877 .0s00000',
    'aging': '...tttt ..Ttttt9 .Sssssss0 .TtTt9t99 .TtTyyt99 .Ttt119t9 .TtTt9t99 .Sssssss0 ..9ttt99',
    'open': '.Sccccccs S77777777s sSssssss00 .Ttttttt9 .T9T9t9t9 .T9T9t9t9 .ssssss00 .99999999',
    'anaerobic': '...GG .G.g8 .8..7 ..SSSSs .s0GG00s .WsGg880 .Wgggg80 .sg88880 ..00000',
    'slicing': '.......tT ......tt9 ....Ws09 ...WSSs ..WSSs0 .WSSs0 SSSs0 ss00 TTttttttt9 9999999999',
    'chopping': '......ttT ...SSStt9 .WS0SS0 .WSSSS0 .sssss0 .00000 ....Rr.rr .Rrr33.33 ttttttttt9',
    'stuffing': '..Ws ..Ss WSSSSs sssss0 .s000 ...r ..Rrr..r ..rr3.Rrr ...r3rr33 ....333',
    'tempering': '...WS ...Sr.Y ...Sr.Y ...Sr.Tt9 tTtSrTtt9 tttrrr999 999RRr3t9 TTtrrr3t9 999333999',
    'depositing': '..WtTtSs ...Ttt9 ....t9 ....T ....9 ....t ...Tt9 WssssssssS .0tt0tt00 .00000000',
    'panning': '......YY .Pp..Yyy1 Ppp4.11y1 .44..C.1 ...Ccc7 .S.cc7.S .sSssSs0 ..s0000',
    'chilling': '...WB ...Wb ...Wb ...Wb ...Wb..B ...Sb.BBB ..BBBb.B .BWBbb6 .bBb666 ..6666',
    'quick_freezing': '......BB ...W.Bbb .ss.BWbBb ....Bbb6 WSs.Bb6 ...BWbBb .s.Bbb6 ..Bbb6 ..666',
    'churn_freezing': '....W ...WBB ....WBb ..WWBBb .WBBBBB6 ..Bb666 .Sbbbbbb0 .TYtytyt9 ..tttt99 ...9999',
    # Mechanical, thermal and workshop operations.
    'reaction': '...WSSS ...s..s ...s..s ..s.C..s .S..7C..s .Wccccc77 SccCccCcc7 Wcccccc777 s777777770 .00000000',
    'coagulating': '...WCCCC ..WCccccc .WCccccc77 WCCCCCCC77 CccWWccc77 CccCCccc77 cccccccc77 cccccccc7 77777777',
    'curdling': '....WY .YY.Wy.Yy .Yy..1.Y1 ...YYy1. WYYYYYYYYs TY1y11y1t0 .Ttttttt0 ..999999',
    'concentration': '.S..S.S ..s..s.s ..s.S.s .W.....S .S..RoR0 .WRrrr33 .Srrr333 .s333330 ..00000',
    'evaporative_crystallization': '.s..S..s ..s..s..s .s..s..s ....Y ...YYy..Y .YYYyy1Yy .yy1y1yy1 ..111111 OooOoooOoO .22222222',
    'cooling_crystallization': '...B ...WB...B ...WBB.BBb B..WBbBbb6 WBbWBbbb6 Bb6Bbb66 .b6Bbb6 .66bb66 ..6666',
    'isoelectric': '..Y....BBB .YYY...666 ..1..s ...WSss WSSSSSSSSs ....Ss ...WSSs ..Sssss0 ..000000',
    'freezing': '...WBBBBb ..WBWWBbb .WBBBWbb6 WSSSSSS66 WBbBbbB66 WBbBbBB66 WBBbBBb66 SBBBBbb6 sBbbbb6 666666',
    'drum_drying': '..SSSSSS .S000000s W0ss0ss00s W0s...s00s S00...000s S0s.Y.s00s s0yoyoy000 .sooo22s0 ..000000',
    'flash_drying': '.....ss ....S..s WSSSSSS0 .......O WSSSSs.Oo .....sOYoo .SSss.oYo2 .....22o2',
    'solvent_extraction': '.WSSSSSs .s....00 .S..G.g0 .S.Ggg80 .Wgg8tc7 .Wg8ccc7 .s7ccc77 ..s7770 ...000',
    'liquid_extraction': '.WSSSSSSs ..s....s ..Syyyy1 ..syyy11 ..Sbbbb6 ...Sbb6 ....06 ....Ss ...yyyy ....B',
    'absorption': '....B ...BBb ..BWbb6 ..bbbb6 ...666 W.G..G..S SggGGggg0 sgggggg80 .0888880',
    'carbonation': '..C..CC .....c7 ...CC..C ..WSSs ...Ss ...Ss ..ScC7 .SC7cc7 .WccCc7 .077770',
    'combustion': '..BB....o .Bbb6..YO .b666.oYyo ......oyy2 .S.S.S.22 .Ssssss0 ..00000',
    'calcining': '..SS .WSSs..S .SSss.SSs ss0s0ss00 .0.0.00.0 ..Y...O. .oYo.Oyo OoYyoYYyo2 .22o2o22',
    'roasting': '....s.S ...s...s .O...Y.Oo .YO.oYyy1 oYyyYoy11 .SSSSSSSS s0s0s0s0s0 .0.0.0.0',
    'condensation': 'RR......GG Rrr....Ggg .33s..s88 ....Ss ....Ss ...WBB ..WBbbb ..bBbb6 ...666',
    'melting': 'WSSSSSSs. syOyyOySS .s0ooo1Yy .S0000s.o ..Sss0..y ...00...o ........Y .......yyo .......o22',
    'alkali_fusion': '..G .GGG...yy ..8..Yyy1 ...G.Gg1. Wgg88ggoos sYYYYyyo20 .sooo2200 ..s00000',
    'activation': '....Y ..Y.Y.Y ...YYY .YYYYYYY ..0sYs0 .0ss0ss0 0s0s00000 000000000',
    'chlorination': '.G...GG .8..Ggg8 ...G.gg8 ..gg8.8 ..88..G .....g8 .SSggss Ssss0ss00 .0000000',
    'reduction': '...BBb ...Bb6 .BBBBbbb ..Bbbb6 ...Bb6 ....6 ..SSSSSS .WSSss00s Sssss0000s .00000000',
    'homogenizing': '.W...CC .Ss..c7 ...Ss .SSSSSSs .0000000 ..c.c.c Wcccccccc7 s777777770',
    'normalizing': '.cc..YY cc77yy11 .77..11 ........ SSSSSSSs ........ SSSSSSSs',
    'dry_grinding': '....Ttt ....t9 .WSSSSSS Sssssssss0 0000000000 SsSsSsss00 .00000000 ....YY.y ..YYyyyyy1',
    'wet_grinding': '.......B ..TTt.BBb ..t9..bb6 .WSSS..6 Ssssssss00 0000000000 WSSSssss00 .00bB6000 ..BBbb66',
    'simmering': '....s.S ...s.s ..s...s WyyyyyyYyS sOooyoOoo0 .Sooooo00 .s000000 ...oYO ..oYyoo',
    'cooking': '...s..S ..S..s. ...sss ...Ttt .WSSSSSS Wsssss0sSs .Ssssss00 .s000000 ..00000',
    'sterilizing': '...Y....S ..YWY..s ...Y.S..s .....s .Sssc7ssS .ScCcBc70 .scccc770 ..000000 ..2o2o22',
    'koji_tray': '..g..g ..8.g8Gg .GGyyGG81 .yggyg1yy1 WTTtttttt9 .Ttt99999 .99999999',
    'shallow_tray': '.Ssssssss. SCccccccc7 s777777770 WTTtttttt9 .99999999',
    'ashing': '..s..s ...s.S .....s ..s...s ...SSs ..Sss0s .Sss0s0sS ss0s000000 0000000000',
    'dry_distillation': '..TTT ....Tttt9 ...Ts...9 ..TTT..SSs .TtTtt..S TT990t9.b Tt000t9.6 .99999',
    'distillation': '.SSS ..SssssS ..Ss...s .Sss0..0 SWbbbs.B WBbb60.Bb s66660.66 .0000',
    'steam_distillation': '...Ssss ...S..0 ...0..S ..SSs.0 .Sss0.Bb .sBB0.66 .0660 ..S.s .s.s',
    'sublimation': '..V..V ..v..5 ...SS ..SSSS .SSSSSS ...ss ...ss ..V..V .VvvVvv 55555555',
    'sun_crystallization': '..Y..Y..Y ...YYYY ..YYYYyy .1.Yyyy.1 ...1Y1 ......B ..SB.BBb .SBBbbb6 .bbb6666 66666666',
    'drying': '...o.o .o.Y.Y.o .Y.y.y.Y .y.1.1.y .1.....1 WSSSSSSSSs .0s0s0s00',
    'smoking': '.....s.s ....S.s ...SS..S ....s.S ..s...s .TtTtTt9 TTt9tt999 tt99999t9 .9999999',
    'sulfur_burning': '....O ...OY..o ...yYy.y .OyyYYy1 .yYYYy11 .11y11 YY.y.YY yyy1yy1y 11111111',
}

# The auto selection has a loop. Explicit flavours are recognisable without
# reading a tiny bottle label, particularly the three shades of brown.
FLAVORS = {
    'auto': '..CCccc..c .Cc...cc.c Cc.....ccc c.....cccc ...YY ....1 yyyy.....y yyy.....yy y.1y...yy y..1yyyy',
    'fruity': '....t.GGg ....tgg8 ..OO.8OO .OYOOooo OYOOooooo OOOooooo2 Ooooooo22 .ooo2222 ..22222',
    'dairy': '..WWSSSS ..S0000s .WWWSSSss Sccccc777 SWWWSSSS0 SWWSWSSS0 SWBbb6SS0 SSbbb6Ss0 .ssssss0',
    'sweet': '...Pppp ..PpPPp4 .PpPp4p4 .Pp4p4p4 .Pp44p44 ..Ppp44 ....S ....s ....s',
    'nutty_roasted': '....Tt ...TTtt ..Ttt9t9 .Ttt9ttt9 .Tt9tttt9 .tt9ttt99 .t9ttt999 ..999999',
    'savory': '.....WSS ..RRRS.Ss .RrrrrS0 RrYYrrr3 Rry1yrr3 Rrryrr33 rrrrr33 .3333',
    'spicy': '.......gg ......g8 ....gggg .....Rrr3 ....Rrr33 ....rrr3 ...Rrr3 .Rrrr3 rrr33',
    'green': '.......GGg ....GGggg8 ..GGggg8g8 .GGgg8ggg8 .Ggg8ggg8 .gg8gg88 .g8g88 .88 8',
    'alcoholic': 'WSSSSSSs S......s Sp4pppp4 S4444440 .s44440 ..s000 ...Ss ...Ss ..SSSs .ssssss',
    'floral': '...PPp .P.Pp4.P PPppppPp4 .ppYYpp4 ..pYYpp .Ppp4Pp4 .pp4.pp4 .44...44',
    'cooling': '....C .C..C..C ..c.C.c ...cCc. CCCcWcccc ...cCc ..c.C.c .c..C..c ....c',
    'smoky': '..s...S .s...S ..s...s .s...s ...s..0 .TTtt99 Ttt99999 9Ro22r39 .333333',
}

# Atlas rows in core/gui/client/SwitchIcons and content/machine/bio/client/PlateWidget.
TOOLBAR = (
    # Dark screen / live readout, multiblock stack / back to machine.
    'SSSSSSSSSs S00000000s S0____Rr0s S0___Rr_0s S0__Rr__0s S00Rr0000s 00rr000000 ....ss ..ssssss',
    'SSSSSSSSSs S_______0s S_C___Y_0s S_cCc_y_0s S_c_c_y_0s S_______0s 0000000000 ....ss ..ssssss',
    '...SSSS ...Scc0 ...S770 ...0000 .......... SSSS.SSSS Scc0.Scc0 S770.S770 0000.0000',
    '...Y ..YY .YYy YYYYYyy1 1yyyyy1yy .1y1...y1 ..11...y1 ...1..111 ....1111',
)
PORTS = (
    # Closed, input, output, both, additives, auto off/on.
    '.SSSSS S0..r0s S..rr.s S.rr..s Srr...s sr...s0 .00000',
    '.....SSs ...B...s ...BB..s BBBBBb.s bbbbbb.s ...b6..s ...6...s .....000',
    'SSSs S....Y S....YY S..YYYYy S..yyyy1 s....y1 s....1 0000',
    '....B BBBBBb ....6 ..Y .1yyyyy ..1',
    '...GG ...Gg .GGgggg8 .gggggg8 ...g8 ...88',
    '.Ss..Ss .Ss..Ss .Ss..Ss .Ss..Ss .s0..s0 .s0..s0',
    'YY..YY .YY..YY ..Yy..Yy ..y1..y1 .y1..y1 11..11',
)
SCOPES = (
    'WSSSSs ...... WSSSSs ...... WSSSSs',
    '..Y ..y YYYYY yyyyy .yyy .1.1',
    'Y..Y y..y yyyyy1 ...y1 ...1',
    'WSSSSs S....s Sbbbbs Sbbbb6 s66660 000000',
)
PLATE = (
    # Pipette, magnifier, tweezers and bin. Grey variants keep their silhouette.
    '.....cc ....cc7 ...WS7 ..WSS ..SS .ss C c',
    '.WSSs SWBCcs SBBccs Sccc70 scc70s .ss0.Ss ......S0 .......0',
    '.....SSs ....S..0 ...S..s ..S..s .S..s YY.s yy.s 11',
    '..RRR Rrrrrrr 3333333 .rRrRr .r3r3r .r3r3r .rrr33 .33333',
)


def switches():
    sheet = Image.new('RGBA', (128, 64))
    for row, size, patterns in ((0, 12, TOOLBAR), (12, 10, PORTS), (22, 8, SCOPES), (30, 10, PLATE)):
        for i, pattern in enumerate(patterns):
            icon = sprite(pattern, size)
            sheet.paste(icon, (size * i, row))
            if patterns is PLATE:
                # Neutral gunmetal, including a softer outline on the disabled controls.
                muted = icon.convert('L').point(lambda light: 48 + light * 0.47)
                sheet.paste(Image.merge('RGBA', (muted, muted, muted.point(lambda n: n + 9),
                                                  icon.getchannel('A'))), (size * i, 40))
    return sheet
