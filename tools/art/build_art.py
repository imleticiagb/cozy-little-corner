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

# =========================================================================================
# Fase 5 — bichinhos 2 a 10, guarda-roupa, decoração e cenário da Casinha.
# Todos seguem a mesma base de traço (charcoal 2,4; detalhes graphite 1,6; preenchimento
# paper-2) e no máximo uma mancha de cor por desenho.
# =========================================================================================
BLUE_40 = "#669DB0C8"
CORAL_60 = "#99EE8788"
PAPER = "#F8F3E3"
MIST = "#E3E9EE"

def ground():
    return ("M45,174C80,177 130,172 168,175", GRAPHITE, NONE, 2)

def closed_eyes(lx, rx, y):
    return (f"M{lx-6},{y}Q{lx},{y+5} {lx+6},{y}M{rx-6},{y}Q{rx},{y+5} {rx+6},{y}", CHARCOAL, NONE, 2)

def cheeks(lx, rx, y, color=CORAL_40):
    return [(f"M{lx-5},{y}a5,4 0 1,0 10,0a5,4 0 1,0 -10,0", NONE, color, 0),
            (f"M{rx-5},{y}a5,4 0 1,0 10,0a5,4 0 1,0 -10,0", NONE, color, 0)]

def sitting_body(cx=100):
    return (f"M{cx-30},172C{cx-38},142 {cx-30},112 {cx-5},103C{cx+20},95 {cx+41},112 {cx+42},142C{cx+44},160 {cx+38},172 {cx+30},173Z", CHARCOAL, PAPER2, 2.4)

def round_head(cx=98, cy=86, rx=38, ry=33):
    return (f"M{cx-rx},{cy}C{cx-rx},{cy-ry*0.7} {cx-rx*0.55},{cy-ry} {cx},{cy-ry}C{cx+rx*0.55},{cy-ry} {cx+rx},{cy-ry*0.7} {cx+rx},{cy}C{cx+rx},{cy+ry*0.75} {cx+rx*0.5},{cy+ry} {cx},{cy+ry}C{cx-rx*0.5},{cy+ry} {cx-rx},{cy+ry*0.75} {cx-rx},{cy}Z", CHARCOAL, PAPER2, 2.4)

def paws(cx=100):
    return (f"M{cx-16},173C{cx-16},166 {cx-8},164 {cx-6},173M{cx+4},173C{cx+4},166 {cx+12},164 {cx+14},173", CHARCOAL, NONE, 2)

def nose(cx=98, y=97):
    return (f"M{cx-3},{y}Q{cx},{y+3} {cx+3},{y}Q{cx},{y-2} {cx-3},{y}Z", CHARCOAL, CHARCOAL, 1.4)

pets = {
    # Lume: cervinho com galhadas.
    "pet_2_lume": [ground(), sitting_body(), paws(),
        ("M72,62C66,46 58,40 50,38M62,50C58,44 54,46 52,50M124,62C130,46 138,40 146,38M134,50C138,44 142,46 144,50", CHARCOAL, NONE, 2.4),
        ("M64,74C54,72 48,66 46,60C56,60 64,64 68,70M132,74C142,72 148,66 150,60C140,60 132,64 128,70", CHARCOAL, PAPER2, 2),
        round_head(), closed_eyes(84, 112, 86), nose(), *cheeks(78, 118, 96),
        ("M92,120L94,128M102,121L103,130", GRAPHITE, NONE, 1.6)],
    # Nanquim: coelho com coroa de flores (a mancha coral são as flores).
    "pet_3_nanquim": [ground(), sitting_body(), paws(),
        ("M78,62C70,30 74,12 82,10C92,12 92,36 88,60Z", CHARCOAL, PAPER2, 2.4),
        ("M118,62C126,30 122,12 114,10C104,12 104,36 108,60Z", CHARCOAL, PAPER2, 2.4),
        ("M80,58C78,40 80,24 82,18M116,58C118,40 116,24 114,18", GRAPHITE, NONE, 1.6),
        round_head(), closed_eyes(84, 112, 88), nose(98, 99),
        ("M66,62C80,54 116,54 130,62", GRAPHITE, NONE, 1.8),
        ("M70,60a5,5 0 1,0 10,0a5,5 0 1,0 -10,0M92,55a5,5 0 1,0 10,0a5,5 0 1,0 -10,0M114,59a5,5 0 1,0 10,0a5,5 0 1,0 -10,0", CHARCOAL, CORAL_60, 1.4)],
    # Orvalho: coruja de olhos fechados (gota em bruise-blue).
    "pet_4_orvalho": [ground(),
        ("M60,170C52,130 58,72 98,66C138,72 144,130 136,170Z", CHARCOAL, PAPER2, 2.4),
        ("M66,74L62,52L82,68M130,74L134,52L114,68", CHARCOAL, PAPER2, 2.4),
        ("M72,92Q84,100 94,92M102,92Q112,100 124,92", CHARCOAL, NONE, 2.2),
        ("M94,104L98,112L102,104Z", CHARCOAL, CHARCOAL, 1.4),
        ("M64,118C74,132 74,150 68,164M132,118C122,132 122,150 128,164", GRAPHITE, NONE, 1.8),
        ("M86,128q4,4 8,0M100,138q4,4 8,0M88,148q4,4 8,0M102,156q4,4 8,0", GRAPHITE, NONE, 1.4),
        ("M150,96C146,104 146,110 150,112C154,110 154,104 150,96Z", CHARCOAL, BLUE_40, 1.4),
        ("M86,172v-6M110,172v-6", CHARCOAL, NONE, 2)],
    # Bruma: gato da névoa, de perfil.
    "pet_5_bruma": [ground(),
        ("M60,172C54,140 66,116 96,112C128,108 150,126 150,150C150,164 144,172 136,173Z", CHARCOAL, PAPER2, 2.4),
        ("M150,150C176,148 182,120 168,104C168,118 160,132 148,136", CHARCOAL, PAPER2, 2.2),
        ("M48,96C46,76 60,62 80,62C98,62 108,76 106,94C104,110 92,118 76,118C60,118 50,110 48,96Z", CHARCOAL, PAPER2, 2.4),
        ("M56,74L54,48L72,64M86,64L96,44L100,70", CHARCOAL, PAPER2, 2.2),
        ("M62,88Q68,92 74,88", CHARCOAL, NONE, 2),
        ("M46,98L42,99M48,104L40,108", GRAPHITE, NONE, 1.4),
        ("M60,94a5,4 0 1,0 10,0a5,4 0 1,0 -10,0", NONE, BLUE_40, 0),
        ("M80,172C80,166 88,164 90,172M118,172C118,166 126,164 128,172", CHARCOAL, NONE, 2),
        ("M30,150C44,146 52,152 62,148M150,90C162,86 172,90 182,86", GRAPHITE, NONE, 1.4)],
    # Cardo: ouriço de capa de folhas.
    "pet_6_cardo": [ground(),
        ("M54,170C48,140 62,112 92,108L150,120C160,138 158,160 148,172Z", CHARCOAL, PAPER2, 2.4),
        ("M92,108L98,96L106,110L114,98L120,112L128,100L134,116L144,106L146,122L158,116L152,132L164,132L154,146L166,150L154,160", CHARCOAL, NONE, 2),
        ("M100,124C110,118 124,120 130,128C122,136 108,136 100,124Z", CHARCOAL, PAPER, 1.8),
        ("M100,124L130,128", GRAPHITE, NONE, 1.4),
        ("M54,150C46,146 40,140 40,134C46,132 54,134 58,138", CHARCOAL, PAPER2, 2),
        ("M60,134Q66,138 72,134", CHARCOAL, NONE, 2),
        ("M38,136a3,3 0 1,0 6,0a3,3 0 1,0 -6,0", CHARCOAL, CHARCOAL, 1),
        *cheeks(70, 70, 146),
        ("M78,172C78,166 86,164 88,172M124,172C124,166 132,164 134,172", CHARCOAL, NONE, 2)],
    # Lírio: lebre de orelhas longas, de perfil.
    "pet_7_lirio": [ground(),
        ("M66,172C60,142 70,118 100,114C130,110 148,128 148,152C148,166 142,172 134,173Z", CHARCOAL, PAPER2, 2.4),
        ("M146,148C156,144 160,152 154,158", CHARCOAL, PAPER2, 2),
        ("M50,100C48,82 60,70 78,70C96,70 106,84 104,100C102,114 90,120 76,120C60,120 52,112 50,100Z", CHARCOAL, PAPER2, 2.4),
        ("M80,72C84,46 98,24 112,18C116,28 104,50 90,74", CHARCOAL, PAPER2, 2.2),
        ("M72,72C70,46 76,24 86,18C92,28 88,52 80,74", CHARCOAL, PAPER2, 2.2),
        ("M62,94Q68,98 74,94", CHARCOAL, NONE, 2),
        ("M50,102L46,103", GRAPHITE, NONE, 1.4),
        ("M60,104a5,4 0 1,0 10,0a5,4 0 1,0 -10,0", NONE, CORAL_40, 0),
        ("M86,172C86,166 94,164 96,172M120,172C120,166 128,164 130,172", CHARCOAL, NONE, 2)],
    # Sereno: pequeno dragão de musgo (barriga em bruise-blue).
    "pet_8_sereno": [ground(),
        ("M136,160C160,162 176,150 178,132C170,140 160,144 148,142", CHARCOAL, PAPER2, 2.2),
        ("M172,132C178,124 186,126 184,134C180,138 174,138 172,132Z", CHARCOAL, PAPER2, 1.6),
        sitting_body(),
        ("M88,128C92,120 108,120 112,128C114,146 112,160 100,164C88,160 86,146 88,128Z", NONE, BLUE_40, 0),
        ("M66,118C48,104 40,88 46,76C56,88 64,96 72,104M132,118C150,104 158,88 152,76C142,88 134,96 126,104", CHARCOAL, PAPER2, 2),
        round_head(98, 84, 36, 31),
        ("M84,54L88,44L94,54L98,42L104,54L110,46L112,58", CHARCOAL, NONE, 2),
        closed_eyes(84, 112, 84), nose(98, 95),
        paws()],
    # Ninho: passarinho de penas eriçadas.
    "pet_9_ninho": [ground(),
        ("M56,138C56,104 76,82 102,82C130,82 148,104 146,136C144,160 126,172 100,172C74,172 56,160 56,138Z", CHARCOAL, PAPER2, 2.4),
        ("M84,84L86,70L94,82L98,66L104,82L112,70L114,86", CHARCOAL, NONE, 2),
        ("M146,124C162,118 172,124 170,134C162,132 154,134 146,138", CHARCOAL, PAPER2, 2),
        ("M68,128C80,124 92,132 94,146C82,150 70,142 68,128Z", GRAPHITE, NONE, 1.8),
        ("M80,110Q86,114 92,110M106,110Q112,114 118,110", CHARCOAL, NONE, 2),
        ("M96,118L100,126L104,118Z", CHARCOAL, CHARCOAL, 1.4),
        *cheeks(78, 120, 122),
        ("M90,172v6M108,172v6", CHARCOAL, NONE, 2)],
    # Aurora: cervo-lunar adormecido, deitado, com lua crescente na testa.
    "pet_10_aurora": [ground(),
        ("M40,170C40,146 64,130 104,130C146,130 170,146 170,168Z", CHARCOAL, PAPER2, 2.4),
        ("M168,164C182,160 186,150 180,144", CHARCOAL, NONE, 2),
        ("M38,124C36,104 50,92 68,92C86,92 96,106 94,122C92,136 80,144 66,144C50,144 40,136 38,124Z", CHARCOAL, PAPER2, 2.4),
        ("M52,94C46,80 40,74 32,72M44,84C40,80 36,82 34,86M80,94C84,78 92,72 100,70M88,82C92,78 96,80 98,84", CHARCOAL, NONE, 2.2),
        ("M60,100C56,104 56,110 60,112C58,108 58,104 60,100Z", CHARCOAL, BLUE_40, 1.4),
        ("M50,122Q56,126 62,122M70,122Q76,126 82,122", CHARCOAL, NONE, 2),
        ("M100,150C112,146 126,148 136,154M112,160C122,158 132,160 140,164", GRAPHITE, NONE, 1.6)],
}
pet_names = {"pet_2_lume": "cervinho com galhadas", "pet_3_nanquim": "coelho com coroa de flores", "pet_4_orvalho": "coruja de olhos fechados",
             "pet_5_bruma": "gato da névoa, de perfil", "pet_6_cardo": "ouriço de capa de folhas", "pet_7_lirio": "lebre de orelhas longas",
             "pet_8_sereno": "pequeno dragão de musgo", "pet_9_ninho": "passarinho de penas eriçadas", "pet_10_aurora": "cervo-lunar adormecido"}
for name, strokes in pets.items():
    emit(name, "pets", 200, 200, strokes, f"{pet_names[name]}; uma mancha de cor no máximo.")

# --- Guarda-roupa: cada peça em viewport 100, encaixada nas âncoras do bichinho ----------
wardrobe = {
    "wardrobe_flower_crown": [("M14,58C34,44 66,44 86,58", GRAPHITE, NONE, 3),
        ("M20,54a7,7 0 1,0 14,0a7,7 0 1,0 -14,0M43,47a7,7 0 1,0 14,0a7,7 0 1,0 -14,0M66,54a7,7 0 1,0 14,0a7,7 0 1,0 -14,0", CHARCOAL, CORAL_60, 2)],
    "wardrobe_knit_scarf": [("M12,42C36,56 64,56 88,42L90,56C64,70 36,70 10,56Z", CHARCOAL, PAPER3, 2.4),
        ("M62,62L66,90L78,88L74,60", CHARCOAL, PAPER3, 2.2), ("M24,50l2,10M38,54l1,10M52,56v10M66,54l-1,10", GRAPHITE, NONE, 1.6)],
    "wardrobe_moss_sweater": [("M14,30C30,22 70,22 86,30L92,72C70,80 30,80 8,72Z", CHARCOAL, PAPER3, 2.4),
        ("M20,40l60,0M18,52l64,0M16,64l68,0", GRAPHITE, NONE, 1.6), ("M40,26C44,34 56,34 60,26", CHARCOAL, NONE, 2)],
    "wardrobe_wool_hat": [("M16,66C16,36 32,20 50,20C68,20 84,36 84,66Z", CHARCOAL, PAPER3, 2.4),
        ("M12,66h76v12h-76z", CHARCOAL, PAPER2, 2.2), ("M44,14a6,6 0 1,0 12,0a6,6 0 1,0 -12,0", CHARCOAL, PAPER2, 2),
        ("M30,40v24M50,34v30M70,40v24", GRAPHITE, NONE, 1.6)],
    "wardrobe_blush_bow": [("M50,50C38,36 18,36 18,50C18,64 38,64 50,50C62,36 82,36 82,50C82,64 62,64 50,50Z", CHARCOAL, CORAL_60, 2.2),
        ("M46,54L40,76M54,54L60,76", CHARCOAL, NONE, 2.2)],
    "wardrobe_mist_cape": [("M20,20C40,30 60,30 80,20L94,86C66,94 34,94 6,86Z", CHARCOAL, MIST, 2.4),
        ("M30,40C34,60 32,76 28,88M70,40C66,60 68,76 72,88", GRAPHITE, NONE, 1.6)],
    "wardrobe_leaf_sprig": [("M50,80C50,60 52,40 58,22", CHARCOAL, NONE, 2.4),
        ("M52,58C40,54 34,44 36,36C46,38 52,46 52,58ZM56,40C66,32 76,32 80,38C74,46 64,46 56,40Z", CHARCOAL, PAPER3, 2)],
    "wardrobe_dotted_scarf": [("M12,42C36,56 64,56 88,42L90,56C64,70 36,70 10,56Z", CHARCOAL, PAPER3, 2.4),
        ("M26,54a2,2 0 1,0 4,0a2,2 0 1,0 -4,0M44,58a2,2 0 1,0 4,0a2,2 0 1,0 -4,0M62,56a2,2 0 1,0 4,0a2,2 0 1,0 -4,0M78,50a2,2 0 1,0 4,0a2,2 0 1,0 -4,0", CHARCOAL, CHARCOAL, 1)],
    "wardrobe_patch_vest": [("M18,26C34,20 66,20 82,26L86,76C62,82 38,82 14,76Z", CHARCOAL, PAPER3, 2.4),
        ("M50,24V80", CHARCOAL, NONE, 2), ("M24,40h16v14h-16zM60,52h16v14h-16z", GRAPHITE, NONE, 1.6)],
    "wardrobe_moon_crown": [("M16,62C34,52 66,52 84,62L80,72C62,64 38,64 20,72Z", CHARCOAL, PAPER3, 2.2),
        ("M56,20C46,22 40,32 44,42C48,50 58,52 64,48C58,52 48,52 42,46C34,38 36,24 46,20C49,19 52,19 56,20Z", CHARCOAL, BLUE_40, 2)],
    "wardrobe_silver_bell": [("M14,40C38,52 62,52 86,40", CHARCOAL, NONE, 2.4),
        ("M40,54C40,44 60,44 60,54L64,72H36Z", CHARCOAL, PAPER3, 2.2), ("M46,76a4,4 0 1,0 8,0a4,4 0 1,0 -8,0", CHARCOAL, CHARCOAL, 1)],
    "wardrobe_feather_mantle": [("M18,20C40,28 60,28 82,20L96,84C66,92 34,92 4,84Z", CHARCOAL, PAPER2, 2.4),
        ("M20,46q6,-8 12,0M44,50q6,-8 12,0M68,46q6,-8 12,0M30,66q6,-8 12,0M56,68q6,-8 12,0", GRAPHITE, NONE, 1.6)],
}
for name, strokes in wardrobe.items():
    emit(name, "wardrobe", 100, 100, strokes, "Peça do guarda-roupa em grafite.")

# --- Decoração: viewport 100, posicionada livremente no cenário ---------------------------
decor = {
    "decor_moon_lamp": [("M44,92h12M50,92V54", CHARCOAL, NONE, 2.4),
        ("M66,18C54,20 46,32 50,44C54,54 66,58 74,54C68,60 56,60 48,54C38,46 38,30 48,22C53,18 59,17 66,18Z", CHARCOAL, BLUE_40, 2.2)],
    "decor_notebook_stack": [("M18,84h64v10h-64zM22,72h58v12h-58zM16,60h62v12h-62z", CHARCOAL, PAPER2, 2.2),
        ("M30,60v12M64,72v12", GRAPHITE, NONE, 1.6)],
    "decor_plant_pot": [("M32,64h36l-6,30h-24z", CHARCOAL, PAPER3, 2.4),
        ("M50,64C50,44 46,30 36,22M50,58C54,40 62,30 74,26M50,50C40,46 30,48 24,54", CHARCOAL, NONE, 2.2),
        ("M36,22C30,26 30,34 38,36C42,30 40,24 36,22ZM74,26C70,32 72,38 78,38C80,32 78,26 74,26Z", CHARCOAL, PAPER2, 1.8)],
    "decor_woven_rug": [("M8,74C30,66 70,66 92,74C70,86 30,86 8,74Z", CHARCOAL, PAPER3, 2.4),
        ("M20,74C36,70 64,70 80,74C64,80 36,80 20,74Z", GRAPHITE, NONE, 1.6)],
    "decor_patch_cushion": [("M14,60C14,46 30,40 50,40C70,40 86,46 86,60C86,74 70,82 50,82C30,82 14,74 14,60Z", CHARCOAL, PAPER3, 2.4),
        ("M50,42V80M16,60H84", GRAPHITE, NONE, 1.6)],
    "decor_jar_shelf": [("M8,70h84", CHARCOAL, NONE, 3), ("M16,46h16v24h-16zM42,40h18v30h-18zM70,50h14v20h-14z", CHARCOAL, PAPER2, 2),
        ("M18,40h12M44,34h14", GRAPHITE, NONE, 2)],
    "decor_drawing_line": [("M6,24C34,34 66,34 94,24", GRAPHITE, NONE, 1.8),
        ("M18,28h20v26h-20zM56,30h24v30h-24z", CHARCOAL, PAPER, 2), ("M22,48l6,-10l6,10M60,52c4,-8 12,-8 16,0", GRAPHITE, NONE, 1.4)],
    "decor_steaming_cup": [("M30,56h36c0,18 -8,30 -18,30c-10,0 -18,-12 -18,-30z", CHARCOAL, PAPER2, 2.4),
        ("M66,62c8,0 10,10 2,14", CHARCOAL, NONE, 2), ("M40,48c-4,-6 4,-10 0,-18M52,48c-4,-6 4,-10 0,-18", GRAPHITE, NONE, 1.6)],
    "decor_leaf_mobile": [("M50,8V30M20,30H80", CHARCOAL, NONE, 2),
        ("M20,30V48M50,30V58M80,30V44", GRAPHITE, NONE, 1.4),
        ("M20,48C14,54 16,62 20,64C24,60 26,52 20,48ZM50,58C44,64 46,72 50,74C54,70 56,62 50,58ZM80,44C74,50 76,58 80,60C84,56 86,48 80,44Z", CHARCOAL, PAPER3, 1.8)],
    "decor_rain_window": [("M18,14h64v66h-64z", CHARCOAL, MIST, 2.4), ("M50,14v66M18,46h64", CHARCOAL, NONE, 2),
        ("M28,22l-3,8M40,28l-3,8M62,22l-3,8M72,32l-3,8M30,56l-3,8M66,60l-3,8", GRAPHITE, NONE, 1.6)],
    "decor_yarn_basket": [("M18,62h64l-8,28h-48z", CHARCOAL, PAPER3, 2.4),
        ("M34,60a12,12 0 1,1 24,0", CHARCOAL, PAPER2, 2), ("M58,58c10,-2 20,4 24,12", GRAPHITE, NONE, 1.6),
        ("M26,72h48M28,82h44", GRAPHITE, NONE, 1.4)],
    "decor_paper_lantern": [("M50,6V20", CHARCOAL, NONE, 2),
        ("M30,24h40c6,14 6,40 0,54h-40c-6,-14 -6,-40 0,-54z", CHARCOAL, PAPER, 2.4),
        ("M30,38h40M28,52h44M30,66h40", GRAPHITE, NONE, 1.4),
        ("M42,44a8,8 0 1,0 16,0a8,8 0 1,0 -16,0", NONE, CORAL_40, 0)],
}
for name, strokes in decor.items():
    emit(name, "decor", 100, 100, strokes, "Item de decoração da Casinha.")

# --- Cenário da Casinha: parede, chão de tábuas e rodapé ------------------------------------
house = [
    ("M0,0h200v200h-200z", NONE, PAPER, 0),
    ("M0,128h200v72h-200z", NONE, PAPER3, 0),
    ("M0,128C60,126 140,130 200,127", CHARCOAL, NONE, 2.2),
    ("M0,150C70,148 130,152 200,149M0,174C60,172 140,176 200,173", GRAPHITE, NONE, 1.4),
    ("M40,128L30,200M100,128V200M160,128L170,200", GRAPHITE, NONE, 1.2),
    ("M10,40C40,38 70,42 100,40C130,38 160,42 190,40", GRAPHITE, NONE, 1),
]
emit("house_scene", "house", 200, 200, house, "Cenário da Casinha: parede de papel e chão de tábuas.")
print("fase 5 ok")
