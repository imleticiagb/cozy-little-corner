# Bichinhos em pixel art: sprites animadas

Cada arquivo `.png` traz um bichinho. Cada quadro tem **32×32 px** e o fundo é transparente.
Os quadros ficam lado a lado, da esquerda para a direita, e cada linha é uma animação:

| Linha | Animação | Quadros |
|---|---|---|
| 0 | parado (respira e pisca) | 4 |
| 1 | andando (nadando no peixinho, pulando no sapo, rastejando na cobra) | 6 |
| 2 | dormindo (com Zzz) | 4 |
| 3 | feliz (pulinho + coração) | 4 |

Velocidade sugerida: 6 a 8 quadros por segundo. Use escala "nearest" (sem suavizar) para os pixels ficarem nítidos.
O arquivo `animacoes.json` traz essas mesmas informações para usar no código.
Os arquivos `*_preview.gif` mostram as animações ampliadas, só para conferir.

Bichinhos: hamster, ouriço, tartaruga, axolote, patinho, sapo, cobra, peixinho.
