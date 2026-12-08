# ADR 0009 — Pixel art num único Canvas

- **Status**: aceita (2026-12-08)
- **Decisão**: cada cena de pixel art (telinha da Casinha, cartão da Início, miniaturas) é um
  único `Canvas` (`PixelScene`) que desenha recortes de `ImageBitmap` com
  `drawImage(..., filterQuality = FilterQuality.None)` em destinos inteiros. Um pixel da arte
  ocupa `round(escala × densidade)` pixels físicos. A escala é o maior inteiro em que o quarto
  de 144 px cabe na largura da telinha, com mínimo 2× (`SceneScale.fit`). As PNGs ficam em
  `res/drawable-nodpi/` (sem escala por densidade), copiadas de `art/` por
  `tools/art/sync_pixel_art.py`, que recusa arte sem registro em `art/README.md` e gera
  `PixelSheetSizes.kt`. Os recortes dos packs ficam em `PixelAtlas` (`:domain`), testados
  contra esses tamanhos.
- **Motivo**: constituição v1.4.0 (Princípio XVI e "Tela do bichinho"): pixel duro, escala
  inteira e a mesma para toda a cena. `Image` com `ContentScale` filtra e aceita escala
  fracionária; várias camadas separadas arredondam de jeitos diferentes.
- **Alternativas rejeitadas**: `Image` por camada; `ImageView` com filtro desligado via
  `AndroidView`; PNGs pré-ampliadas no build (APK maior e escala fixa).
