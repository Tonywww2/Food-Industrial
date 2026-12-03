"""Audit of the item textures and templates (before 2026-12-02 the end of redraw_items.py, whose sequence is now
`python tools/fi.py art`): every item texture 16 × 16 with alpha 0 or 255; the 80 templates in their sizes (fluid strips
16 × 256 and 32 × 512 with their .mcmeta, alpha 255, or 200 for gas); the six fluid strips in textures/block with their
.mcmeta. Exit 1 on any error.

Run: python tools/fi.py art audit
"""
import pathlib
import sys

from PIL import Image

from lib import paths

HERE = pathlib.Path(__file__).resolve().parent
ITEMS = paths.TEXTURES / 'item'
BLOCKS = paths.TEXTURES / 'block'
TEMPLATES = HERE / 'templates'


def audit():
    errors = []
    # 1. Check all item textures: 16x16, binary alpha (0 or 255)
    item_files = sorted(ITEMS.glob('*.png'))
    for p in item_files:
        with Image.open(p) as im:
            rgba = im.convert('RGBA')
            if rgba.size != (16, 16):
                errors.append(f'item {p.name}: size {rgba.size} != (16, 16)')
            bad_a = {px[3] for px in rgba.getdata() if px[3] not in (0, 255)}
            if bad_a:
                errors.append(f'item {p.name}: non-binary alpha {sorted(bad_a)}')

    # 2. Check all 80 template files
    tpl_files = sorted(TEMPLATES.glob('*.png'))
    if len(tpl_files) != 80:
        errors.append(f'templates count {len(tpl_files)} != 80')
    for p in tpl_files:
        with Image.open(p) as im:
            rgba = im.convert('RGBA')
            if p.name.startswith('fluid_'):
                flowing = '_flowing' in p.name
                expected_size = (32, 512) if flowing else (16, 256)
                if rgba.size != expected_size:
                    errors.append(f'template {p.name}: size {rgba.size} != {expected_size}')
                expected_alpha = {200} if '_gas_' in p.name else {255}
                alphas = {px[3] for px in rgba.getdata()}
                if alphas != expected_alpha:
                    errors.append(f'template {p.name}: alphas {alphas} != {expected_alpha}')
                if not (TEMPLATES / f'{p.name}.mcmeta').exists():
                    errors.append(f'template {p.name}: missing .mcmeta')
            else:
                if rgba.size != (16, 16):
                    errors.append(f'template {p.name}: size {rgba.size} != (16, 16)')
                bad_a = {px[3] for px in rgba.getdata() if px[3] not in (0, 255)}
                if bad_a:
                    errors.append(f'template {p.name}: non-binary alpha {sorted(bad_a)}')

    # 3. Check deployed block fluid strips + .mcmeta
    for name, flowing, gas in (
        ('fluid_still', False, False), ('fluid_flowing', True, False),
        ('fluid_viscous_still', False, False), ('fluid_viscous_flowing', True, False),
        ('fluid_gas_still', False, True), ('fluid_gas_flowing', True, True),
    ):
        p = BLOCKS / f'{name}.png'
        m = BLOCKS / f'{name}.png.mcmeta'
        if not p.exists() or not m.exists():
            errors.append(f'block/{name}: missing png or mcmeta')
            continue
        with Image.open(p) as im:
            expected_size = (32, 512) if flowing else (16, 256)
            if im.size != expected_size:
                errors.append(f'block/{name}.png: size {im.size} != {expected_size}')

    print(f'Audit complete: {len(item_files)} item PNGs, {len(tpl_files)} template PNGs, {len(errors)} errors.')
    for e in errors[:20]:
        print('  ERROR:', e)
    return 0 if not errors else 1


if __name__ == '__main__':
    sys.exit(audit())
