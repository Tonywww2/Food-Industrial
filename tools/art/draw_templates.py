#!/usr/bin/env python3
"""Draws all 48 item greyscale templates (plus fixed layers), the engineered strain badge, and the 6 animated
greyscale fluid strips (+ .png.mcmeta) into tools/art/templates/.

Item templates: 16x16 pixel art defined in template_art.py with 9-level greyscale lighting ('1'-'9') and approved material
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


def _liquid(u, v, t, flowing):
    """Calm bands on pooled liquid and broken glints along the current."""
    if flowing:
        u += .09 * math.sin(v + t) + .06 * math.cos(2 * v - u)
        wave = (.36 * math.sin(4 * u + v) + .25 * math.cos(2 * u - v)
                + .24 * math.sin(6 * u - v) + .17 * math.cos(u + 2 * v + t))
    else:
        v += .09 * math.sin(2 * u + t) + .06 * math.cos(3 * u - v - t)
        wave = (.40 * math.sin(u + 4 * v + t) + .30 * math.cos(u - 2 * v - t)
                + .27 * math.sin(u - 5 * v + t) + .14 * math.cos(3 * u + v + 2 * t))
    return .43 + .46 * wave + .23 * max(0, min(1, (wave - .57) * 6))


def _viscous(u, v, t, flowing):
    """Rounded folds and a narrow band of reflected light on each shoulder."""
    if flowing:
        bend = u + .28 * math.sin(v + .7 * math.cos(u - t)) + .12 * math.cos(2 * v + t)
        fold = .63 * math.sin(2 * bend) + .27 * math.cos(3 * bend + v) + .2 * math.sin(u - v - t)
    else:
        bend = u + .6 * math.cos(v - t) + .37 * math.sin(u - v + t)
        curl = v + .52 * math.sin(u + t) - .28 * math.cos(u + v)
        fold = .55 * math.cos(2 * bend + curl) + .32 * math.sin(bend - 2 * curl) + .24 * math.cos(curl + t)
    return .43 + .39 * fold + .34 * max(0, 1 - abs(fold - .62) * 5)


def _mist(u, v, t, flowing):
    """Soft, lobed wisps. The moving vapour drifts upwards by one tile per loop."""
    bend = u + .43 * math.sin(v + t) + .12 * math.cos(2 * v - t)
    if flowing:
        return .52 + .53 * (.52 * math.sin(2 * bend) + .36 * math.cos(3 * bend - v)
                            + .23 * math.cos(u + v - t))
    puff = (.43 * math.cos(2 * bend - v) + .26 * math.sin(bend + 2 * v - t)
            + .22 * math.cos(bend - 2 * v + t) + .09 * math.sin(3 * bend + v))
    return .53 + .53 * puff


# Integer spatial and temporal harmonics repeat at every tile edge and after one full cycle.
# Keeping the scale of the pattern at 16 pixels also keeps the flowing half-UV face aligned.
FLUID_SHADES = {
    'liquid': (_liquid, (186, 199, 209, 216, 227, 252)),
    'viscous': (_viscous, (170, 184, 196, 205, 212, 223, 246)),
    'gas': (_mist, (222, 230, 237, 245, 252)),
}


def fluid_tile(kind, flowing, frame, frames=16):
    shade, ramp = FLUID_SHADES[kind]
    alpha = 200 if kind == 'gas' else 255
    t = (frame % frames) * math.tau / frames
    shift = (t if kind == 'gas' else -t) if flowing else 0
    tile = Image.new('LA', (16, 16))
    for y in range(16):
        for x in range(16):
            value = shade(x * math.tau / 16, y * math.tau / 16 + shift, t, flowing)
            level = round(max(0, min(1, value)) * (len(ramp) - 1))
            tile.putpixel((x, y), (ramp[level], alpha))
    return tile


def render_fluid_strip(kind, flowing, frames=16):
    """Use four byte-identical quadrants for the flowing sprite's rotated half-UVs."""
    size = 32 if flowing else 16
    img = Image.new('LA', (size, size * frames))
    for f in range(frames):
        tile = fluid_tile(kind, flowing, f, frames)
        for y in range(0, size, 16):
            for x in range(0, size, 16):
                img.paste(tile, (x, size * f + y))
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
