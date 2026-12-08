#!/usr/bin/env python3
"""Gera os ícones do app a partir de dois desenhos de referência (dia e noite).

O app troca o ícone pelo relógio: perfil com galhadas das 06:00 às 17:59, figura abraçando a
lua das 18:00 às 05:59. Cada desenho vira a camada da frente de um ícone adaptativo de 108 dp,
ocupando a camada inteira; o launcher mostra o miolo (cerca de 72 dp) com a máscara dele.

Uso:
    python3 tools/art/build_icons.py           # gera
    python3 tools/art/build_icons.py --check   # só compara; código de saída 1 se diferir
"""

from __future__ import annotations

import io
import sys
from pathlib import Path

from PIL import Image, ImageOps

ROOT = Path(__file__).resolve().parents[2]
ART = ROOT / "art/reference"
RES = ROOT / "app/src/main/res"

# Lado da camada de 108 dp em cada densidade.
DENSITIES = {"mdpi": 108, "hdpi": 162, "xhdpi": 216, "xxhdpi": 324, "xxxhdpi": 432}

# (desenho, prefixo do recurso, recorte quadrado no original de 960 px, traço escuro no claro?)
ICONS = [
    ("ref-perfil-galhadas.jpg", "ic_launcher_day", (0, 0, 960, 960), True),
    ("ref-abraco-lua.jpg", "ic_launcher_night", (0, 0, 960, 960), False),
]


def _encode(im: Image.Image) -> bytes:
    buf = io.BytesIO()
    im.save(buf, format="WEBP", quality=90, method=6)
    return buf.getvalue()


def render(src: Path, box: tuple[int, int, int, int], side: int) -> bytes:
    return _encode(Image.open(src).convert("RGB").crop(box).resize((side, side), Image.LANCZOS))


def render_monochrome(src: Path, box: tuple[int, int, int, int], side: int, dark_on_light: bool) -> bytes:
    """Camada para ícones temáticos: só a forma do desenho, como transparência.

    Desenho claro sobre fundo escuro (lua) usa a claridade; desenho escuro sobre papel
    (galhadas) usa o inverso. O contraste é esticado para a forma aparecer no tamanho do ícone.
    """
    gray = ImageOps.grayscale(Image.open(src).convert("RGB").crop(box).resize((side, side), Image.LANCZOS))
    if dark_on_light:
        gray = ImageOps.invert(gray)
    alpha = ImageOps.autocontrast(gray, cutoff=2)
    im = Image.new("RGBA", (side, side), (255, 255, 255, 0))
    im.putalpha(alpha)
    return _encode(im)


def outputs():
    """Cada arquivo gerado e o conteúdo esperado."""
    for file, name, box, dark_on_light in ICONS:
        for density, side in DENSITIES.items():
            folder = RES / f"mipmap-{density}"
            yield folder / f"{name}_foreground.webp", render(ART / file, box, side)
            yield folder / f"{name}_monochrome.webp", render_monochrome(ART / file, box, side, dark_on_light)


def main() -> int:
    check = "--check" in sys.argv[1:]
    differs = []
    for out, data in outputs():
        if check:
            if not out.exists() or out.read_bytes() != data:
                differs.append(str(out.relative_to(ROOT)))
        else:
            out.parent.mkdir(parents=True, exist_ok=True)
            out.write_bytes(data)
    if differs:
        print("Ícones desatualizados:\n  " + "\n  ".join(differs))
        return 1
    print("Ícones OK" if check else "Ícones gerados")
    return 0


if __name__ == "__main__":
    sys.exit(main())
