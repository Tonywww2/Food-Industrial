#!/usr/bin/env python3
"""Custom modded_entity specs and High-Version Jappa (1.21-26.1) Box-UV textures for Food Industrial animals:
- civet (adult, 64x32, 12 cubes) + civet_baby (32x32, 10 cubes)
- beaver (adult, 64x64, 14 cubes) + beaver_baby (48x32, 11 cubes)
- duck (adult, 64x32, 11 cubes) + duck_baby (32x32, 10 cubes)

Writes:
  src/main/resources-tools/assets/foodindustrial/textures/entity/<id>.png
  tools/models/specs/entity/<id>.json

Run: python tools/fi.py models entities
"""
import copy
import json
import sys
import numpy as np
from PIL import Image

from lib import paths, png

sys.dont_write_bytecode = True
ROOT = paths.ROOT
TEX_OUT = paths.TEXTURES / 'entity'
SPEC_OUT = paths.TOOLS / 'models' / 'specs' / 'entity'

def rgb(h):
    h = h.lstrip('#')
    return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], dtype=np.uint8)


class Ramp:
    """9-level smooth hue-shifted palette (levels -2.0 to +2.0 in 0.5 steps)."""
    def __init__(self, *hexes):
        cs = [rgb(c).astype(float) for c in hexes]
        if len(cs) == 9:
            self.nine = np.array(cs)
        elif len(cs) == 5:
            self.nine = np.array([cs[i // 2] if i % 2 == 0 else (cs[i // 2] + cs[i // 2 + 1]) / 2 for i in range(9)])
        else:
            raise ValueError('Ramp expects 5 or 9 colors')

    def at(self, lv):
        idx = int(min(2.0, max(-2.0, round(lv * 2) / 2)) * 2) + 4
        return np.clip(np.round(self.nine[idx]), 0, 255).astype(np.uint8)


class Grain:
    def __init__(self, seed):
        self.state = (seed * 2654435761) % (2 ** 32) or 1

    def next(self, n):
        self.state = (1103515245 * self.state + 12345) % (2 ** 31)
        return (self.state >> 8) % n


class Atlas:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.img = np.zeros((h, w, 4), dtype=np.uint8)
        self.occ = np.zeros((h, w), dtype=bool)

    def claim(self, u, v, w, h, d, name=''):
        assert u >= 0 and v >= 0 and u + 2 * d + 2 * w <= self.w and v + d + h <= self.h, (
            f'{name}: UV ({u},{v}) size ({w},{h},{d}) exceeds atlas ({self.w},{self.h})'
        )
        top_box = self.occ[v:v + d, u + d:u + d + 2 * w]
        side_box = self.occ[v + d:v + d + h, u:u + 2 * d + 2 * w]
        assert not top_box.any() and not side_box.any(), f'{name}: Box-UV overlap at ({u},{v})'
        top_box[:, :] = True
        side_box[:, :] = True

    def box(self, cube):
        u, v = cube['uv_offset']
        w = int(round(cube['to'][0] - cube['from'][0]))
        h = int(round(cube['to'][1] - cube['from'][1]))
        d = int(round(cube['to'][2] - cube['from'][2]))
        self.claim(u, v, w, h, d, cube['name'])
        return BoxView(self.img, u, v, w, h, d)

    def save(self, path):
        png.save(Image.fromarray(self.img, 'RGBA'), path)


class BoxView:
    """Intuitive per-face pixel painter over a cube's exact Box-UV net (verified on Blockbench 5.2.2)."""
    def __init__(self, img, u, v, w, h, d):
        self.img, self.u, self.v, self.w, self.h, self.d = img, u, v, w, h, d

    def _put(self, px, py, col):
        self.img[py, px, :3] = col
        self.img[py, px, 3] = 255

    def front(self, x, y, col):
        if 0 <= x < self.w and 0 <= y < self.h:
            self._put(self.u + self.d + x, self.v + self.d + y, col)

    def back(self, x, y, col):
        if 0 <= x < self.w and 0 <= y < self.h:
            self._put(self.u + 2 * self.d + self.w + x, self.v + self.d + y, col)

    def left(self, z, y, col):
        if 0 <= z < self.d and 0 <= y < self.h:
            self._put(self.u + (self.d - 1 - z), self.v + self.d + y, col)

    def right(self, z, y, col):
        if 0 <= z < self.d and 0 <= y < self.h:
            self._put(self.u + self.d + self.w + z, self.v + self.d + y, col)

    def both_sides(self, z, y, col):
        self.left(z, y, col)
        self.right(z, y, col)

    def top(self, x, z, col):
        if 0 <= x < self.w and 0 <= z < self.d:
            self._put(self.u + self.d + x, self.v + (self.d - 1 - z), col)

    def bottom(self, x, z, col):
        if 0 <= x < self.w and 0 <= z < self.d:
            self._put(self.u + self.d + self.w + x, self.v + z, col)

    def fill_fur(self, ramp, seed, top_lv=0.65, side_top=0.35, side_bot=-0.55, bot_lv=-0.95, belly_ramp=None):
        g = Grain(seed)
        w, h, d = self.w, self.h, self.d
        for z in range(d):
            for x in range(w):
                edge_d = -0.25 if (w >= 3 and (x == 0 or x == w - 1)) else 0.0
                tuft = (-0.25, 0.0, 0.25, 0.0)[g.next(4)]
                self.top(x, z, ramp.at(top_lv + edge_d + tuft))
        br = belly_ramp or ramp
        blv = 0.20 if belly_ramp else bot_lv
        for z in range(d):
            for x in range(w):
                tuft = (-0.20, 0.0, 0.20)[g.next(3)]
                self.bottom(x, z, br.at(blv + tuft))
        for y in range(h):
            t = y / max(1, h - 1)
            base_lv = side_top + (side_bot - side_top) * t
            use_belly = (belly_ramp is not None and h >= 4 and y == h - 1)
            for z in range(d):
                lv_l = base_lv + (-0.22, 0.0, 0.22, 0.0)[g.next(4)]
                lv_r = base_lv + (-0.22, 0.0, 0.22, 0.0)[g.next(4)]
                if use_belly:
                    self.left(z, y, belly_ramp.at(0.20 + (-0.15, 0.0, 0.15)[g.next(3)]))
                    self.right(z, y, belly_ramp.at(0.20 + (-0.15, 0.0, 0.15)[g.next(3)]))
                else:
                    self.left(z, y, ramp.at(lv_l))
                    self.right(z, y, ramp.at(lv_r))
        for y in range(h):
            t = y / max(1, h - 1)
            base_lv = side_top + (side_bot - side_top) * t
            use_belly = (belly_ramp is not None and h >= 4 and y == h - 1)
            for x in range(w):
                if use_belly:
                    self.front(x, y, belly_ramp.at(0.25 + (-0.15, 0.0, 0.15)[g.next(3)]))
                    self.back(x, y, belly_ramp.at(-0.05 + (-0.15, 0.0, 0.15)[g.next(3)]))
                else:
                    self.front(x, y, ramp.at(base_lv + 0.15 + (-0.15, 0.0, 0.15)[g.next(3)]))
                    self.back(x, y, ramp.at(base_lv - 0.15 + (-0.15, 0.0, 0.15)[g.next(3)]))


def mk_cube(name, frm, to, uv, rot=None, origin=None):
    c = {'name': name, 'from': list(frm), 'to': list(to), 'uv_offset': list(uv)}
    if rot:
        c['rotation'] = list(rot)
    if origin:
        c['origin'] = list(origin)
    return c


SPECS = {
  "civet": {
    "id": "civet",
    "tex_w": 64,
    "tex_h": 32,
    "groups": [
      {
        "name": "body",
        "origin": [
          0,
          7,
          0
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "torso",
            "from": [
              -2.5,
              5,
              -5.5
            ],
            "to": [
              2.5,
              9,
              6.5
            ],
            "uv_offset": [
              0,
              14
            ]
          },
          {
            "name": "neck",
            "from": [
              -1.5,
              7.25,
              -7.5
            ],
            "to": [
              1.5,
              9.25,
              -5.5
            ],
            "uv_offset": [
              34,
              24
            ],
            "rotation": [
              -15,
              0,
              0
            ],
            "origin": [
              0,
              8.25,
              -5.5
            ]
          }
        ]
      },
      {
        "name": "head",
        "origin": [
          0,
          9,
          -6.5
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "skull",
            "from": [
              -2.5,
              7,
              -11.5
            ],
            "to": [
              2.5,
              11,
              -6.5
            ],
            "uv_offset": [
              0,
              0
            ]
          },
          {
            "name": "snout",
            "from": [
              -1.5,
              7,
              -13.5
            ],
            "to": [
              1.5,
              9,
              -11.5
            ],
            "uv_offset": [
              20,
              0
            ]
          },
          {
            "name": "ear_left",
            "from": [
              1,
              11,
              -8.5
            ],
            "to": [
              3,
              13,
              -7.5
            ],
            "uv_offset": [
              32,
              0
            ]
          },
          {
            "name": "ear_right",
            "from": [
              -3,
              11,
              -8.5
            ],
            "to": [
              -1,
              13,
              -7.5
            ],
            "uv_offset": [
              38,
              0
            ]
          }
        ]
      },
      {
        "name": "tail1",
        "origin": [
          0,
          8,
          6.5
        ],
        "rotation": [
          22,
          0,
          0
        ],
        "cubes": [
          {
            "name": "tail_base",
            "from": [
              -1,
              7,
              6.5
            ],
            "to": [
              1,
              9,
              12.5
            ],
            "uv_offset": [
              34,
              14
            ]
          }
        ],
        "children": [
          {
            "name": "tail2",
            "origin": [
              0,
              8,
              12.5
            ],
            "rotation": [
              -32,
              0,
              0
            ],
            "cubes": [
              {
                "name": "tail_tip",
                "from": [
                  -1,
                  7,
                  12.5
                ],
                "to": [
                  1,
                  9,
                  18.5
                ],
                "uv_offset": [
                  44,
                  0
                ]
              }
            ]
          }
        ]
      },
      {
        "name": "leg_fl",
        "origin": [
          1.5,
          5,
          -4
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_fl_c",
            "from": [
              0.5,
              0,
              -5
            ],
            "to": [
              2.5,
              5,
              -3
            ],
            "uv_offset": [
              20,
              6
            ]
          }
        ]
      },
      {
        "name": "leg_fr",
        "origin": [
          -1.5,
          5,
          -4
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_fr_c",
            "from": [
              -2.5,
              0,
              -5
            ],
            "to": [
              -0.5,
              5,
              -3
            ],
            "uv_offset": [
              28,
              6
            ]
          }
        ]
      },
      {
        "name": "leg_bl",
        "origin": [
          1.5,
          5,
          4.5
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_bl_c",
            "from": [
              0.5,
              0,
              3.5
            ],
            "to": [
              2.5,
              5,
              5.5
            ],
            "uv_offset": [
              50,
              14
            ]
          }
        ]
      },
      {
        "name": "leg_br",
        "origin": [
          -1.5,
          5,
          4.5
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_br_c",
            "from": [
              -2.5,
              0,
              3.5
            ],
            "to": [
              -0.5,
              5,
              5.5
            ],
            "uv_offset": [
              50,
              22
            ]
          }
        ]
      }
    ]
  },
  "civet_baby": {
    "id": "civet_baby",
    "tex_w": 32,
    "tex_h": 32,
    "groups": [
      {
        "name": "body",
        "origin": [
          0,
          4.5,
          0
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "torso",
            "from": [
              -2,
              3,
              -3
            ],
            "to": [
              2,
              6,
              3
            ],
            "uv_offset": [
              0,
              12
            ]
          }
        ]
      },
      {
        "name": "head",
        "origin": [
          0,
          6.5,
          -3
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "skull",
            "from": [
              -2.5,
              4.5,
              -7
            ],
            "to": [
              2.5,
              8.5,
              -3
            ],
            "uv_offset": [
              0,
              0
            ]
          },
          {
            "name": "snout",
            "from": [
              -1.5,
              4.5,
              -9
            ],
            "to": [
              1.5,
              6.5,
              -7
            ],
            "uv_offset": [
              18,
              0
            ]
          },
          {
            "name": "ear_left",
            "from": [
              1,
              8.5,
              -5
            ],
            "to": [
              3,
              10.5,
              -4
            ],
            "uv_offset": [
              18,
              4
            ]
          },
          {
            "name": "ear_right",
            "from": [
              -3,
              8.5,
              -5
            ],
            "to": [
              -1,
              10.5,
              -4
            ],
            "uv_offset": [
              24,
              4
            ]
          }
        ]
      },
      {
        "name": "tail",
        "origin": [
          0,
          5,
          3
        ],
        "rotation": [
          -26,
          0,
          0
        ],
        "cubes": [
          {
            "name": "tail_c",
            "from": [
              -1,
              4,
              3
            ],
            "to": [
              1,
              6,
              8
            ],
            "uv_offset": [
              18,
              21
            ]
          }
        ]
      },
      {
        "name": "leg_fl",
        "origin": [
          1,
          3,
          -2
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_fl_c",
            "from": [
              0,
              0,
              -3
            ],
            "to": [
              2,
              3,
              -1
            ],
            "uv_offset": [
              0,
              22
            ]
          }
        ]
      },
      {
        "name": "leg_fr",
        "origin": [
          -1,
          3,
          -2
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_fr_c",
            "from": [
              -2,
              0,
              -3
            ],
            "to": [
              0,
              3,
              -1
            ],
            "uv_offset": [
              8,
              22
            ]
          }
        ]
      },
      {
        "name": "leg_bl",
        "origin": [
          1,
          3,
          2
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_bl_c",
            "from": [
              0,
              0,
              1
            ],
            "to": [
              2,
              3,
              3
            ],
            "uv_offset": [
              20,
              10
            ]
          }
        ]
      },
      {
        "name": "leg_br",
        "origin": [
          -1,
          3,
          2
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_br_c",
            "from": [
              -2,
              0,
              1
            ],
            "to": [
              0,
              3,
              3
            ],
            "uv_offset": [
              20,
              15
            ]
          }
        ]
      }
    ]
  },
  "beaver": {
    "id": "beaver",
    "tex_w": 64,
    "tex_h": 64,
    "groups": [
      {
        "name": "body",
        "origin": [
          0,
          5.5,
          0
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "torso",
            "from": [
              -4,
              2.5,
              -5
            ],
            "to": [
              4,
              8.5,
              6
            ],
            "uv_offset": [
              0,
              0
            ]
          },
          {
            "name": "rump",
            "from": [
              -3,
              3,
              6
            ],
            "to": [
              3,
              8,
              8
            ],
            "uv_offset": [
              38,
              0
            ]
          }
        ]
      },
      {
        "name": "head",
        "origin": [
          0,
          6.5,
          -5
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "skull",
            "from": [
              -3,
              4,
              -10
            ],
            "to": [
              3,
              9,
              -5
            ],
            "uv_offset": [
              0,
              18
            ]
          },
          {
            "name": "snout",
            "from": [
              -2,
              4,
              -12
            ],
            "to": [
              2,
              7,
              -10
            ],
            "uv_offset": [
              22,
              18
            ]
          },
          {
            "name": "teeth",
            "from": [
              -1,
              3,
              -12
            ],
            "to": [
              1,
              4,
              -11
            ],
            "uv_offset": [
              34,
              18
            ]
          },
          {
            "name": "ear_left",
            "from": [
              1.5,
              8.5,
              -7
            ],
            "to": [
              3.5,
              10.5,
              -6
            ],
            "uv_offset": [
              34,
              21
            ]
          },
          {
            "name": "ear_right",
            "from": [
              -3.5,
              8.5,
              -7
            ],
            "to": [
              -1.5,
              10.5,
              -6
            ],
            "uv_offset": [
              40,
              21
            ]
          }
        ]
      },
      {
        "name": "tail",
        "origin": [
          0,
          3.5,
          8
        ],
        "rotation": [
          10,
          0,
          0
        ],
        "cubes": [
          {
            "name": "tail_root",
            "from": [
              -1.5,
              3,
              8
            ],
            "to": [
              1.5,
              5,
              10
            ],
            "uv_offset": [
              38,
              8
            ]
          },
          {
            "name": "tail_paddle",
            "from": [
              -2.5,
              3,
              10
            ],
            "to": [
              2.5,
              4,
              17
            ],
            "uv_offset": [
              0,
              30
            ]
          },
          {
            "name": "tail_tip",
            "from": [
              -1.5,
              3,
              17
            ],
            "to": [
              1.5,
              4,
              18
            ],
            "uv_offset": [
              24,
              30
            ]
          }
        ]
      },
      {
        "name": "leg_fl",
        "origin": [
          2.5,
          2.5,
          -3
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_fl_c",
            "from": [
              1.5,
              0,
              -4
            ],
            "to": [
              3.5,
              3,
              -2
            ],
            "uv_offset": [
              0,
              40
            ]
          }
        ]
      },
      {
        "name": "leg_fr",
        "origin": [
          -2.5,
          2.5,
          -3
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_fr_c",
            "from": [
              -3.5,
              0,
              -4
            ],
            "to": [
              -1.5,
              3,
              -2
            ],
            "uv_offset": [
              8,
              40
            ]
          }
        ]
      },
      {
        "name": "leg_bl",
        "origin": [
          2.5,
          2.5,
          4.0
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_bl_c",
            "from": [
              1.5,
              0,
              2.5
            ],
            "to": [
              3.5,
              3,
              5.5
            ],
            "uv_offset": [
              16,
              40
            ]
          }
        ]
      },
      {
        "name": "leg_br",
        "origin": [
          -2.5,
          2.5,
          4.0
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_br_c",
            "from": [
              -3.5,
              0,
              2.5
            ],
            "to": [
              -1.5,
              3,
              5.5
            ],
            "uv_offset": [
              26,
              40
            ]
          }
        ]
      }
    ]
  },
  "beaver_baby": {
    "id": "beaver_baby",
    "tex_w": 48,
    "tex_h": 32,
    "groups": [
      {
        "name": "body",
        "origin": [
          0,
          4,
          0
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "torso",
            "from": [
              -2.5,
              2,
              -3
            ],
            "to": [
              2.5,
              6,
              3
            ],
            "uv_offset": [
              0,
              0
            ]
          }
        ]
      },
      {
        "name": "head",
        "origin": [
          0,
          5,
          -3
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "skull",
            "from": [
              -2.5,
              3,
              -7
            ],
            "to": [
              2.5,
              7,
              -3
            ],
            "uv_offset": [
              0,
              11
            ]
          },
          {
            "name": "snout",
            "from": [
              -1.5,
              3,
              -8
            ],
            "to": [
              1.5,
              5,
              -7
            ],
            "uv_offset": [
              18,
              11
            ]
          },
          {
            "name": "teeth",
            "from": [
              -1,
              2,
              -8
            ],
            "to": [
              1,
              3,
              -7
            ],
            "uv_offset": [
              18,
              15
            ]
          },
          {
            "name": "ear_left",
            "from": [
              1.5,
              7,
              -5
            ],
            "to": [
              2.5,
              8,
              -4
            ],
            "uv_offset": [
              26,
              11
            ]
          },
          {
            "name": "ear_right",
            "from": [
              -2.5,
              7,
              -5
            ],
            "to": [
              -1.5,
              8,
              -4
            ],
            "uv_offset": [
              30,
              11
            ]
          }
        ]
      },
      {
        "name": "tail",
        "origin": [
          0,
          3,
          3
        ],
        "rotation": [
          8,
          0,
          0
        ],
        "cubes": [
          {
            "name": "tail_paddle",
            "from": [
              -1.5,
              2.5,
              3
            ],
            "to": [
              1.5,
              3.5,
              8
            ],
            "uv_offset": [
              22,
              0
            ]
          }
        ]
      },
      {
        "name": "leg_fl",
        "origin": [
          1.5,
          2,
          -1.5
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_fl_c",
            "from": [
              0.5,
              0,
              -2.5
            ],
            "to": [
              2.5,
              2,
              -0.5
            ],
            "uv_offset": [
              0,
              21
            ]
          }
        ]
      },
      {
        "name": "leg_fr",
        "origin": [
          -1.5,
          2,
          -1.5
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_fr_c",
            "from": [
              -2.5,
              0,
              -2.5
            ],
            "to": [
              -0.5,
              2,
              -0.5
            ],
            "uv_offset": [
              8,
              21
            ]
          }
        ]
      },
      {
        "name": "leg_bl",
        "origin": [
          1.5,
          2,
          2
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_bl_c",
            "from": [
              0.5,
              0,
              1
            ],
            "to": [
              2.5,
              2,
              3
            ],
            "uv_offset": [
              16,
              21
            ]
          }
        ]
      },
      {
        "name": "leg_br",
        "origin": [
          -1.5,
          2,
          2
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "leg_br_c",
            "from": [
              -2.5,
              0,
              1
            ],
            "to": [
              -0.5,
              2,
              3
            ],
            "uv_offset": [
              24,
              21
            ]
          }
        ]
      }
    ]
  },
  "duck": {
    "id": "duck",
    "tex_w": 64,
    "tex_h": 32,
    "groups": [
      {
        "name": "body",
        "origin": [
          0,
          5.5,
          0
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "torso",
            "from": [
              -3,
              3,
              -4
            ],
            "to": [
              3,
              8,
              5
            ],
            "uv_offset": [
              0,
              0
            ]
          },
          {
            "name": "tail",
            "from": [
              -2,
              6,
              5
            ],
            "to": [
              2,
              8,
              8
            ],
            "uv_offset": [
              30,
              0
            ],
            "rotation": [
              -18,
              0,
              0
            ],
            "origin": [
              0,
              7,
              5
            ]
          }
        ]
      },
      {
        "name": "head",
        "origin": [
          0,
          8,
          -3.5
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "neck",
            "from": [
              -1.5,
              7,
              -5
            ],
            "to": [
              1.5,
              10,
              -2
            ],
            "uv_offset": [
              44,
              0
            ]
          },
          {
            "name": "skull",
            "from": [
              -2,
              10,
              -6
            ],
            "to": [
              2,
              14,
              -2
            ],
            "uv_offset": [
              0,
              15
            ]
          },
          {
            "name": "bill",
            "from": [
              -1.5,
              10.5,
              -9
            ],
            "to": [
              1.5,
              12.5,
              -6
            ],
            "uv_offset": [
              16,
              15
            ]
          }
        ]
      },
      {
        "name": "wing_left",
        "origin": [
          3,
          7.5,
          -1
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "wing_l_c",
            "from": [
              3,
              3.5,
              -3
            ],
            "to": [
              4,
              7.5,
              4
            ],
            "uv_offset": [
              28,
              15
            ]
          }
        ]
      },
      {
        "name": "wing_right",
        "origin": [
          -3,
          7.5,
          -1
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "wing_r_c",
            "from": [
              -4,
              3.5,
              -3
            ],
            "to": [
              -3,
              7.5,
              4
            ],
            "uv_offset": [
              44,
              15
            ]
          }
        ]
      },
      {
        "name": "leg_left",
        "origin": [
          1.5,
          3,
          0.5
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "shank_l",
            "from": [
              1,
              1,
              0
            ],
            "to": [
              2,
              3,
              1
            ],
            "uv_offset": [
              30,
              6
            ]
          },
          {
            "name": "foot_l",
            "from": [
              0,
              0,
              -2
            ],
            "to": [
              3,
              1,
              1
            ],
            "uv_offset": [
              34,
              6
            ]
          }
        ]
      },
      {
        "name": "leg_right",
        "origin": [
          -1.5,
          3,
          0.5
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "shank_r",
            "from": [
              -2,
              1,
              0
            ],
            "to": [
              -1,
              3,
              1
            ],
            "uv_offset": [
              46,
              6
            ]
          },
          {
            "name": "foot_r",
            "from": [
              -3,
              0,
              -2
            ],
            "to": [
              0,
              1,
              1
            ],
            "uv_offset": [
              50,
              6
            ]
          }
        ]
      }
    ]
  },
  "duck_baby": {
    "id": "duck_baby",
    "tex_w": 32,
    "tex_h": 32,
    "groups": [
      {
        "name": "body",
        "origin": [
          0,
          3.5,
          0
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "torso",
            "from": [
              -2,
              2,
              -2.5
            ],
            "to": [
              2,
              5,
              2.5
            ],
            "uv_offset": [
              0,
              0
            ]
          },
          {
            "name": "tail",
            "from": [
              -1,
              4,
              2.5
            ],
            "to": [
              1,
              5,
              4.5
            ],
            "uv_offset": [
              18,
              0
            ],
            "rotation": [
              -22,
              0,
              0
            ],
            "origin": [
              0,
              4.5,
              2.5
            ]
          }
        ]
      },
      {
        "name": "head",
        "origin": [
          0,
          5,
          -2
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "skull",
            "from": [
              -2,
              5,
              -4.5
            ],
            "to": [
              2,
              9,
              -0.5
            ],
            "uv_offset": [
              0,
              9
            ]
          },
          {
            "name": "bill",
            "from": [
              -1,
              5.5,
              -6.5
            ],
            "to": [
              1,
              6.5,
              -4.5
            ],
            "uv_offset": [
              16,
              9
            ]
          }
        ]
      },
      {
        "name": "wing_left",
        "origin": [
          2,
          4.5,
          0
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "wing_l_c",
            "from": [
              2,
              2.5,
              -1.5
            ],
            "to": [
              3,
              4.5,
              1.5
            ],
            "uv_offset": [
              16,
              13
            ]
          }
        ]
      },
      {
        "name": "wing_right",
        "origin": [
          -2,
          4.5,
          0
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "wing_r_c",
            "from": [
              -3,
              2.5,
              -1.5
            ],
            "to": [
              -2,
              4.5,
              1.5
            ],
            "uv_offset": [
              24,
              13
            ]
          }
        ]
      },
      {
        "name": "leg_left",
        "origin": [
          1,
          2,
          0.5
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "shank_l",
            "from": [
              0.5,
              1,
              0
            ],
            "to": [
              1.5,
              2,
              1
            ],
            "uv_offset": [
              0,
              19
            ]
          },
          {
            "name": "foot_l",
            "from": [
              0,
              0,
              -1
            ],
            "to": [
              2,
              1,
              1
            ],
            "uv_offset": [
              4,
              19
            ]
          }
        ]
      },
      {
        "name": "leg_right",
        "origin": [
          -1,
          2,
          0.5
        ],
        "rotation": [
          0,
          0,
          0
        ],
        "cubes": [
          {
            "name": "shank_r",
            "from": [
              -1.5,
              1,
              0
            ],
            "to": [
              -0.5,
              2,
              1
            ],
            "uv_offset": [
              12,
              19
            ]
          },
          {
            "name": "foot_r",
            "from": [
              -2,
              0,
              -1
            ],
            "to": [
              0,
              1,
              1
            ],
            "uv_offset": [
              16,
              19
            ]
          }
        ]
      }
    ]
  }
}

# ====================================================================================================================
# HIGH-VERSION JAPPA HUE-SHIFTED 9-LEVEL PALETTES
# (Highlights shift warm & sunlit; shadows shift rich & cool plum/slate/espresso — never flat muddy grey!)
# ====================================================================================================================

# 1. Civet (灵猫): warm sunlit parchment-taupe -> smoky sand-grey -> cool slate-umber shadows; rich charcoal-plum mask
J_CIVET_FUR = Ramp(
    '#3e393c', '#524b4a', '#685f59', '#7d7369', '#928778', '#a59a87', '#b8ad98', '#ccc1ab', '#dfd5bf'
)
J_CIVET_CREAM = Ramp(
    '#7c726d', '#988e84', '#b4aa9c', '#cbc2b2', '#dfd7c6', '#ede6d6', '#f6f0e2', '#fbf7ec', '#fffcf4'
)
J_CIVET_DARK = Ramp(
    '#141218', '#1e1b22', '#29252c', '#363138', '#443f45', '#544e53', '#665f62', '#7a7274', '#908787'
)
J_CIVET_EYE = Ramp('#5c300c', '#9c5a14', '#d88e20', '#f4be42', '#fff09c')
J_CIVET_NOSE = Ramp('#22171b', '#38242a', '#52343a', '#6e494f', '#8e656a')

# 2. Beaver (河狸): glowing amber-chestnut highlights -> rich cinnamon-mahogany mid -> cool plum-espresso shadows
J_BEAVER_FUR = Ramp(
    '#2b1716', '#3e211b', '#522d20', '#663a26', '#7a482d', '#8e5837', '#a26a43', '#b67e52', '#ca9666'
)
J_BEAVER_BELLY = Ramp(
    '#523226', '#6b4432', '#84583f', '#9d6e4f', '#b48562', '#c89c77', '#dab38e', '#e9caa6', '#f5dfc0'
)
J_BEAVER_DARK = Ramp(
    '#191114', '#261a1c', '#352525', '#46322f', '#57403b', '#695048', '#7c6258', '#90766a', '#a58c7e'
)
J_BEAVER_TAIL = Ramp(
    '#17161c', '#201f27', '#2b2a33', '#36353f', '#43424c', '#51505b', '#61606b', '#73727d', '#888792'
)
J_BEAVER_TOOTH = Ramp('#997a52', '#baa072', '#d9c392', '#efe0b6', '#fdf6df')

# 3. Duck (褐色麻鸭 + 26.1 绒毛雏鸭): luminous honey-buff highlights -> cinnamon plumage -> cool chocolate-plum shadows
J_DUCK_FUR = Ramp(
    '#2f1c18', '#45291e', '#5d3826', '#75492f', '#8c5c39', '#a27148', '#b7875a', '#cba070', '#dfba8a'
)
J_DUCK_BREAST = Ramp(
    '#664938', '#805e46', '#9b7657', '#b48f6c', '#caa782', '#ddbe9a', '#ecd3b3', '#f6e4ca', '#fdf3e2'
)
J_DUCK_DARK = Ramp(
    '#1c1214', '#2a1b1b', '#3b2622', '#4d332a', '#604234', '#745341', '#896650', '#9f7c62', '#b69478'
)
J_DUCK_TEAL = Ramp(
    '#0d2b36', '#144450', '#1c606a', '#267e84', '#339d9b', '#48b9b1', '#67d2c6', '#92e8dc', '#c6f8ef'
)
J_DUCK_BILL = Ramp(
    '#7d310c', '#a3440e', '#c95c12', '#e47619', '#f49326', '#fcae3c', '#ffc759', '#ffdd82', '#fff0b3'
)
# 26.1 Baby Duckling down (inspired by 26.1 chicken_warm_baby golden-peach warmth!)
J_DUCK_DOWN = Ramp(
    '#7d4c19', '#9f6620', '#c28529', '#dda435', '#f0be45', '#fad45c', '#ffe57a', '#fff1a1', '#fffad0'
)
J_DUCK_CAP = Ramp(
    '#3e271a', '#573822', '#724c2b', '#8d6236', '#a77a45', '#be9358', '#d3ad6f', '#e6c88c', '#f5e0ae'
)

EYE_DEEP = rgb('#141218')
EYE_SOFT = rgb('#26222c')
EYE_SPEC = rgb('#eef4f8')


def painter_fur(b, ramp, seed, top_lv=0.65, side_top=0.45, side_bot=-0.55, bot_lv=-0.95,
                belly_ramp=None, tufted_belly=True, belly_tuft_lv=0.35,
                ao_top=False, ao_bottom=False, ao_front=False, ao_back=False):
    """Painterly Jappa fur/plumage base with soft directional flow, organic tufted belly fringe, and optional joint AO."""
    g = Grain(seed)
    w, h, d = b.w, b.h, b.d

    # Soft directional multi-pixel flow field (avoids random single-pixel noise!)
    # Top face: gentle crown highlight along center, warm sunlit center-front, soft longitudinal brushstrokes
    for z in range(d):
        for x in range(w):
            cx = abs((x + 0.5) - w / 2.0) / max(1.0, w / 2.0)
            crown = (1.0 - cx) * 0.45 - 0.15
            stroke = (-0.25, 0.0, 0.20, 0.35)[(z // 2 + x + g.next(2)) % 4]
            lv = top_lv + crown + stroke
            if ao_front and z == 0:
                lv -= 0.45
            if ao_back and z == d - 1:
                lv -= 0.40
            b.top(x, z, ramp.at(lv))

    # Bottom face: warm counter-shaded belly with soft center light & perimeter AO
    br = belly_ramp or ramp
    blv = 0.25 if belly_ramp else bot_lv
    for z in range(d):
        for x in range(w):
            edge_ao = -0.35 if (x == 0 or x == w - 1 or z == 0 or z == d - 1) else 0.15
            b.bottom(x, z, br.at(blv + edge_ao + (-0.15, 0.0, 0.15)[(x + z) % 3]))

    # Side faces (left/right): smooth vertical form gradient + organic 1-2px tufted belly border (never ruler-straight!)
    for side_fn, s_off in ((b.left, 0), (b.right, 17)):
        gs = Grain(seed + 31 + s_off)
        for z in range(d):
            # Tufted belly height varies organically by 0..1 px along body length
            tuft_h = 1 + (1 if (tufted_belly and belly_ramp is not None and h >= 4 and (z % 3 == 1 or gs.next(3) == 0)) else 0)
            for y in range(h):
                t = y / max(1, h - 1)
                base_lv = side_top + (side_bot - side_top) * t
                # Soft longitudinal fur cluster flow (2px coherent tufts)
                flow = (-0.25, 0.0, 0.25, 0.10)[(z // 2 + y + gs.next(2)) % 4]
                if ao_top and y == 0:
                    base_lv -= 0.45
                if ao_bottom and y == h - 1:
                    base_lv -= 0.45
                if ao_front and z == 0:
                    base_lv -= 0.35
                if ao_back and z == d - 1:
                    base_lv -= 0.35
                if belly_ramp is not None and h >= 3 and y >= h - tuft_h:
                    if tuft_h >= 2 and y == h - tuft_h:
                        bl = belly_tuft_lv + (-0.15, 0.0, 0.15)[(z + y) % 3]
                    else:
                        bl = 0.25 - (0.20 if tuft_h >= 2 else 0.0) + (-0.15, 0.0, 0.15)[(z + y) % 3]
                    side_fn(z, y, belly_ramp.at(bl))
                else:
                    side_fn(z, y, ramp.at(base_lv + flow))

    # Front & back faces: soft curved shading + optional tufted belly chest
    for y in range(h):
        t = y / max(1, h - 1)
        base_lv = side_top + (side_bot - side_top) * t
        for x in range(w):
            cx = abs((x + 0.5) - w / 2.0) / max(1.0, w / 2.0)
            round_l = (1.0 - cx) * 0.30 - 0.10
            in_belly = (belly_ramp is not None and h >= 4 and y >= h - (2 if 0 < x < w - 1 else 1))
            if in_belly:
                b.front(x, y, belly_ramp.at(0.40 - (y - (h - 2)) * 0.25 + round_l))
                b.back(x, y, belly_ramp.at(0.05 - (y - (h - 2)) * 0.25 + round_l))
            else:
                fl = base_lv + 0.15 + round_l + (-0.15, 0.0, 0.15)[(x + y) % 3]
                bl = base_lv - 0.20 + round_l + (-0.15, 0.0, 0.15)[(x + y) % 3]
                if ao_top and y == 0:
                    fl -= 0.40; bl -= 0.40
                b.front(x, y, ramp.at(fl))
                b.back(x, y, ramp.at(bl))


# ====================================================================================================================
# 1. ADULT CIVET (灵猫) — High-Version Jappa Overhaul
# ====================================================================================================================
def paint_civet_jappa():
    spec = copy.deepcopy(SPECS['civet'])
    atlas = Atlas(spec['tex_w'], spec['tex_h'])
    groups = spec['groups']

    # Torso (5x4x12): draped smoky-taupe coat with warm-lit spine, soft tufted cream belly, painterly civet rosettes,
    # subtle shoulder/hip AO, and iconic black-and-cream throat collar!
    b = atlas.box(groups[0]['cubes'][0])
    painter_fur(b, J_CIVET_FUR, 1101, top_lv=0.65, side_top=0.45, side_bot=-0.45,
                belly_ramp=J_CIVET_CREAM, tufted_belly=True)
    # Soft dark dorsal spine ribbon with organic width variation (classic palm civet back stripes!)
    for z in range(12):
        b.top(2, z, J_CIVET_DARK.at(-0.25 if z % 3 != 1 else 0.15))
        # Flanking broken dorsal stripes (soft warm-dark edge)
        if z in (1, 2, 5, 6, 9, 10):
            b.top(1, z, J_CIVET_FUR.at(-1.25 if z % 2 == 0 else -0.85))
            b.top(3, z, J_CIVET_FUR.at(-1.25 if z % 2 == 0 else -0.85))
    # Painterly civet flank rosettes: 2-pixel soft-edged clusters (dark core + smoky-brown halo)
    rosettes = ((2, 0), (5, 1), (8, 0), (10, 1), (4, 2), (7, 2))
    for z, y in rosettes:
        b.both_sides(z, y, J_CIVET_DARK.at(0.15))
        if z + 1 < 12:
            b.both_sides(z + 1, y, J_CIVET_FUR.at(-1.15))
        if y > 0:
            b.both_sides(z, y - 1, J_CIVET_FUR.at(-0.75))
    # Subtle baked AO right above leg sockets (z=1..2 and z=9..10 on bottom side edge)
    for z in (1, 2, 9, 10):
        b.both_sides(z, 3, J_CIVET_CREAM.at(-0.65))
    # Crisp layered civet throat/shoulder collar (dark collar over bright cream chest bib)
    for x in range(5):
        b.front(x, 0, J_CIVET_FUR.at(0.35 if x != 2 else -0.8))
        b.front(x, 1, J_CIVET_DARK.at(-0.1 if x in (1, 2, 3) else 0.35))
        b.front(x, 2, J_CIVET_CREAM.at(0.75 if x in (1, 2, 3) else 0.45))
        b.front(x, 3, J_CIVET_CREAM.at(0.30))
    b.both_sides(0, 1, J_CIVET_DARK.at(0.15))
    b.both_sides(0, 2, J_CIVET_CREAM.at(0.65))

    # Neck (3x2x2): soft shaded collar transition into head
    bn = atlas.box(groups[0]['cubes'][1])
    painter_fur(bn, J_CIVET_FUR, 1102, top_lv=0.20, side_top=0.15, side_bot=-0.35, belly_ramp=J_CIVET_CREAM, ao_front=True)
    for z in range(2):
        bn.top(1, z, J_CIVET_DARK.at(0.15))
        bn.both_sides(z, 1, J_CIVET_CREAM.at(0.55))

    # Head Skull (5x4x5): Jappa sculpted bandit mask, warm-cream brow dots & cheek fluff, glowing amber eyes!
    bh = atlas.box(groups[1]['cubes'][0])
    painter_fur(bh, J_CIVET_FUR, 1103, top_lv=0.65, side_top=0.35, side_bot=-0.25, belly_ramp=J_CIVET_CREAM)
    # Soft dark crown stripe + warm cream brow spots right above eyes
    for z in range(5):
        bh.top(2, z, J_CIVET_DARK.at(-0.15 if z < 3 else 0.35))
        if z in (1, 2):
            bh.top(1, z, J_CIVET_FUR.at(0.85)); bh.top(3, z, J_CIVET_FUR.at(0.85))
    bh.top(1, 0, J_CIVET_CREAM.at(0.85)); bh.top(3, 0, J_CIVET_CREAM.at(0.85))
    # Front face (5x4): high-craft Jappa facial mask!
    bh.front(0, 0, J_CIVET_FUR.at(0.40)); bh.front(1, 0, J_CIVET_CREAM.at(0.70)); bh.front(2, 0, J_CIVET_DARK.at(-0.15))
    bh.front(3, 0, J_CIVET_CREAM.at(0.70)); bh.front(4, 0, J_CIVET_FUR.at(0.40))
    # Eye row (y=1): expressive glowing amber outer iris + glossy dark pupil + deep mask bridge
    bh.front(0, 1, J_CIVET_EYE.at(0.95)); bh.front(1, 1, EYE_DEEP); bh.front(2, 1, J_CIVET_DARK.at(-0.55))
    bh.front(3, 1, EYE_DEEP); bh.front(4, 1, J_CIVET_EYE.at(0.95))
    # Lower cheeks (y=2..3): lush bright cream cheek fluff framing dark mask under-bridge
    bh.front(0, 2, J_CIVET_CREAM.at(0.85)); bh.front(1, 2, J_CIVET_CREAM.at(0.45)); bh.front(2, 2, J_CIVET_DARK.at(-0.20))
    bh.front(3, 2, J_CIVET_CREAM.at(0.45)); bh.front(4, 2, J_CIVET_CREAM.at(0.85))
    for x in range(5):
        bh.front(x, 3, J_CIVET_CREAM.at(0.35 if x in (1, 2, 3) else 0.15))
    # Side head: smooth dark eye-band tapering cleanly back into tufted cream cheeks
    for z in range(5):
        bh.both_sides(z, 0, J_CIVET_FUR.at(0.45 - z * 0.1))
        bh.both_sides(z, 1, J_CIVET_DARK.at(-0.25 + z * 0.25) if z < 3 else J_CIVET_FUR.at(-0.2))
        bh.both_sides(z, 2, J_CIVET_CREAM.at(0.80 - z * 0.15) if z < 4 else J_CIVET_FUR.at(0.1))
        bh.both_sides(z, 3, J_CIVET_CREAM.at(0.35 - z * 0.15))

    # Sleek Snout (3x2x2): sunlit cream whisker pads, cool charcoal nose bridge, rosy-dark glossy nose tip!
    bs = atlas.box(groups[1]['cubes'][1])
    painter_fur(bs, J_CIVET_CREAM, 1104, top_lv=0.60, side_top=0.60, side_bot=-0.10)
    for z in range(2):
        bs.top(1, z, J_CIVET_DARK.at(-0.25 if z == 0 else 0.15))
        bs.top(0, z, J_CIVET_CREAM.at(0.85)); bs.top(2, z, J_CIVET_CREAM.at(0.85))
    bs.front(1, 0, J_CIVET_NOSE.at(-0.90))
    bs.front(0, 0, J_CIVET_CREAM.at(0.95)); bs.front(2, 0, J_CIVET_CREAM.at(0.95))
    bs.front(1, 1, J_CIVET_DARK.at(0.15))
    bs.front(0, 1, J_CIVET_CREAM.at(0.45)); bs.front(2, 1, J_CIVET_CREAM.at(0.45))

    # Rounded Upright Civet Ears (2x2x1): dark velvet back with warm peach-cream inner ear hollow
    for ei in (2, 3):
        be = atlas.box(groups[1]['cubes'][ei])
        painter_fur(be, J_CIVET_DARK, 1105 + ei, top_lv=0.15, side_top=0.10, side_bot=-0.50)
        ix = 0 if ei == 2 else 1
        be.front(ix, 1, J_CIVET_CREAM.at(0.65))
        be.front(ix, 0, J_CIVET_DARK.at(0.35))
        be.front(1 - ix, 1, J_CIVET_DARK.at(-0.15))
        be.back(0, 0, J_CIVET_DARK.at(-0.45)); be.back(1, 0, J_CIVET_DARK.at(-0.45))

    # Lush Ringed Tail (2x2x6 × 2): warm-highlighted sunlit top rings, soft mid-tone ring transitions, cool shaded underside
    for ti, cube in enumerate((groups[2]['cubes'][0], groups[2]['children'][0]['cubes'][0])):
        bt = atlas.box(cube)
        for z in range(6):
            gz = z + ti * 6
            # Rich ring rhythm: 2px dark charcoal-plum ring, 1px warm cream ring; lush dark tail tip (last 2px)
            is_dark = (gz % 3 != 1) or (ti == 1 and z >= 4)
            rmp = J_CIVET_DARK if is_dark else J_CIVET_CREAM
            # Subtle warm highlight along top spine + soft fur variation
            top_v = 0.55 if (gz % 2 == 0) else 0.30
            for x in range(2):
                bt.top(x, z, rmp.at(top_v + (0.15 if x == 0 else -0.10)))
                bt.bottom(x, z, rmp.at(-0.85))
            bt.both_sides(z, 0, rmp.at(0.20))
            bt.both_sides(z, 1, rmp.at(-0.55))
        for x in range(2):
            for y in range(2):
                bt.front(x, y, J_CIVET_DARK.at(-0.25)); bt.back(x, y, J_CIVET_DARK.at(-1.0))

    # Slender Legs (2x5x2): organic tufted sock transition (NOT a flat straight line!) + subtle toe shading
    for li, grp in enumerate(groups[3:]):
        bl = atlas.box(grp['cubes'][0])
        painter_fur(bl, J_CIVET_FUR, 1110 + li, top_lv=0.25, side_top=0.35, side_bot=-0.35, ao_top=True)
        # Tufted dark-sock height varies organically per column (y=2 or y=3)
        for col in range(2):
            y_sock = 2 if (col + li) % 2 == 0 else 3
            for y in range(y_sock, 5):
                lv = 0.35 if y == y_sock else (-0.25 if y == 3 else -0.80)
                bl.front(col, y, J_CIVET_DARK.at(lv + (0.20 if y == 4 and col == 0 else 0.0)))
                bl.back(col, y, J_CIVET_DARK.at(lv - 0.30))
                bl.left(col, y, J_CIVET_DARK.at(lv - 0.10))
                bl.right(col, y, J_CIVET_DARK.at(lv - 0.10))
        for x in range(2):
            for z in range(2):
                bl.bottom(x, z, J_CIVET_DARK.at(-1.35))

    return spec, atlas


# ====================================================================================================================
# 2. BABY CIVET (幼体小灵猫) — High-Version 26.1 Jappa Cub
# ====================================================================================================================
def paint_civet_baby_jappa():
    spec = copy.deepcopy(SPECS['civet_baby'])
    atlas = Atlas(spec['tex_w'], spec['tex_h'])
    groups = spec['groups']

    b = atlas.box(groups[0]['cubes'][0])
    painter_fur(b, J_CIVET_FUR, 1121, top_lv=0.80, side_top=0.55, side_bot=-0.20,
                belly_ramp=J_CIVET_CREAM, tufted_belly=True)
    for z in range(6):
        b.top(1, z, J_CIVET_DARK.at(0.35) if z % 2 == 0 else J_CIVET_FUR.at(0.55))
        b.top(2, z, J_CIVET_DARK.at(0.35) if z % 2 == 0 else J_CIVET_FUR.at(0.55))
    for z, y in ((1, 0), (3, 1), (4, 0)):
        b.both_sides(z, y, J_CIVET_DARK.at(0.35))
        if z + 1 < 6:
            b.both_sides(z + 1, y, J_CIVET_FUR.at(-0.85))

    bh = atlas.box(groups[1]['cubes'][0])
    painter_fur(bh, J_CIVET_FUR, 1122, top_lv=0.85, side_top=0.55, side_bot=-0.10, belly_ramp=J_CIVET_CREAM)
    for z in range(4):
        bh.top(2, z, J_CIVET_DARK.at(0.05))
    bh.top(1, 0, J_CIVET_CREAM.at(0.90)); bh.top(3, 0, J_CIVET_CREAM.at(0.90))
    # Clean adorable 26.1 cub face: warm cream brows, amber-accented glossy baby eyes, bright fluffy cheeks
    bh.front(0, 0, J_CIVET_FUR.at(0.55)); bh.front(1, 0, J_CIVET_CREAM.at(0.80)); bh.front(2, 0, J_CIVET_DARK.at(0.05))
    bh.front(3, 0, J_CIVET_CREAM.at(0.80)); bh.front(4, 0, J_CIVET_FUR.at(0.55))
    bh.front(0, 1, J_CIVET_EYE.at(1.05)); bh.front(1, 1, EYE_DEEP); bh.front(2, 1, J_CIVET_DARK.at(-0.35))
    bh.front(3, 1, EYE_DEEP); bh.front(4, 1, J_CIVET_EYE.at(1.05))
    bh.front(0, 2, J_CIVET_CREAM.at(0.95)); bh.front(1, 2, J_CIVET_CREAM.at(0.55)); bh.front(2, 2, J_CIVET_DARK.at(-0.05))
    bh.front(3, 2, J_CIVET_CREAM.at(0.55)); bh.front(4, 2, J_CIVET_CREAM.at(0.95))
    for x in range(5):
        bh.front(x, 3, J_CIVET_CREAM.at(0.50))
    for z in range(4):
        bh.both_sides(z, 1, J_CIVET_DARK.at(-0.10 + z * 0.25) if z < 2 else J_CIVET_FUR.at(0.25))
        bh.both_sides(z, 2, J_CIVET_CREAM.at(0.85 - z * 0.15))

    bs = atlas.box(groups[1]['cubes'][1])
    painter_fur(bs, J_CIVET_CREAM, 1123, top_lv=0.75, side_top=0.65, side_bot=0.05)
    bs.top(1, 0, J_CIVET_DARK.at(0.05)); bs.top(1, 1, J_CIVET_DARK.at(0.25))
    bs.front(1, 0, J_CIVET_NOSE.at(-0.70)); bs.front(1, 1, J_CIVET_DARK.at(0.30))

    for ei in (2, 3):
        be = atlas.box(groups[1]['cubes'][ei])
        painter_fur(be, J_CIVET_DARK, 1124 + ei, top_lv=0.20, side_top=0.15, side_bot=-0.40)
        be.front(0 if ei == 2 else 1, 1, J_CIVET_CREAM.at(0.75))

    bt = atlas.box(groups[2]['cubes'][0])
    for z in range(5):
        rmp = J_CIVET_DARK if (z % 2 == 0 or z == 4) else J_CIVET_CREAM
        for x in range(2):
            bt.top(x, z, rmp.at(0.60)); bt.bottom(x, z, rmp.at(-0.65))
        bt.both_sides(z, 0, rmp.at(0.30)); bt.both_sides(z, 1, rmp.at(-0.40))
    for x in range(2):
        for y in range(2):
            bt.front(x, y, J_CIVET_DARK.at(0.0)); bt.back(x, y, J_CIVET_DARK.at(-0.90))

    for li, grp in enumerate(groups[3:]):
        bl = atlas.box(grp['cubes'][0])
        painter_fur(bl, J_CIVET_FUR, 1128 + li, top_lv=0.40, side_top=0.40, side_bot=-0.20, ao_top=True)
        for col in range(2):
            for y in (1, 2):
                lv = 0.0 if (y == 1 and col == 0) else (-0.30 if y == 1 else -0.80)
                bl.front(col, y, J_CIVET_DARK.at(lv)); bl.back(col, y, J_CIVET_DARK.at(lv - 0.25))
                bl.both_sides(col, y, J_CIVET_DARK.at(lv - 0.10))

    return spec, atlas


# ====================================================================================================================
# 3. ADULT BEAVER (河狸) — High-Version Jappa Overhaul
# Plush warm-chestnut draped coat with golden guard-hair clusters, soft peach-tan belly & chubby cheeks,
# sculpted dark-plum AO, glossy nose highlight, and supple beveled charcoal-leather paddle tail (Armadillo-style)!
# ====================================================================================================================
def paint_beaver_jappa():
    spec = copy.deepcopy(SPECS['beaver'])
    atlas = Atlas(spec['tex_w'], spec['tex_h'])
    groups = spec['groups']

    # Torso (8x6x11): plush layered chestnut coat with sunlit amber back crown, draped flank tufts, silky tan belly
    bt = atlas.box(groups[0]['cubes'][0])
    painter_fur(bt, J_BEAVER_FUR, 1201, top_lv=0.65, side_top=0.45, side_bot=-0.50,
                belly_ramp=J_BEAVER_BELLY, tufted_belly=True, belly_tuft_lv=-0.40)
    # Lush draped chestnut dorsal coat: warm golden-amber sunlit shoulder/back highlights + deep cool-umber flanks
    for z in range(11):
        # Soft sunlit back-ridge fur clusters (2-3px painterly strokes)
        for x in (2, 3, 4, 5):
            wave = 0.45 if ((z + x) % 4 in (0, 1)) else -0.15
            center_dark = -0.35 if x in (3, 4) and z in (2, 3, 6, 7, 9) else 0.0
            bt.top(x, z, J_BEAVER_FUR.at(0.55 + wave + center_dark))
        # Soft side flank fur layering (draped guard-hair tufts at y=1..2)
        if z % 3 == 1:
            bt.both_sides(z, 0, J_BEAVER_FUR.at(0.75))
            bt.both_sides(z, 1, J_BEAVER_FUR.at(0.55))
        elif z % 3 == 2:
            bt.both_sides(z, 2, J_BEAVER_FUR.at(-0.55))
    # Baked joint AO around front & hind hip sockets
    for z in (1, 2, 8, 9, 10):
        bt.both_sides(z, 5, J_BEAVER_BELLY.at(-0.75))
    # Soft warm peach-tan chest bib on front lower half
    for y in range(6):
        for x in range(8):
            if y >= 2 and 1 <= x <= 6:
                bt.front(x, y, J_BEAVER_BELLY.at(0.55 - (y - 2) * 0.25 + (0.2 if x in (3, 4) else -0.1)))
            elif y < 2:
                bt.front(x, y, J_BEAVER_FUR.at(-0.25))  # soft neck AO shadow under head!

    # Rounded Rump (6x5x2): plush shading tapering warmly into tail root
    br = atlas.box(groups[0]['cubes'][1])
    painter_fur(br, J_BEAVER_FUR, 1202, top_lv=0.40, side_top=0.25, side_bot=-0.65,
                belly_ramp=J_BEAVER_BELLY, tufted_belly=True, belly_tuft_lv=-0.45, ao_back=True)

    # Head Skull (6x5x5): warm chestnut crown, lush pale-tan cheeks, soft brow, glossy wide-set dark eyes!
    bh = atlas.box(groups[1]['cubes'][0])
    painter_fur(bh, J_BEAVER_FUR, 1203, top_lv=0.70, side_top=0.50, side_bot=-0.30,
                belly_ramp=J_BEAVER_BELLY, tufted_belly=True)
    # Sunlit chestnut forehead tuft
    for x in (2, 3):
        bh.top(x, 0, J_BEAVER_FUR.at(0.95)); bh.top(x, 1, J_BEAVER_FUR.at(0.75))
        bh.front(x, 0, J_BEAVER_FUR.at(0.75))
    # Soft pale tan chubby cheeks sweeping smoothly up to under-eyes
    for x in (0, 1, 4, 5):
        bh.front(x, 2, J_BEAVER_BELLY.at(0.65 if x in (0, 5) else 0.35))
        bh.front(x, 3, J_BEAVER_BELLY.at(0.75 if x in (0, 5) else 0.45))
        bh.front(x, 4, J_BEAVER_BELLY.at(0.15))
    for z in (0, 1, 2, 3):
        bh.both_sides(z, 2, J_BEAVER_BELLY.at(0.65 - z * 0.18))
        bh.both_sides(z, 3, J_BEAVER_BELLY.at(0.55 - z * 0.15))
        bh.both_sides(z, 4, J_BEAVER_BELLY.at(0.05 - z * 0.15))
    # Friendly glossy Jappa dark eyes with subtle warm golden-tan brow highlight!
    bh.front(0, 0, J_BEAVER_FUR.at(0.30)); bh.front(5, 0, J_BEAVER_FUR.at(0.30))
    bh.front(0, 1, EYE_DEEP); bh.front(5, 1, EYE_DEEP)
    bh.both_sides(0, 1, EYE_DEEP)
    bh.both_sides(1, 1, J_BEAVER_BELLY.at(0.45))  # soft pale eye-corner catchlight (classic Jappa!)
    bh.both_sides(0, 0, J_BEAVER_FUR.at(0.85))

    # Chubby Muzzle (4x3x2): soft warm peach-tan whisker cheeks, glossy dark-plum nose with subtle shine, mouth crease
    bs = atlas.box(groups[1]['cubes'][1])
    painter_fur(bs, J_BEAVER_BELLY, 1204, top_lv=0.55, side_top=0.65, side_bot=-0.15)
    # Glossy dark nose pad (top-center) with a tiny lighter nostril/bridge gleam
    bs.front(1, 0, J_BEAVER_DARK.at(-1.25)); bs.front(2, 0, J_BEAVER_DARK.at(-1.60))
    bs.top(1, 0, J_BEAVER_DARK.at(-0.55)); bs.top(2, 0, J_BEAVER_DARK.at(-0.90))
    bs.top(1, 1, J_BEAVER_FUR.at(0.25)); bs.top(2, 1, J_BEAVER_FUR.at(0.25))
    # Plump sunlit whisker pads + subtle shaded mouth line right above buck teeth
    bs.front(0, 0, J_BEAVER_BELLY.at(0.85)); bs.front(3, 0, J_BEAVER_BELLY.at(0.85))
    bs.front(0, 1, J_BEAVER_BELLY.at(1.05)); bs.front(3, 1, J_BEAVER_BELLY.at(1.05))
    bs.front(1, 1, J_BEAVER_BELLY.at(0.75)); bs.front(2, 1, J_BEAVER_BELLY.at(0.75))
    bs.front(0, 2, J_BEAVER_BELLY.at(0.35)); bs.front(3, 2, J_BEAVER_BELLY.at(0.35))
    bs.front(1, 2, J_BEAVER_DARK.at(-0.20)); bs.front(2, 2, J_BEAVER_DARK.at(-0.20))

    # Iconic Ivory Buck Teeth (2x1x1): warm sunlit ivory-cream with gentle tooth split
    bte = atlas.box(groups[1]['cubes'][2])
    bte.front(0, 0, J_BEAVER_TOOTH.at(1.35)); bte.front(1, 0, J_BEAVER_TOOTH.at(0.75))
    bte.back(0, 0, J_BEAVER_TOOTH.at(-0.6)); bte.back(1, 0, J_BEAVER_TOOTH.at(-0.8))
    bte.top(0, 0, J_BEAVER_TOOTH.at(0.4)); bte.top(1, 0, J_BEAVER_TOOTH.at(0.2))
    bte.bottom(0, 0, J_BEAVER_TOOTH.at(-0.7)); bte.bottom(1, 0, J_BEAVER_TOOTH.at(-0.9))
    bte.both_sides(0, 0, J_BEAVER_TOOTH.at(-0.1))

    # Cute Round Beaver Ears (2x2x1): velvety cocoa back, warm rosy-tan inner ear hollow
    for ei in (3, 4):
        be = atlas.box(groups[1]['cubes'][ei])
        painter_fur(be, J_BEAVER_DARK, 1205 + ei, top_lv=0.10, side_top=0.05, side_bot=-0.50)
        ix = 0 if ei == 3 else 1
        be.front(ix, 1, J_BEAVER_BELLY.at(0.35))
        be.front(ix, 0, J_BEAVER_FUR.at(-0.20))

    # Tail Root (3x2x2): tufted fur-to-scale leather transition
    btr = atlas.box(groups[2]['cubes'][0])
    painter_fur(btr, J_BEAVER_FUR, 1208, top_lv=0.25, side_top=0.15, side_bot=-0.60, ao_front=True)
    for x in range(3):
        btr.top(x, 1, J_BEAVER_TAIL.at(0.35 if x == 1 else -0.15))
        btr.bottom(x, 1, J_BEAVER_TAIL.at(-0.85))
    btr.both_sides(1, 0, J_BEAVER_TAIL.at(-0.25)); btr.both_sides(1, 1, J_BEAVER_TAIL.at(-0.75))

    # Supple High-Version Jappa Beaver Paddle Tail (5x1x7 + 3x1x1 tip)!
    # Soft beveled ridge down the spine + gentle overlapping chevron leather bands (NO harsh 1px chessboard!)
    bp = atlas.box(groups[2]['cubes'][1])
    for z in range(7):
        for x in range(5):
            # Rounded cross-section: sunlit center spine (x=2), mid-slope (x=1,3), beveled dark leather rim (x=0,4)
            cx = abs(x - 2)
            ridge = 0.70 - cx * 0.45
            # Soft chevron leather scale creases (gentle ±0.30, NOT ±1.0 checkerboard!)
            chevron = -0.35 if ((z + (cx % 2)) % 2 == 1 and cx < 2) else 0.20
            # Slight distal taper darkening toward tip
            taper = -0.05 * z
            lv = ridge + chevron + taper
            bp.top(x, z, J_BEAVER_TAIL.at(lv))
            bp.bottom(x, z, J_BEAVER_TAIL.at(lv - 0.80))
        bp.both_sides(z, 0, J_BEAVER_TAIL.at(-0.65 if z % 2 else -0.35))
    for x in range(5):
        bp.front(x, 0, J_BEAVER_TAIL.at(-0.6)); bp.back(x, 0, J_BEAVER_TAIL.at(-0.95))

    btip = atlas.box(groups[2]['cubes'][2])
    for x in range(3):
        lv = 0.20 if x == 1 else -0.45
        btip.top(x, 0, J_BEAVER_TAIL.at(lv)); btip.bottom(x, 0, J_BEAVER_TAIL.at(lv - 0.85))
        btip.front(x, 0, J_BEAVER_TAIL.at(-0.6)); btip.back(x, 0, J_BEAVER_TAIL.at(-1.1))
    btip.both_sides(0, 0, J_BEAVER_TAIL.at(-0.85))

    # 4 Sturdy Dark Paws / Webbed Feet with subtle warm ankle tuft & soft toe highlight
    for li, grp in enumerate(groups[3:]):
        bl = atlas.box(grp['cubes'][0])
        painter_fur(bl, J_BEAVER_DARK, 1210 + li, top_lv=0.15, side_top=0.10, side_bot=-0.75, ao_top=True)
        # Warm chestnut fur fringe right at top of paw
        for k in range(bl.w):
            bl.front(k, 0, J_BEAVER_FUR.at(-0.45))
        for k in range(bl.d):
            bl.both_sides(k, 0, J_BEAVER_FUR.at(-0.60))
        # Subtle webbed-toe glint at front bottom
        bl.front(0, 2, J_BEAVER_TAIL.at(0.45)); bl.front(1, 2, J_BEAVER_TAIL.at(0.15))

    return spec, atlas


# ====================================================================================================================
# 4. BABY BEAVER (幼体小河狸) — High-Version 26.1 Jappa Kit
# ====================================================================================================================
def paint_beaver_baby_jappa():
    spec = copy.deepcopy(SPECS['beaver_baby'])
    atlas = Atlas(spec['tex_w'], spec['tex_h'])
    groups = spec['groups']

    bt = atlas.box(groups[0]['cubes'][0])
    painter_fur(bt, J_BEAVER_FUR, 1221, top_lv=0.75, side_top=0.55, side_bot=-0.35,
                belly_ramp=J_BEAVER_BELLY, tufted_belly=True, belly_tuft_lv=-0.35)

    bh = atlas.box(groups[1]['cubes'][0])
    painter_fur(bh, J_BEAVER_FUR, 1222, top_lv=0.80, side_top=0.60, side_bot=-0.20,
                belly_ramp=J_BEAVER_BELLY, tufted_belly=True)
    bh.top(2, 0, J_BEAVER_FUR.at(1.05)); bh.front(2, 0, J_BEAVER_FUR.at(0.85))
    for x in (0, 4):
        bh.front(x, 2, J_BEAVER_BELLY.at(0.80)); bh.front(x, 3, J_BEAVER_BELLY.at(0.35))
    bh.front(0, 1, EYE_DEEP); bh.front(4, 1, EYE_DEEP)
    bh.both_sides(0, 1, EYE_DEEP)
    bh.both_sides(1, 1, J_BEAVER_BELLY.at(0.55))
    bh.both_sides(0, 2, J_BEAVER_BELLY.at(0.75)); bh.both_sides(1, 2, J_BEAVER_BELLY.at(0.45))

    bs = atlas.box(groups[1]['cubes'][1])
    painter_fur(bs, J_BEAVER_BELLY, 1223, top_lv=0.65, side_top=0.70, side_bot=-0.05)
    bs.front(1, 0, J_BEAVER_DARK.at(-1.25)); bs.front(1, 1, J_BEAVER_DARK.at(-0.20))
    bs.front(0, 0, J_BEAVER_BELLY.at(0.95)); bs.front(2, 0, J_BEAVER_BELLY.at(0.95))

    bte = atlas.box(groups[1]['cubes'][2])
    bte.front(0, 0, J_BEAVER_TOOTH.at(1.35)); bte.front(1, 0, J_BEAVER_TOOTH.at(0.75))
    bte.back(0, 0, J_BEAVER_TOOTH.at(-0.5)); bte.back(1, 0, J_BEAVER_TOOTH.at(-0.7))
    bte.top(0, 0, J_BEAVER_TOOTH.at(0.5)); bte.top(1, 0, J_BEAVER_TOOTH.at(0.3))
    bte.bottom(0, 0, J_BEAVER_TOOTH.at(-0.7)); bte.bottom(1, 0, J_BEAVER_TOOTH.at(-0.9))
    bte.both_sides(0, 0, J_BEAVER_TOOTH.at(0.0))

    for ei in (3, 4):
        be = atlas.box(groups[1]['cubes'][ei])
        painter_fur(be, J_BEAVER_DARK, 1224 + ei, top_lv=0.10, side_top=0.10, side_bot=-0.40)

    # Supple mini paddle tail (sculpted beveled spine + staggered leather-chevron scale creases matching adult beaver!)
    bp = atlas.box(groups[2]['cubes'][0])
    for z in range(5):
        for x in range(3):
            is_center = (x == 1)
            ridge = 0.70 if is_center else -0.15
            chevron = -0.45 if ((z + (0 if is_center else 1)) % 2 == 1) else 0.25
            taper = -0.06 * z
            lv = ridge + chevron + taper
            bp.top(x, z, J_BEAVER_TAIL.at(lv))
            bp.bottom(x, z, J_BEAVER_TAIL.at(lv - 0.80))
        bp.both_sides(z, 0, J_BEAVER_TAIL.at(-0.75 if z % 2 else -0.35))
    for x in range(3):
        bp.front(x, 0, J_BEAVER_TAIL.at(-0.55)); bp.back(x, 0, J_BEAVER_TAIL.at(-1.0))

    for li, grp in enumerate(groups[3:]):
        bl = atlas.box(grp['cubes'][0])
        painter_fur(bl, J_BEAVER_DARK, 1228 + li, top_lv=0.20, side_top=0.15, side_bot=-0.65, ao_top=True)

    return spec, atlas


# ====================================================================================================================
# 5. ADULT DUCK (褐色麻鸭) — High-Version Jappa Waterfowl Masterpiece
# Scalloped warm-to-cool layered hemp-duck plumage (inspired by 26.1 warm/cold chicken feather flow!),
# sculpted creamy-apricot breast, luminous emerald-teal speculum bar with crisp white & dark trim,
# warm golden-orange flat duck bill with sunlit ridge & nostrils, and webbed orange feet!
# ====================================================================================================================
def paint_duck_jappa():
    spec = copy.deepcopy(SPECS['duck'])
    atlas = Atlas(spec['tex_w'], spec['tex_h'])
    groups = spec['groups']

    # Torso (6x5x9): layered scalloped feather cape on back, soft wing-shadow AO on flanks, creamy dappled breast!
    bt = atlas.box(groups[0]['cubes'][0])
    painter_fur(bt, J_DUCK_FUR, 1301, top_lv=0.55, side_top=0.35, side_bot=-0.45,
                belly_ramp=J_DUCK_BREAST, tufted_belly=True)
    # Layered U-shaped scalloped hemp-duck back plumage (rich dark feather centers + warm honey-buff tips!)
    for z in range(9):
        row_phase = (z % 3)
        for x in range(6):
            # Overlapping staggered feather arches every 3 pixels along back
            arch_x = (x + (z // 3) % 2) % 2
            if row_phase == 0:
                bt.top(x, z, J_DUCK_DARK.at(0.35 if arch_x == 0 else 0.75))
            elif row_phase == 1:
                bt.top(x, z, J_DUCK_FUR.at(0.55 if arch_x == 0 else 0.10))
            else:
                bt.top(x, z, J_DUCK_FUR.at(1.05 if arch_x == 0 else 0.65))  # sunlit warm feather tip edge!
    # Subtle baked AO under the folded wings along torso flanks (z=1..7, y=1..3)
    for z in range(1, 8):
        for y in (1, 2, 3):
            bt.both_sides(z, y, J_DUCK_FUR.at(-0.75 - y * 0.15))
    # Lush dappled creamy-apricot breast on front (6x5) with soft vertical V-feather strokes
    for y in range(5):
        for x in range(6):
            cx = abs(x - 2.5)
            glow = (2.5 - cx) * 0.25 - y * 0.20
            dapple = -0.35 if ((x + y) % 3 == 0 and y in (1, 2)) else 0.15
            bt.front(x, y, J_DUCK_BREAST.at(0.55 + glow + dapple))

    # Upturned Duck Tail (4x2x3): layered dark espresso covert feathers tipped with luminous warm cream!
    bta = atlas.box(groups[0]['cubes'][1])
    painter_fur(bta, J_DUCK_DARK, 1302, top_lv=0.45, side_top=0.30, side_bot=-0.50, ao_front=True)
    for x in range(4):
        bta.top(x, 0, J_DUCK_FUR.at(0.25))
        bta.top(x, 1, J_DUCK_DARK.at(0.35 if x in (1, 2) else -0.10))
        bta.top(x, 2, J_DUCK_BREAST.at(0.85 if x in (1, 2) else 0.45))
        bta.back(x, 0, J_DUCK_BREAST.at(0.65 if x in (1, 2) else 0.25))
        bta.back(x, 1, J_DUCK_DARK.at(-0.65))

    # Graceful Neck (3x3x3): warm dappled brown back + soft pale cream throat & delicate collar tuft!
    bn = atlas.box(groups[1]['cubes'][0])
    painter_fur(bn, J_DUCK_FUR, 1303, top_lv=0.35, side_top=0.40, side_bot=-0.20, ao_top=True)
    for x in range(3):
        bn.front(x, 0, J_DUCK_BREAST.at(0.35))  # soft chin shadow
        bn.front(x, 1, J_DUCK_BREAST.at(0.85 if x == 1 else 0.60))
        bn.front(x, 2, J_DUCK_BREAST.at(0.65 if x == 1 else 0.40))
    for z in range(3):
        bn.both_sides(z, 2, J_DUCK_BREAST.at(0.60 if z < 2 else 0.20))

    # Head Skull (4x4x4): rich chestnut-espresso cap, warm sunlit eyebrow arch, dark eye-line, glossy cohesive eyes!
    bh = atlas.box(groups[1]['cubes'][1])
    painter_fur(bh, J_DUCK_FUR, 1304, top_lv=0.25, side_top=0.50, side_bot=-0.15, belly_ramp=J_DUCK_BREAST)
    # Sculpted dark chestnut crown with soft sunlit center highlight
    for z in range(4):
        for x in range(4):
            crown_lv = 0.50 if (x in (1, 2) and z in (1, 2)) else 0.05
            bh.top(x, z, J_DUCK_DARK.at(crown_lv))
    for x in range(4):
        bh.front(x, 0, J_DUCK_DARK.at(0.35 if x in (1, 2) else 0.0))
        bh.front(x, 2, J_DUCK_BREAST.at(0.75 if x in (0, 3) else 0.45))
        bh.front(x, 3, J_DUCK_BREAST.at(0.45))
    # Side head plumage: crisp dark cap (y=0), warm sunlit brow & eye-line (y=1), pale creamy cheek (y=2..3)
    for z in range(4):
        bh.both_sides(z, 0, J_DUCK_DARK.at(0.35 if z in (1, 2) else 0.0))
        bh.both_sides(z, 1, J_DUCK_BREAST.at(0.75) if z == 2 else J_DUCK_FUR.at(0.60))
        bh.both_sides(z, 2, J_DUCK_BREAST.at(0.75 - z * 0.12))
        bh.both_sides(z, 3, J_DUCK_BREAST.at(0.45 - z * 0.12))
    # Unified glossy waterfowl eye at row y=1 + trailing dark eye-stripe
    bh.front(0, 1, EYE_DEEP); bh.front(3, 1, EYE_DEEP)
    bh.front(1, 1, J_DUCK_FUR.at(0.65)); bh.front(2, 1, J_DUCK_FUR.at(0.65))
    bh.both_sides(0, 1, EYE_DEEP)
    bh.both_sides(1, 1, J_DUCK_DARK.at(0.10))
    bh.both_sides(0, 2, J_DUCK_BREAST.at(0.90))  # bright warm cheek highlight directly under eye!

    # Broad Flat Honey-Orange Duck Bill (3x2x3): luminous sunlit upper ridge, crisp nostrils, dark bill nail, shaded lower lip
    bb = atlas.box(groups[1]['cubes'][2])
    for z in range(3):
        for x in range(3):
            # Sunlit center ridge along top of bill
            lv = (0.95 if x == 1 else 0.55) - z * 0.12
            bb.top(x, z, J_DUCK_BILL.at(lv))
            bb.bottom(x, z, J_DUCK_BILL.at(-0.85))
        bb.both_sides(z, 0, J_DUCK_BILL.at(0.55 - z * 0.10))
        bb.both_sides(z, 1, J_DUCK_BILL.at(-0.45 - z * 0.08))
    # Crisp dark nostrils + subtle darker bill nail at very front center
    bb.top(0, 1, J_DUCK_BILL.at(-1.15)); bb.top(2, 1, J_DUCK_BILL.at(-1.15))
    bb.front(0, 0, J_DUCK_BILL.at(0.75)); bb.front(1, 0, J_DUCK_BILL.at(-0.55)); bb.front(2, 0, J_DUCK_BILL.at(0.75))
    bb.front(0, 1, J_DUCK_BILL.at(-0.45)); bb.front(1, 1, J_DUCK_BILL.at(-0.75)); bb.front(2, 1, J_DUCK_BILL.at(-0.45))
    for x in range(3):
        bb.back(x, 0, J_DUCK_BILL.at(0.0)); bb.back(x, 1, J_DUCK_BILL.at(-0.65))

    # Folded Plump Wings (1x4x7): TRUE layered Jappa waterfowl wing!
    # Row y=0: sunlit warm buff shoulder coverts
    # Row y=1: scalloped cinnamon median coverts
    # Row y=2: crisp white speculum border + JEWEL iridescent emerald-teal speculum + dark tip
    # Row y=3: shaded layered primary flight feathers
    for wi in (2, 3):
        bw = atlas.box(groups[wi]['cubes'][0])
        painter_fur(bw, J_DUCK_FUR, 1306 + wi, top_lv=0.65, side_top=0.45, side_bot=-0.55)
        for z in range(7):
            # Shoulder covert scallops along upper ridge
            bw.both_sides(z, 0, J_DUCK_FUR.at(0.95 if z % 2 == 0 else 0.45))
            bw.both_sides(z, 1, J_DUCK_DARK.at(0.55) if z % 2 == 1 else J_DUCK_FUR.at(0.65))
            bw.both_sides(z, 3, J_DUCK_DARK.at(-0.15 if z < 5 else -0.80))
        # Subtle warm cream front covert highlight + jewel iridescent teal speculum bar!
        bw.both_sides(0, 2, J_DUCK_FUR.at(0.25))
        bw.both_sides(1, 2, J_DUCK_FUR.at(0.55))
        bw.both_sides(2, 2, J_DUCK_BREAST.at(1.15))  # crisp sunlit white-cream speculum bar!
        bw.both_sides(3, 2, J_DUCK_TEAL.at(0.35))
        bw.both_sides(4, 2, J_DUCK_TEAL.at(0.95))    # glowing iridescent turquoise highlight!
        bw.both_sides(5, 2, J_DUCK_TEAL.at(0.20))
        bw.both_sides(6, 2, J_DUCK_DARK.at(-0.85))   # dark primary feather tip

    # Warm Shaded Orange Shanks & Webbed Duck Feet
    for li in (4, 5):
        painter_fur(atlas.box(groups[li]['cubes'][0]), J_DUCK_BILL, 1310 + li, top_lv=0.0, side_top=0.15, side_bot=-0.45, ao_top=True)
        bf = atlas.box(groups[li]['cubes'][1])
        painter_fur(bf, J_DUCK_BILL, 1314 + li, top_lv=0.65, side_top=0.35, side_bot=-0.55)
        # Sculpted 3-toe webbing relief on top of foot!
        for z in (0, 1):
            bf.top(0, z, J_DUCK_BILL.at(0.95 if z == 0 else 0.70))
            bf.top(1, z, J_DUCK_BILL.at(-0.35))
            bf.top(2, z, J_DUCK_BILL.at(0.95 if z == 0 else 0.70))
        bf.top(1, 2, J_DUCK_BILL.at(0.55))

    return spec, atlas


# ====================================================================================================================
# 6. BABY DUCK (幼体雏鸭) — High-Version 26.1 Jappa Fluffy Duckling
# Luminous golden-butter down with warm honey-amber under-shading (26.1 chicken_warm_baby aesthetic!),
# soft blended cocoa-fawn crown & saddle tufts, shiny button eyes, and rosy-orange baby bill & feet!
# ====================================================================================================================
def paint_duck_baby_jappa():
    spec = copy.deepcopy(SPECS['duck_baby'])
    atlas = Atlas(spec['tex_w'], spec['tex_h'])
    groups = spec['groups']

    # Plump Duckling Torso (4x3x5): luminous golden down + soft blended warm-brown saddle patch
    bt = atlas.box(groups[0]['cubes'][0])
    painter_fur(bt, J_DUCK_DOWN, 1321, top_lv=0.80, side_top=0.70, side_bot=-0.25)
    # Soft organic duckling back saddle (blended warm-brown center + honey-fawn rim)
    for z in (1, 2, 3):
        bt.top(1, z, J_DUCK_CAP.at(0.50 if z == 2 else 0.85))
        bt.top(2, z, J_DUCK_CAP.at(0.50 if z == 2 else 0.85))
    bt.top(0, 2, J_DUCK_CAP.at(1.10)); bt.top(3, 2, J_DUCK_CAP.at(1.10))
    # Fluffy bright cream-yellow chest glow on front!
    for x in (1, 2):
        bt.front(x, 0, J_DUCK_DOWN.at(1.25)); bt.front(x, 1, J_DUCK_DOWN.at(0.95))

    # Cute Perky Tail Puff (2x1x2)
    bta = atlas.box(groups[0]['cubes'][1])
    painter_fur(bta, J_DUCK_CAP, 1322, top_lv=0.65, side_top=0.50, side_bot=-0.20)
    bta.top(0, 1, J_DUCK_DOWN.at(0.85)); bta.top(1, 1, J_DUCK_DOWN.at(0.85))

    # Big Adorable Duckling Head (4x4x4): luminous golden cheeks, soft fawn cap, clean shiny 26.1 button eyes!
    bh = atlas.box(groups[1]['cubes'][0])
    painter_fur(bh, J_DUCK_DOWN, 1323, top_lv=0.85, side_top=0.80, side_bot=-0.10)
    for z in range(4):
        for x in (1, 2):
            bh.top(x, z, J_DUCK_CAP.at(0.65 if z in (1, 2) else 0.95))
    bh.front(1, 0, J_DUCK_CAP.at(0.80)); bh.front(2, 0, J_DUCK_CAP.at(0.80))
    bh.front(0, 0, J_DUCK_DOWN.at(1.05)); bh.front(3, 0, J_DUCK_DOWN.at(1.05))
    bh.front(1, 1, J_DUCK_DOWN.at(1.25)); bh.front(2, 1, J_DUCK_DOWN.at(1.25))
    # Clean adorable 26.1 button eyes wrapping front/side + soft peachy-gold cheek glow below!
    bh.front(0, 2, EYE_DEEP); bh.front(3, 2, EYE_DEEP)
    bh.front(0, 3, J_DUCK_DOWN.at(0.75)); bh.front(3, 3, J_DUCK_DOWN.at(0.75))
    bh.both_sides(0, 2, EYE_DEEP)
    bh.both_sides(1, 2, J_DUCK_CAP.at(1.05))   # super delicate warm eye-tuft
    bh.both_sides(0, 1, J_DUCK_DOWN.at(1.15)) # luminous golden brow highlight!
    bh.both_sides(0, 3, J_DUCK_DOWN.at(0.55))

    # Cute Rosy-Orange Duckling Bill (2x1x2)
    bb = atlas.box(groups[1]['cubes'][1])
    painter_fur(bb, J_DUCK_BILL, 1324, top_lv=0.95, side_top=0.65, side_bot=-0.25)
    bb.front(0, 0, J_DUCK_BILL.at(0.95)); bb.front(1, 0, J_DUCK_BILL.at(0.85))

    # Tiny Fluffy Wing Buds (1x2x3)
    for wi in (2, 3):
        bw = atlas.box(groups[wi]['cubes'][0])
        painter_fur(bw, J_DUCK_DOWN, 1325 + wi, top_lv=0.75, side_top=0.70, side_bot=-0.15)
        bw.both_sides(1, 0, J_DUCK_CAP.at(0.85)); bw.both_sides(2, 0, J_DUCK_CAP.at(0.65))
        bw.both_sides(2, 1, J_DUCK_DOWN.at(0.35))

    for li in (4, 5):
        painter_fur(atlas.box(groups[li]['cubes'][0]), J_DUCK_BILL, 1328 + li, top_lv=0.25, side_top=0.25, side_bot=-0.25, ao_top=True)
        painter_fur(atlas.box(groups[li]['cubes'][1]), J_DUCK_BILL, 1330 + li, top_lv=0.75, side_top=0.45, side_bot=-0.35)

    return spec, atlas


def _collect_cubes(groups):
    out = []
    for g in groups:
        for c in g.get('cubes', []):
            out.append((g['name'], c))
        out.extend(_collect_cubes(g.get('children', [])))
    return out


def verify_no_coplanar(spec):
    cubes = _collect_cubes(spec['groups'])
    for i in range(len(cubes)):
        g1, c1 = cubes[i]
        f1, t1 = c1['from'], c1['to']
        for j in range(i + 1, len(cubes)):
            g2, c2 = cubes[j]
            f2, t2 = c2['from'], c2['to']
            for ax in (0, 1, 2):
                o1, o2 = [a for a in (0, 1, 2) if a != ax]
                ov1 = min(t1[o1], t2[o1]) - max(f1[o1], f2[o1])
                ov2 = min(t1[o2], t2[o2]) - max(f1[o2], f2[o2])
                if ov1 > 1e-6 and ov2 > 1e-6:
                    if abs(f1[ax] - f2[ax]) < 1e-6 or abs(t1[ax] - t2[ax]) < 1e-6:
                        raise AssertionError(
                            f"{spec['id']}: coplanar same-facing overlap between {g1}/{c1['name']} and {g2}/{c2['name']}"
                        )


def main():
    TEX_OUT.mkdir(parents=True, exist_ok=True)
    SPEC_OUT.mkdir(parents=True, exist_ok=True)
    builders = [
        paint_civet_jappa, paint_civet_baby_jappa,
        paint_beaver_jappa, paint_beaver_baby_jappa,
        paint_duck_jappa, paint_duck_baby_jappa,
    ]
    for fn in builders:
        spec, atlas = fn()
        verify_no_coplanar(spec)
        mid = spec['id']
        tex_path = TEX_OUT / f'{mid}.png'
        spec_path = SPEC_OUT / f'{mid}.json'
        atlas.save(tex_path)
        spec['texture'] = tex_path.relative_to(ROOT).as_posix()
        spec_path.write_text(json.dumps(spec, indent=2) + '\n', encoding='utf-8')
        arr = atlas.img
        uniq = len(np.unique(arr[arr[..., 3] > 0][:, :3], axis=0))
        print(f"{mid:12s} | tex={spec['tex_w']}x{spec['tex_h']} | unique_colors={uniq:2d} | OK (0 UV/coplanar overlaps)")


if __name__ == '__main__':
    main()
