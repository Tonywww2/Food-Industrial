#!/usr/bin/env python3
"""Looks at every frame of a film for what a viewer would notice as a fault.

Run: python tools/fi.py trailer check <film.mp4> [frames per bar]
Decodes the film small and prints the number of frames, the cuts (with a bar length also those off the bar lines), other
sudden changes, and stretches where the picture stands still. Uses ffmpeg from the PATH, else from the recording instance.
"""
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile

import numpy as np

WIDTH, HEIGHT = 160, 90
CUT = 12          # mean change of grey from one frame to the next, of 255
STILL = 3         # identical frames in a row worth a mention


def ffmpeg():
    found = shutil.which('ffmpeg')
    if found:
        return found
    game = pathlib.Path(os.environ.get('APPDATA', '')) / 'PrismLauncher' / 'instances' / 'FI-Trailer' / 'minecraft'
    for path in game.glob('ffmpeg/**/ffmpeg.exe'):
        return str(path)
    sys.exit('no ffmpeg: neither on the PATH nor in the recording instance')


def changes(film):
    """The mean change of grey from each frame to the next, and what ffmpeg complained about."""
    command = [ffmpeg(), '-v', 'error', '-i', film, '-an', '-vf', f'scale={WIDTH}:{HEIGHT}:flags=area,format=gray',
               '-fps_mode', 'passthrough', '-f', 'rawvideo', '-']
    last, out = None, []
    with tempfile.TemporaryFile() as complaints, subprocess.Popen(command, stdout=subprocess.PIPE, stderr=complaints) as process:
        while len(data := process.stdout.read(WIDTH * HEIGHT)) == WIDTH * HEIGHT:
            frame = np.frombuffer(data, np.uint8).astype(np.float32)
            out.append(0.0 if last is None else float(np.abs(frame - last).mean()))
            last = frame
        process.wait()
        complaints.seek(0)
        return np.array(out), complaints.read().decode(errors='replace').strip()


def runs(flags):
    """(first, last) of every stretch of true values."""
    edges = np.flatnonzero(np.diff(np.concatenate(([0], flags.astype(int), [0]))))
    return [(int(a), int(b) - 1) for a, b in zip(edges[::2], edges[1::2])]


def main(args):
    if not args:
        print(__doc__.strip())
        return 2
    change, errors = changes(args[0])
    bar = int(args[1]) if len(args) > 1 else 0
    cuts = [int(i) for i in np.flatnonzero(change > CUT)]
    usual = np.array([np.median(change[max(0, i - 12):i + 13]) for i in range(len(change))])
    sudden = [int(i) for i in np.flatnonzero(change > 3 * usual + 1.2) if i not in cuts]
    still = [(a, b) for a, b in runs(np.concatenate(([False], change[1:] == 0))) if b - a + 1 >= STILL]
    print(f'{len(change)} frames, decoding errors: {errors or "none"}')
    print(f'{len(cuts)} cuts: {cuts}')
    if bar:
        print(f'cuts off the bar lines: {[i for i in cuts if i % bar] or "none"}')
    print(f'other sudden changes: {sudden or "none"}')
    print(f'standing still: {still or "none"}')
    return 1 if errors or not len(change) else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
