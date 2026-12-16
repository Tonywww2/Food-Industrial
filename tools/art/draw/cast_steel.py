"""Nine lighting levels shared by the cast-steel interface and machine artwork.

Pass these tuples to pixels.Ramp(*colours) for block faces and parts. The GUI
uses selected stops directly, without importing the machine drawing stack.
"""

CASING = (
    '#100f17', '#1b1b25', '#2e303b', '#353640', '#484850',
    '#56565f', '#64636c', '#8d8b91', '#b0aeb3',
)
INSTRUMENT = (
    '#3d241d', '#5b3423', '#783e28', '#ad6032', '#e69149',
    '#efa558', '#f3b765', '#ffdb84', '#fff1b6',
)
