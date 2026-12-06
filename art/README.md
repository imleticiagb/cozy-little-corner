# Arte do Diário Jaque

Ilustrações autorais em grafite (research.md §R14). Cada desenho tem a fonte em SVG nesta pasta
e o VectorDrawable correspondente em `app/src/main/res/drawable/`, gerados juntos por
`python3 tools/art/build_art.py` a partir da mesma lista de traços.

## Regras (constituição, Sistema de Design)

- Grafite em escala de cinza: traços `charcoal` e `graphite`, preenchimentos em tons de papel.
- No máximo **uma** mancha de cor por ilustração: coral **ou** bruise-blue.
- Personagens de fantasia suave: orelhas pontudas, galhadas, coroas de flores, olhos fechados
  ou de perfil.
- Estados vazios: só traços, sem preenchimento (são tingidos com moonlight sobre charcoal).
- Estrelas rabiscadas só podem aparecer **dentro** de ilustrações.
- Nunca `#000000` nem `#FFFFFF`.

## Âncoras dos bichinhos

Cada bichinho declara em `core/theme/illustration/PetAnchors.kt` três pontos normalizados
(0..1) onde as roupas se encaixam: `head`, `neck` e `body`.

## Revisão antes de entrar no build

- [ ] Segue as regras acima
- [ ] Legível em 96 dp e em 240 dp
- [ ] Revisado nos temas claro e escuro
- [ ] Sem arte provisória: só entra no app a versão final (Princípio XII)
