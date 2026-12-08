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

# Estados vazios saíram na spec 002: usam o desenho de referência da lua (ReferenceDrawing).

# --- Capa substituta em grafite ----------------------------------------------------------
cover = [
    ("M0,0h100v140h-100z", NONE, PAPER3, 0),
    ("M10,104L34,70L50,88L66,62L90,104Z", GRAPHITE, NONE, 2),
    ("M70,26C64,28 61,34 63,40C65,46 71,48 77,46C74,50 68,51 64,49C57,46 55,38 58,32C61,27 66,25 70,26Z", GRAPHITE, NONE, 1.8),
    ("M16,118C36,114 64,114 84,118", GRAPHITE, NONE, 1.6),
]
emit("cover_fallback", "covers", 140, 140, cover, "Capa substituta em grafite (FR-035a).")
print("ok")

# Bichinhos, roupas, decoração e cenário da Casinha saíram na spec 002: a Casinha agora é
# pixel art (tools/art/sync_pixel_art.py, ADR 0009).
