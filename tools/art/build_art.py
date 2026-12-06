#!/usr/bin/env python3
"""Gera as fontes SVG (art/) e os VectorDrawables (res/drawable/) das ilustrações em grafite.

Cada desenho é uma lista de traços: (pathData, stroke, fill, largura). As cores são só os
tokens da constituição. Estados vazios usam só traços (sem preenchimento), porque são tingidos
com moonlight na cena noturna. Uso: python3 tools/art/build_art.py
"""
import os

PAPER2 = "#F1EDDD"
PAPER3 = "#E9E4D8"
GRAPHITE = "#938E86"
CHARCOAL = "#3E463F"
CORAL_40 = "#66EE8788"
NONE = None

def svg(name, size, strokes, out_dir):
    lines = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {size} {size}" width="{size}" height="{size}">']
    for d, stroke, fill, width in strokes:
        f = fill or "none"
        s = stroke or "none"
        lines.append(f'  <path d="{d}" fill="{f}" stroke="{s}" stroke-width="{width}" stroke-linecap="round" stroke-linejoin="round"/>')
    lines.append("</svg>")
    open(os.path.join(out_dir, name + ".svg"), "w").write("\n".join(lines) + "\n")

def vector(name, size, dp, strokes, comment):
    out = ['<?xml version="1.0" encoding="utf-8"?>', f"<!-- {comment} Fonte: art/. Gerado por tools/art/build_art.py. -->",
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
           f'    android:width="{dp}dp"', f'    android:height="{dp}dp"',
           f'    android:viewportWidth="{size}"', f'    android:viewportHeight="{size}">']
    for d, stroke, fill, width in strokes:
        out.append("    <path")
        if fill:
            out.append(f'        android:fillColor="{fill}"')
        if stroke:
            out += [f'        android:strokeColor="{stroke}"', f'        android:strokeWidth="{width}"',
                    '        android:strokeLineCap="round"', '        android:strokeLineJoin="round"']
        out.append(f'        android:pathData="{d}" />')
    out.append("</vector>")
    open(f"app/src/main/res/drawable/{name}.xml", "w").write("\n".join(out) + "\n")

def emit(name, folder, size, dp, strokes, comment):
    svg(name, size, strokes, os.path.join("art", folder))
    vector(name, size, dp, strokes, comment)

# --- Bichinho 1: Musgo, raposinha de orelhas pontudas, olhos fechados ---------------------
musgo = [
    ("M50,172C80,175 130,170 172,173", GRAPHITE, NONE, 2),
    ("M138,160C168,158 182,132 170,110C164,124 154,136 140,140", CHARCOAL, PAPER2, 2.4),
    ("M168,118C166,128 160,134 152,138", GRAPHITE, NONE, 1.6),
    ("M70,170C62,140 70,111 95,101C120,93 141,110 142,140C144,158 138,170 130,172Z", CHARCOAL, PAPER2, 2.4),
    ("M88,122L92,131M98,124L100,135M108,122L106,131", GRAPHITE, NONE, 1.6),
    ("M84,171C84,164 92,162 94,171M104,171C104,164 112,162 114,171", CHARCOAL, NONE, 2),
    ("M66,72L58,30L86,56", CHARCOAL, PAPER2, 2.4),
    ("M130,72L140,30L112,56", CHARCOAL, PAPER2, 2.4),
    ("M60,90C58,68 74,52 98,52C122,52 138,68 136,90C134,108 118,118 98,118C78,118 62,108 60,90Z", CHARCOAL, PAPER2, 2.4),
    ("M66,62L62,41L77,55M130,62L135,41L120,55", GRAPHITE, NONE, 1.6),
    ("M76,96a5,4 0 1,0 10,0a5,4 0 1,0 -10,0", NONE, CORAL_40, 0),
    ("M110,96a5,4 0 1,0 10,0a5,4 0 1,0 -10,0", NONE, CORAL_40, 0),
    ("M78,86Q84,91 90,86M106,86Q112,91 118,86", CHARCOAL, NONE, 2),
    ("M95,99Q98,102 101,99Q98,97 95,99Z", CHARCOAL, CHARCOAL, 1.4),
    ("M98,101Q96,106 92,106M98,101Q100,106 104,106", CHARCOAL, NONE, 1.6),
]
emit("pet_1_musgo", "pets", 200, 200, musgo, "Musgo: raposinha de orelhas pontudas, olhos fechados; uma mancha de cor (coral).")

# --- Estados vazios: cena noturna, só traços ----------------------------------------------
INK = CHARCOAL
scribble_star = "M{x},{y}l2,5l5,1l-4,3l1,5l-4,-3l-4,3l1,-5l-4,-3l5,-1z"
def star(x, y):
    return (scribble_star.format(x=x, y=y), INK, NONE, 1.4)
moon = ("M88,14C80,16 75,24 77,32C79,40 87,45 95,43C92,48 85,50 79,48C70,45 65,35 68,26C71,18 79,13 88,14Z", INK, NONE, 2)

empty = {
    "empty_diary": [moon, star(20, 18), star(40, 8),
        ("M18,96C34,90 48,90 60,98C72,90 86,90 102,96L102,62C86,56 72,56 60,64C48,56 34,56 18,62Z", INK, NONE, 2),
        ("M60,64L60,98", INK, NONE, 1.6),
        ("M28,70C36,68 44,68 50,71M28,78C36,76 44,76 50,79M70,71C76,68 84,68 92,70", INK, NONE, 1.4)],
    "empty_media": [moon, star(22, 14),
        ("M20,54h64v40h-64z", INK, NONE, 2),
        ("M46,66L60,74L46,82Z", INK, NONE, 1.8),
        ("M40,104h24M52,94v10", INK, NONE, 1.6)],
    "empty_meals": [moon, star(24, 20),
        ("M26,74h56c-1,14 -12,26 -28,26c-16,0 -27,-12 -28,-26z", INK, NONE, 2),
        ("M82,78c8,0 10,10 2,14", INK, NONE, 1.8),
        ("M44,64c-3,-5 3,-9 0,-14M56,64c-3,-5 3,-9 0,-14M68,64c-3,-5 3,-9 0,-14", INK, NONE, 1.6),
        ("M20,104h72", INK, NONE, 1.4)],
    "empty_medications": [moon, star(18, 26),
        ("M30,100C32,76 46,60 72,56C70,82 56,98 30,100Z", INK, NONE, 2),
        ("M30,100L58,70M42,88l-8,-6M50,80l-6,-8", INK, NONE, 1.6),
        ("M74,104c6,-10 12,-10 18,0", INK, NONE, 1.4)],
    "empty_water_history": [moon, star(20, 16),
        ("M50,40C42,54 32,64 32,76C32,88 40,96 50,96C60,96 68,88 68,76C68,64 58,54 50,40Z", INK, NONE, 2),
        ("M43,74q3,3 6,0M53,74q3,3 6,0", INK, NONE, 1.6),
        ("M22,106c10,-4 18,-4 28,0c10,4 18,4 28,0", INK, NONE, 1.4)],
}
for name, strokes in empty.items():
    emit(name, "empty", 120, 120, strokes, "Estado vazio noturno (tingido com moonlight).")

# --- Capa substituta em grafite ----------------------------------------------------------
cover = [
    ("M0,0h100v140h-100z", NONE, PAPER3, 0),
    ("M10,104L34,70L50,88L66,62L90,104Z", GRAPHITE, NONE, 2),
    ("M70,26C64,28 61,34 63,40C65,46 71,48 77,46C74,50 68,51 64,49C57,46 55,38 58,32C61,27 66,25 70,26Z", GRAPHITE, NONE, 1.8),
    ("M16,118C36,114 64,114 84,118", GRAPHITE, NONE, 1.6),
]
emit("cover_fallback", "covers", 140, 140, cover, "Capa substituta em grafite (FR-035a).")
print("ok")
