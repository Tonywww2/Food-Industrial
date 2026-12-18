"""Generate or check full batches of plant block textures, including stage and leaf variants."""
import argparse
import random
from pathlib import Path

from lib import paths, png
from . import bushes, catalog, field, garden, grove, herbs, special, timber

BLOCKS = paths.TEXTURES / 'block'


def growth(row, stage):
    name = row['id']
    if name in garden.GARDEN:
        return garden.draw(name, stage)
    if name in field.DRAW:
        return field.DRAW[name](name, stage)
    if name in herbs.PLANTS:
        return herbs.herb(name, stage)
    if name in herbs.STANDS:
        return herbs.stand(name, stage)
    if name in herbs.TUFTS:
        return herbs.blades(name, stage)
    if name in bushes.BUSH:
        return bushes.draw(row, stage)
    if name in special.SEA or name in ('vanilla', 'shiitake', 'tree_moss', 'oakmoss'):
        return special.draw(name, stage)
    raise KeyError(f'Missing plant design for {name}')


def sprites(row):
    name = row['id']
    files = list(catalog.filenames(row))
    if not files[0].endswith('_sapling'):
        return {key: growth(row, stage) for stage,key in enumerate(files)}
    # Keep seeds local to one species and one surface. The leaf underpainting is identical across states.
    base = grove.canopy(row, random.Random(name))
    result = {files[0]: grove.sapling(row, random.Random(name)), files[1]: base.im.copy()}
    for key in files[2:]:
        rng = random.Random(key)
        if key.endswith('_log'):
            image = timber.bark(row,rng)
        elif key.endswith('_log_top'):
            image = timber.rings(row,rng)
        else:
            base.im.paste(result[files[1]])
            image = grove.harvest(base,row,key.endswith('_flowering'),rng)
        result[key] = image.copy()
    return result


def supported(alpha):
    """All shoots must reach the soil. Separate stems in a clump may be rooted independently."""
    remaining = {(x,y) for y in range(16) for x in range(16) if alpha.getpixel((x,y))}
    todo = [(x,15) for x in range(16) if (x,15) in remaining]
    while todo:
        x,y = todo.pop()
        if (x,y) in remaining:
            remaining.remove((x,y))
            todo.extend((u,v) for u in range(x-1,x+2) for v in range(y-1,y+2) if (u,v) in remaining)
    return not remaining


def validate(row, images):
    if set(images) != set(catalog.filenames(row)):
        raise ValueError(f'Incomplete plant {row["id"]}')
    if len(set(im.tobytes() for im in images.values())) != len(images):
        raise ValueError(f'Identical plant stages in {row["id"]}')
    height = 0
    for key, im in images.items():
        if im.mode != 'RGBA' or im.size != (16,16):
            raise ValueError(f'Wrong PNG format for {key}')
        alpha = im.getchannel('A')
        expected = {255} if key.endswith(('_log','_log_top')) else {0,255}
        if set(alpha.getdata()) != expected:
            raise ValueError(f'Unexpected alpha for {key}')
        if ('_stage' in key or key.endswith('_sapling') or key in special.SEA) and row['id'] != 'vanilla':
            if not supported(alpha):
                raise ValueError(f'Floating plant: {key}')
            if 16-alpha.getbbox()[1] < height:
                raise ValueError(f'Growth stage lost height: {key}')
            height = 16-alpha.getbbox()[1]
        if row['id'] == 'vanilla':
            stage = int(key[-1])
            size = 4+stage*2
            x = (11,9,8)[stage]
            for rect in [(0,0,size,size),(x,4,x+size,5+size)]:
                if alpha.crop(rect).getextrema() != (255,255):
                    raise ValueError(f'Unpainted pod UV: {key}')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--batch', nargs='+', type=int, choices=range(1,len(catalog.BATCHES)+1))
    parser.add_argument('--check', action='store_true', help='Compare decoded pixels without writing textures')
    parser.add_argument('--out', type=Path, default=BLOCKS)
    parser.add_argument('--gallery', type=Path, help='Write a self-contained HTML contact sheet')
    parser.add_argument('--baseline', type=Path, help='Compare with an earlier block texture folder in the gallery')
    args = parser.parse_args()
    if args.baseline and (not args.gallery or not args.baseline.is_dir()):
        parser.error('--baseline needs an existing folder and --gallery')
    table = catalog.species()
    all_sprites, entries = {}, []
    for number, batch in enumerate(catalog.BATCHES,1):
        if args.batch and number not in args.batch:
            continue
        for name in batch:
            row = table[name]
            images = sprites(row)
            validate(row, images)
            if all_sprites.keys() & images.keys():
                raise ValueError(f'Duplicate output at {name}')
            all_sprites.update(images)
            entries.append((number,row,images))
    changed = []
    if not args.check:
        args.out.mkdir(parents=True, exist_ok=True)
    for key, image in all_sprites.items():
        target = args.out / (key + '.png')
        if args.check:
            if not png.same_pixels(target, image):
                changed.append(key)
        elif png.save(image, target):
            changed.append(key)
    print(f'{len(entries)} species, {len(all_sprites)} plant sprites, {len(changed)} '
          + ('mismatches' if args.check else 'updated'))
    if args.check and changed:
        raise SystemExit('Out of date: ' + ', '.join(changed[:10]))
    if args.gallery:
        from .gallery import write
        write(entries, args.gallery, args.baseline)


if __name__ == '__main__':
    main()
