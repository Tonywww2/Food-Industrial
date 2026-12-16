"""Original 16px logs. Long bark streaks, short lenticels and one pixel of bark around sawn wood."""
from .ink import Tile, mix, rgb

# Bark may be quite unlike the sawn wood. Pigments for the latter are grouped by hue.
WOOD = {
    'cfa771': 'sugar_maple mountain_maple hickory',
    'd9c699': 'rubber jelutong fig quassia',
    'c19762': 'camphor karaya gum_ghatti balsam_fir',
    '956d45': 'chinese_cypress pine tolu',
    'b77449': 'ceylon_cinnamon massoia cassia cinchona',
    '8b4739': 'rosewood catechu',
    'a9553c': 'sandalwood copaiba',
    'd99682': 'black_cherry oriental_sweetgum',
    'b79369': 'quillaja benzoin cascarilla cascara',
    'c7aa72': 'frankincense myrrh elemi amyris',
    '946044': 'peru_balsam sorva balata sapodilla',
    'a58856': 'gum_arabic guaiac angostura',
}
HEARTWOOD = {name: rgb(value) for value, names in WOOD.items() for name in names.split()}

# On pale bark, narrow horizontal scars interrupt a light ground. Other smooth trunks carry
# short bands, while oak-like ridges and conifer furrows run along the trunk.
PALE = {'fig','jelutong','frankincense','karaya','quassia'}
BANDS = {'black_cherry','cascara','cascarilla','elemi','myrrh','balata','sorva',
         'cinchona','quillaja','copaiba','peru_balsam','sapodilla','camphor'}
DARK = {'pine','balsam_fir','rosewood','sandalwood','guaiac','catechu','chinese_cypress'}

# Six steps in strips. All motifs share a midtone at their ends and join cyclically.
GRAIN = (
    '3322111233444333', '2223333345544332', '3332221001233333',
    '4433322333445554', '2233332211112222', '3334444554433223',
    '3321100122334443', '4445555433323344', '2333211123333222',
    '3444333212233333', '3322223334455443', '2223332100123322',
)
SCARS = ('..22./21103', '32112/.32..', '..33/2102', '.23../32112', '2103/.32.')
LENTICELS = ('..344/3211.', '32112', '2213', '32..', '.321/23..')


def gradient(base, steps):
    """Keep the darker red-brown undertone of the shadow and the pale straw in the light."""
    return tuple(mix(base, (20,13,18) if s < 0 else (253,223,170), abs(s)) for s in steps)


def bark_palette(row):
    name = row['id']
    base = rgb(row.get('bark') or '857560')
    if name in PALE:
        return gradient(mix(base,(231,222,208),.23), (-.66,-.46,-.27,-.10,-.03,.04,.13,.21))
    if name in BANDS:
        return gradient(base, (-.35,-.22,-.10,.0,.065,.12))
    if name in DARK:
        return gradient(mix(base,(30,22,23),.38), (-.53,-.37,-.17,.0,.064,.11))
    return gradient(base, (-.55,-.34,-.13,.01,.112,.21))


def ridges(t, rng):
    # Assign a bright or recessed strip alongside a midtone. Stagger the changes in value
    # along each strip so the marks remain longer than they are wide.
    offset = rng.randrange(16)
    groups = [0,1,2,0,1,2,1,0]
    rng.shuffle(groups)
    for i, kind in enumerate(groups):
        for j in range(2):
            x = (offset + i*2 + j)%16
            group = (kind+j)%3
            index = rng.choice(((0,4,5,9),(2,6,8,11),(1,3,7,10))[group])
            pattern = GRAIN[index]
            origin = rng.randrange(16)
            for y, digit in enumerate(pattern):
                # Longitudinal ridges stay lighter than the grooves, even at a colour change.
                value = (int(digit),max(0,int(digit)-1),min(5,int(digit)+1))[group]
                t.im.putpixel((x,(origin+y)%16), t.g[value])
    for _ in range(5):
        x,y = rng.randrange(16),rng.randrange(16)
        t.stamp(x,y,rng.choice(('32/2./2.', '34/.4/.4', '12/1.', '43/.3', '.2/21')),wrap=True)


def horizontal(t, rng, pale):
    for y in range(16):
        x, remaining = rng.randrange(16),16
        level = rng.choice([4,5,5,6] if pale else [2,2,3,3,4])
        while remaining:
            run = min(remaining,rng.randrange(2,6))
            level = max(3 if pale else 1,min(7 if pale else 5,level+rng.choice((-1,0,1))))
            for i in range(run):
                t.im.putpixel(((x+i)%16,y),t.g[level])
            x += run
            remaining -= run
    for _ in range(14):
        patch = rng.choice(('44332/.332.', '344./.345','..33/3443/..34','2323/.22.'))
        t.stamp(rng.randrange(16),rng.randrange(16),patch,wrap=True,bias=2 if pale else 0)
    # Broken dashes at uneven intervals, never a solid stripe across a whole tile.
    start = rng.randrange(16)
    for i in range(5 if pale else 7):
        y = (start + i*(3 if pale else 2) + rng.randrange(2))%16
        x = rng.randrange(16)
        t.stamp(x,y,rng.choice(SCARS if pale else LENTICELS),wrap=True,flip=rng.choice((True,False)))
        if not pale:
            t.stamp(x+6,y+1,rng.choice(('3445','443','54.3')),wrap=True)


def bark(row, rng):
    name = row['id']
    t = Tile(bark_palette(row))
    if name in PALE or name in BANDS:
        horizontal(t,rng,name in PALE)
    else:
        ridges(t,rng)
        if name == 'rubber':
            t.stamp(3,6,'.......11/.....1124/...1124../.1124..../124......')
    return t.im


def rings(row, rng):
    name = row['id']
    t = Tile(bark_palette(row))
    base = mix(HEARTWOOD[name],t.g[3],.10)
    wood = gradient(base, (-.235,-.17,-.075,.01,.105,.17))
    # A thin bark rim, 14px of wood, two broken square rings and a 2px core.
    # The recesses are only one or two shades below the adjacent growth.
    levels = (0,3,1,3,3,1,3,1)
    for y in range(16):
        for x in range(16):
            edge = min(x,y,15-x,15-y)
            if edge == 0:
                v = rng.choice((1,3,4,5,6) if name in PALE else (0,1,1,2,2,3))
                t.im.putpixel((x,y),t.g[v])
                continue
            v = levels[edge]
            if rng.randrange(8) == 0:
                v += rng.choice((-1,1))
            t.im.putpixel((x,y),wood[v])
    # Short stretches of growth continue around the next side of the same ring.
    for k in (1,2,3,5,6):
        start = rng.randrange(k+1,15-k)
        for i in range(rng.randrange(1,4)):
            u,v = min(15-k,start+i), k
            t.im.putpixel((u,v),wood[levels[k]+1])
            t.im.putpixel((15-u,15-v),wood[max(0,levels[k]-1)])
    return t.im
