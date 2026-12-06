#!/usr/bin/env bash
# Gera as fontes estáticas usadas pelo app a partir das fontes variáveis OFL do
# repositório google/fonts (research.md §R3). Requer: python3 -m pip install fonttools.
#
# Uso: tools/fonts/make_static_fonts.sh <pasta-com-as-fontes-variaveis> [saida]
set -euo pipefail

SRC="${1:?informe a pasta com as fontes variáveis baixadas de github.com/google/fonts}"
OUT="${2:-app/src/main/res/font}"
PY="${PYTHON:-python3}"

instance() {
    local input="$1" output="$2"; shift 2
    "$PY" -m fontTools.varLib.instancer --static --quiet -o "$OUT/$output" "$SRC/$input" "$@"
}

mkdir -p "$OUT"
instance "CormorantGaramond[wght].ttf" cormorant_garamond_medium.ttf wght=500
instance "CormorantGaramond-Italic[wght].ttf" cormorant_garamond_medium_italic.ttf wght=500
instance "NunitoSans[YTLC,opsz,wdth,wght].ttf" nunito_sans_regular.ttf wght=400 opsz=drop wdth=drop YTLC=drop
instance "NunitoSans[YTLC,opsz,wdth,wght].ttf" nunito_sans_semibold.ttf wght=600 opsz=drop wdth=drop YTLC=drop
instance "Caveat[wght].ttf" caveat_regular.ttf wght=400
echo "Fontes geradas em $OUT"
