"""Generates textures/gui/energizing_orb.png in the style of Powah's GUIs (original artwork, not copied)."""
from PIL import Image
import sys

OUT = sys.argv[1]
im = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
px = im.load()
BLACK, HL, BG, SH = (0, 0, 0, 255), (216, 216, 216, 255), (178, 178, 178, 255), (77, 77, 77, 255)
DARK = (50, 50, 50, 255)

def g(v): return (v, v, v, 255)

def rect(x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px[x, y] = c

def panel(x0, y0, x1, y1):
    rect(x0 + 1, y0 + 1, x1 - 1, y1 - 1, BG)
    for x in range(x0 + 2, x1 - 1):
        px[x, y0] = BLACK; px[x, y1] = BLACK
    for y in range(y0 + 2, y1 - 1):
        px[x0, y] = BLACK; px[x1, y] = BLACK
    px[x0 + 1, y0 + 1] = BLACK; px[x1 - 1, y1 - 1] = BLACK
    px[x1 - 1, y0 + 1] = BLACK; px[x0 + 1, y1 - 1] = BLACK
    for x in range(x0 + 2, x1 - 2):  # light top
        px[x, y0 + 1] = HL; px[x, y0 + 2] = HL
    for y in range(y0 + 2, y1 - 2):  # light left
        px[x0 + 1, y] = HL; px[x0 + 2, y] = HL
    for x in range(x0 + 2, x1 - 1):  # shadow bottom
        px[x, y1 - 1] = SH; px[x, y1 - 2] = SH
    for y in range(y0 + 2, y1 - 1):  # shadow right
        px[x1 - 1, y] = SH; px[x1 - 2, y] = SH
    px[x1 - 2, y0 + 1] = HL; px[x0 + 1, y1 - 2] = HL

def well(x0, y0, x1, y1, scan=False):
    """Inset well like Powah slots/gauges: dark top/left, light bottom/right."""
    for y in range(y0 + 1, y1):
        for x in range(x0 + 1, x1):
            if scan:
                v = 121 if (y - y0) % 2 == 1 else 127
            else:
                d = min(x - x0, y - y0, x1 - x, y1 - y)
                v = {1: 117, 2: 122}.get(d, 126)
            px[x, y] = g(v)
    for x in range(x0, x1 + 1):
        px[x, y0] = DARK; px[x, y1] = HL
    for y in range(y0, y1 + 1):
        px[x0, y] = DARK; px[x1, y] = HL

def slot(x, y):  # x,y = item position as in the menu
    well(x - 1, y - 1, x + 16, y + 16)

# --- background 176x166 ---
panel(0, 0, 175, 73)         # main area across the full width
for i in range(6):
    slot(30 + (i % 3) * 18, 19 + (i // 3) * 18)
well(90, 32, 117, 42, scan=True)        # progress bar (JEI click area)
well(124, 24, 149, 49)                  # large output well (item at 129,29)
panel(0, 75, 175, 165)       # player inventory
for r in range(3):
    for c in range(9):
        slot(8 + c * 18, 84 + r * 18)
for c in range(9):
    slot(8 + c * 18, 142)

# --- Sprites ---
for y in range(9):           # progress fill 26x9 at (176,70)
    shade = [125, 148, 154, 155, 155, 155, 154, 148, 125][y]
    for x in range(26):
        px[176 + x, 70 + y] = (shade, 0, 0, 255)

def icon(ox, pattern, colors):
    """8x8 icon on a dark background, like Powah's gen-mode icons."""
    rect(ox, 0, ox + 7, 7, (20, 20, 20, 255))
    for yy, row in enumerate(pattern):
        for xx, ch in enumerate(row):
            if ch in colors:
                px[ox + xx, yy] = colors[ch]

# "filter" icons: funnel; on = blue (192,0), off = grey (200,0)
FUNNEL = ["........",
          ".######.",
          ".######.",
          "..####..",
          "...##...",
          "...##...",
          "...##...",
          "........"]
icon(192, FUNNEL, {"#": (70, 130, 235, 255)})
icon(200, FUNNEL, {"#": (90, 90, 90, 255)})

# "auto export" icons: thick filled arrow pointing down; on = orange (208,0), off = grey (216,0)
ARROW_DOWN = ["........",
              "..####..",
              "..####..",
              "..####..",
              "########",
              ".######.",
              "..####..",
              "...##..."]
icon(208, ARROW_DOWN, {"#": (240, 140, 20, 255)})
icon(216, ARROW_DOWN, {"#": (90, 90, 90, 255)})

im.save(OUT)
print("ok", OUT)
