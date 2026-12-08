#!/usr/bin/env python3
"""Copia a pixel art e os desenhos de referência de `art/` para o APK (research.md §R2).

- PNGs de pixel art vão para `app/src/main/res/drawable-nodpi/px_*.png`, sem recolorir nem
  redimensionar. A única transformação é acrescentar 4 px transparentes no topo de
  `FreeCats2.png` (256 × 188), para que as linhas fiquem na mesma grade de 64 px de
  `FreeCats.png`.
- Os quatro desenhos de referência viram `ref_*.webp` (qualidade 85, lado maior 720 px).
- Gera `domain/.../pixel/PixelSheetSizes.kt` com largura e altura de cada folha.
- Falha se uma arte de origem não estiver registrada em `art/README.md` (Princípio XIII).

Uso:
    python3 tools/art/sync_pixel_art.py           # copia e gera
    python3 tools/art/sync_pixel_art.py --check   # só compara; código de saída 1 se diferir
"""

from __future__ import annotations

import io
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ART = ROOT / "art"
RES = ROOT / "app/src/main/res/drawable-nodpi"
SIZES_KT = ROOT / "domain/src/main/kotlin/com/diariojaque/domain/pixel/PixelSheetSizes.kt"

TOFFEE = "packs/toffeecraft-pet-mobile"
KELANO = "packs/kelano-cozy-houseplants/sprites_32x32"

# (origem relativa a art/, nome do recurso, padding no topo em px)
PIXEL: list[tuple[str, str, int]] = [
    ("backgrounds/quarto-dia.png", "px_room_day", 0),
    ("backgrounds/quarto-noite.png", "px_room_night", 0),
    ("sprites/cat-sprite-sheet.png", "px_pet_cat", 0),
    *[(f"sprites/bichinhos/{n}.png", f"px_pet_{n}", 0) for n in (
        "hamster", "ourico", "tartaruga", "axolote", "patinho", "sapo", "cobra", "peixinho")],
    (f"{TOFFEE}/FreeCats.png", "px_pet_toffee_cat", 0),
    (f"{TOFFEE}/FreeCats2.png", "px_pet_toffee_cat_black", 4),
    (f"{TOFFEE}/FreeBunny.png", "px_pet_toffee_bunny", 0),
    (f"{TOFFEE}/GoldenRetriver.png", "px_pet_toffee_golden", 0),
    (f"{TOFFEE}/FreeDemo.png", "px_pack_toffee_demo", 0),
    ("packs/shubibubi-cozy-interior/interior-free.png", "px_pack_interior", 0),
    *[(f"{KELANO}/{f}.png", f"px_plant_{f}", 0) for f in (
        "01_monstera", "06_fern_basket", "10_bonsai", "12_peace_lily", "13_african_violet",
        "15_ranunculus", "17_hanging_pothos", "18_macrame_hanger", "20_teacup_plant",
        "21_window_box")],
]

REFERENCES: list[tuple[str, str]] = [
    ("reference/ref-elfo-gola-alta.jpg", "ref_elfo"),
    ("reference/ref-perfil-galhadas.jpg", "ref_galhadas"),
    ("reference/ref-cabelo-coral.jpg", "ref_coral"),
    ("reference/ref-abraco-lua.jpg", "ref_lua"),
]


def registered(rel: str, readme: str) -> bool:
    """A arte está no README pelo caminho, pelo nome do arquivo ou por uma pasta-mãe."""
    path = Path(rel)
    candidates = {rel, path.name}
    for parent in path.parents:
        if str(parent) != ".":
            candidates.add(f"{parent.name}/")
            candidates.add(f"{parent}/")
    return any(c in readme for c in candidates)


def pixel_bytes(src: Path, pad_top: int) -> tuple[bytes, tuple[int, int]]:
    im = Image.open(src).convert("RGBA")
    if pad_top:
        padded = Image.new("RGBA", (im.width, im.height + pad_top), (0, 0, 0, 0))
        padded.paste(im, (0, pad_top))
        im = padded
    buf = io.BytesIO()
    im.save(buf, format="PNG", optimize=True)
    return buf.getvalue(), im.size


def webp_bytes(src: Path) -> bytes:
    im = Image.open(src).convert("RGB")
    im.thumbnail((720, 720), Image.LANCZOS)
    buf = io.BytesIO()
    im.save(buf, format="WEBP", quality=85, method=6)
    return buf.getvalue()


def sizes_kotlin(sizes: dict[str, tuple[int, int]]) -> str:
    lines = "\n".join(
        f'        "{name}" to SheetSize({w}, {h}),' for name, (w, h) in sorted(sizes.items()))
    return f"""// Gerado por tools/art/sync_pixel_art.py. Não editar à mão.
package com.diariojaque.domain.pixel

data class SheetSize(val width: Int, val height: Int)

/** Tamanho, em pixels da arte, de cada folha empacotada em `res/drawable-nodpi`. */
object PixelSheetSizes {{
    val byResource: Map<String, SheetSize> = mapOf(
{lines}
    )
}}
"""


def main() -> int:
    check = "--check" in sys.argv[1:]
    readme = (ART / "README.md").read_text(encoding="utf-8")
    outputs: dict[Path, bytes] = {}
    sizes: dict[str, tuple[int, int]] = {}
    missing: list[str] = []

    for rel, name, pad in PIXEL:
        if not registered(rel, readme):
            missing.append(rel)
        data, size = pixel_bytes(ART / rel, pad)
        outputs[RES / f"{name}.png"] = data
        sizes[name] = size
    for rel, name in REFERENCES:
        if not registered(rel, readme):
            missing.append(rel)
        outputs[RES / f"{name}.webp"] = webp_bytes(ART / rel)
    outputs[SIZES_KT] = sizes_kotlin(sizes).encode("utf-8")

    if missing:
        print("Arte sem registro em art/README.md:", *missing, sep="\n  ", file=sys.stderr)
        return 1

    if check:
        stale = [p for p, d in outputs.items() if not p.exists() or p.read_bytes() != d]
        if stale:
            print("Fora de sincronia:", *[p.relative_to(ROOT) for p in stale], sep="\n  ",
                  file=sys.stderr)
            return 1
        print(f"OK: {len(outputs)} arquivos em sincronia")
        return 0

    for path, data in outputs.items():
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
    print(f"Gerados {len(outputs)} arquivos")
    return 0


if __name__ == "__main__":
    sys.exit(main())
