#!/usr/bin/env python3
"""Runs a PowerShell script of this folder, so that these go through tools/fi.py like every other tool.

Run: python tools/fi.py trailer setup | build | run <script.txt> [seconds] | stop
"""
import pathlib
import subprocess
import sys


def main(name, args):
    if sys.platform != 'win32':
        print(f'[trailer {name}] needs Windows: it works on an instance of Prism Launcher')
        return 2
    script = pathlib.Path(__file__).resolve().parent / f'{name}.ps1'
    return subprocess.run(['powershell', '-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', str(script), *args]).returncode


if __name__ == '__main__':
    sys.exit(main(sys.argv[1], sys.argv[2:]))
