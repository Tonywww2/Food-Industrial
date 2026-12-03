#!/usr/bin/env python3
"""Draws all 48 item greyscale templates (plus fixed layers), the engineered strain badge, and the 6 animated
greyscale fluid strips (+ .png.mcmeta) into tools/art/templates/.

Item templates: 16x16 pixel art defined in art.py with 9-level greyscale lighting ('1'-'9') and approved material
ramps for fixed layers (glass, lids, labels, dishes, sprouts, sticks).
Fluid templates: seamless borderless animated vertical frame strips matching vanilla Minecraft fluid conventions:
  - still:   16 x (16 * 16) = 16x256 (16 frames of 16x16) + .png.mcmeta
  - flowing: 32 x (32 * 16) = 32x512 (16 frames of 32x32, 2x2 tiled 16x-density for LiquidBlockRenderer) + .png.mcmeta

Run: python tools/fi.py art templates   (fi.py passes --force: every template redrawn, a file rewritten only when
its pixels change; without --force only missing templates are drawn)
"""
import json
import math
import pathlib
import sys

from PIL import Image

sys.dont_write_bytecode = True
HERE = pathlib.Path(__file__).resolve().parent
from lib import png  # noqa: E402

from . import template_art as art  # noqa: E402
from .palette import render_template  # noqa: E402

OUT = HERE / 'templates'

FLUID_MCMETA = {
    'fluid_liquid_still':    {'animation': {'interpolate': True, 'frametime': 2}},
    'fluid_liquid_flowing':  {'animation': {'frametime': 1}},
    'fluid_viscous_still':   {'animation': {'interpolate': True, 'frametime': 4}},
    'fluid_viscous_flowing': {'animation': {'interpolate': True, 'frametime': 3}},
    'fluid_gas_still':       {'animation': {'interpolate': True, 'frametime': 3}},
    'fluid_gas_flowing':     {'animation': {'interpolate': True, 'frametime': 2}},
}


def _wave_liquid_still(x, y, f, nf=16):
    """Seamless periodic shimmering water surface (16x16 tile, 16 frames), brightness 204..248."""
    tau = 2.0 * math.pi
    u = x / 16.0 * tau
    v = y / 16.0 * tau
    t = f / nf * tau
    # Asymmetric periodic harmonics so 2x2 tiling has no rigid diagonal grid
    w1 = math.sin(u + 0.55 * math.sin(v * 2.0 + t) + t)
    w2 = math.sin(v * 2.0 - u + 0.45 * math.cos(u * 2.0 - t) - t)
    w3 = math.cos(u * 2.0 + v + t * 2.0 + 0.9) * 0.55
    w4 = math.sin(u * 3.0 - v * 2.0 + t + 2.1) * 0.35
    val = (w1 * 0.34 + w2 * 0.30 + w3 * 0.22 + w4 * 0.14)
    norm = max(0.0, min(1.0, (val + 0.90) / 1.80))
    step = round(norm * 6) / 6.0
    return int(round(204 + 44 * step))


def _wave_liquid_flowing(x, y, f, nf=16):
    """Seamless 16x-density downward-flowing water pattern (tiled 2x2 into 32x32 frame), brightness 202..250."""
    tau = 2.0 * math.pi
    sy = (y - f) % 16
    sx = x % 16
    u = sx / 16.0 * tau
    v = sy / 16.0 * tau
    t = f / nf * tau
    streak = math.sin(u * 2.0 + 0.65 * math.sin(v + u + t) + 0.3 * math.cos(v * 2.0))
    ripple = math.sin(v * 2.0 + 0.8 * math.sin(u * 3.0 - t) + 0.7) * 0.50
    foam = math.cos(u * 3.0 + v - t + 1.3) * 0.35
    val = streak * 0.48 + ripple * 0.32 + foam * 0.20
    norm = max(0.0, min(1.0, (val + 0.92) / 1.84))
    step = round(norm * 6) / 6.0
    return int(round(202 + 48 * step))


def _wave_viscous_still(x, y, f, nf=16):
    """Thick glossy slow-rolling oil/syrup surface (16x16 tile, 16 frames), brightness 174..238."""
    tau = 2.0 * math.pi
    u = x / 16.0 * tau
    v = y / 16.0 * tau
    t = f / nf * tau
    # Warped organic thick billows (domain-warped periodic coordinates)
    du = 0.75 * math.sin(v + t + 0.4) + 0.35 * math.cos(u - v * 2.0)
    dv = 0.65 * math.cos(u - t + 1.2) + 0.35 * math.sin(u * 2.0 + v)
    fold1 = math.sin(u + du + t) * math.cos(v + dv - t * 0.5)
    fold2 = math.sin((u + du) * 2.0 - (v + dv) + 0.6) * 0.55
    gloss = max(0.0, fold1 + 0.35) ** 2.2
    val = fold1 * 0.48 + fold2 * 0.32 + gloss * 0.38
    norm = max(0.0, min(1.0, (val + 0.72) / 1.75))
    step = round(norm * 7) / 7.0
    return int(round(174 + 64 * step))


def _wave_viscous_flowing(x, y, f, nf=16):
    """Slow heavy syrup/oil downward ribbons (tiled 2x2 into 32x32 frame), brightness 174..240."""
    tau = 2.0 * math.pi
    sy = (y - f) % 16
    sx = x % 16
    u = sx / 16.0 * tau
    v = sy / 16.0 * tau
    t = f / nf * tau
    ribbon = math.sin(u * 2.0 + 0.8 * math.sin(v))
    lobe = math.cos(v + math.sin(u * 2.0) * 0.7 + t)
    crest = max(0.0, math.sin(u * 2.0 - 0.6 + 0.4 * math.sin(v))) ** 2
    val = ribbon * 0.45 + lobe * 0.35 + crest * 0.35
    norm = max(0.0, min(1.0, (val + 0.80) / 1.85))
    step = round(norm * 7) / 7.0
    return int(round(174 + 66 * step))


def _wave_gas_still(x, y, f, nf=16):
    """Soft misty cloud wisps (16x16 tile, 16 frames), brightness 222..252, alpha 200."""
    tau = 2.0 * math.pi
    u = x / 16.0 * tau
    v = y / 16.0 * tau
    t = f / nf * tau
    puff1 = math.sin(u + t) * math.cos(v - t + 0.5)
    puff2 = math.sin(u * 2.0 - v + t) * 0.55
    puff3 = math.cos(u + v * 2.0 - t) * 0.45
    val = puff1 * 0.45 + puff2 * 0.32 + puff3 * 0.23
    norm = max(0.0, min(1.0, (val + 0.85) / 1.70))
    step = round(norm * 5) / 5.0
    return int(round(222 + 30 * step))


def _wave_gas_flowing(x, y, f, nf=16):
    """Billowing drifting vapor streams (tiled 2x2 into 32x32 frame), brightness 222..252, alpha 200."""
    tau = 2.0 * math.pi
    sy = (y - f) % 16
    sx = (x + (f // 2)) % 16
    u = sx / 16.0 * tau
    v = sy / 16.0 * tau
    t = f / nf * tau
    wisp1 = math.sin(u * 2.0 + math.sin(v) * 0.8)
    wisp2 = math.cos(v + u - t) * 0.6
    val = wisp1 * 0.6 + wisp2 * 0.4
    norm = max(0.0, min(1.0, (val + 0.90) / 1.80))
    step = round(norm * 5) / 5.0
    return int(round(222 + 30 * step))


def render_fluid_strip(kind, flowing, frames=16):
    """Renders an animated vertical fluid texture strip (16x256 still, 32x512 flowing)."""
    size = 32 if flowing else 16
    alpha = 200 if kind == 'gas' else 255
    fn = {
        ('liquid', False): _wave_liquid_still,
        ('liquid', True): _wave_liquid_flowing,
        ('viscous', False): _wave_viscous_still,
        ('viscous', True): _wave_viscous_flowing,
        ('gas', False): _wave_gas_still,
        ('gas', True): _wave_gas_flowing,
    }[(kind, flowing)]
    img = Image.new('LA', (size, size * frames))
    px = img.load()
    for f in range(frames):
        y0 = f * size
        for y in range(size):
            for x in range(size):
                px[x, y0 + y] = (fn(x, y, f, frames), alpha)
    return img


def main():
    force = '--force' in sys.argv
    OUT.mkdir(parents=True, exist_ok=True)
    written = 0
    expected_pngs = set()

    # 1. All 48 item templates (grayscale + optional fixed layer)
    for kind, grid_text in art.ALL_TEMPLATES.items():
        tinted, fixed = render_template(grid_text, art.FIXED_PALETTE, f'item_{kind}')
        for name, img in ((f'item_{kind}', tinted), (f'item_{kind}_fixed', fixed)):
            if img is None:
                continue
            expected_pngs.add(f'{name}.png')
            path = OUT / f'{name}.png'
            if path.exists() and not force:
                continue
            png.save(img, path)
            written += 1

    # 2. Engineered badge
    for kind, grid_text in art.BADGES.items():
        _, fixed = render_template(grid_text, art.FIXED_PALETTE, f'badge_{kind}')
        expected_pngs.add(f'badge_{kind}.png')
        path = OUT / f'badge_{kind}.png'
        if not path.exists() or force:
            png.save(fixed, path)
            written += 1

    # 3. All 6 animated fluid templates + .png.mcmeta
    for kind in ('liquid', 'viscous', 'gas'):
        for flowing in (False, True):
            name = f'fluid_{kind}_{"flowing" if flowing else "still"}'
            expected_pngs.add(f'{name}.png')
            path = OUT / f'{name}.png'
            if not path.exists() or force:
                png.save(render_fluid_strip(kind, flowing), path)
                written += 1
            meta_path = OUT / f'{name}.png.mcmeta'
            if not meta_path.exists() or force:
                meta_path.write_text(json.dumps(FLUID_MCMETA[name], indent=2) + '\n', encoding='utf-8')

    # Clean up any stale _fixed.png if a template no longer has a fixed layer
    removed = []
    for existing in list(OUT.glob('*.png')):
        if existing.name not in expected_pngs:
            existing.unlink()
            removed.append(existing.name)

    print(f'{written} template PNGs written to {OUT} (total expected: {len(expected_pngs)}, removed stale: {removed})')


if __name__ == '__main__':
    main()
