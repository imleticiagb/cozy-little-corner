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

## Arte externa (Princípio XIII)

Arte que não foi gerada por `build_art.py`. Origem, autoria e permissão registradas antes de
entrar no APK.

### `sprites/cat-sprite-sheet.png`

- **Obra:** "2D Pixel Art Cat Sprites", de Elthen's Pixel Art Shop.
- **Fonte:** https://elthen.itch.io/2d-pixel-art-cat-sprites (arquivo original
  `Cat Sprite Sheet.png`, 256 × 320 px).
- **Licença:** a página permite uso em projetos comerciais e não comerciais e pede, sem exigir,
  uma gorjeta ou um comentário. O post de licença do autor no Patreon
  (https://www.patreon.com/posts/licensing-27430241) não foi lido.
- **Formato:** quadros de 32 × 32 px, 10 linhas: parado ×2, lambendo-se ×2, andando ×2,
  dormindo, patinha, pulo, assustado.
- **Uso:** sem redesenho nem recoloração (Princípio XVI).

### `reference/*.jpg` (quatro desenhos de referência)

| Arquivo | Desenho |
|---|---|
| `ref-elfo-gola-alta.jpg` | rosto élfico de gola alta escura, mancha azul no rosto |
| `ref-perfil-galhadas.jpg` | perfil de olhos fechados com galhadas e trança |
| `ref-cabelo-coral.jpg` | cabelo coral longo, mão no rosto, orelha pontuda |
| `ref-abraco-lua.jpg` | figura abraçando a lua sobre fundo escuro |

- **Origem: desconhecida.** Busca reversa em 2026-12-07: o Google Lens encontrou
  `ref-elfo-gola-alta.jpg` no Duitang como avatar, com crédito "ins: conyang_316". A busca no
  perfil de @conyang_316 (portfólio e Instagram) não encontrou nenhum dos quatro desenhos, e o
  estilo dela é diferente. Há sinais de que possam ter sido gerados por IA (mesmo formato
  960 × 960, textura uniforme, anatomia que se desfaz).
- **Permissão:** nenhuma confirmada.
- **Restrição:** só uso pessoal. Enquanto estes arquivos estiverem no APK ou no repositório, o
  APK e o repositório MUST NOT ser distribuídos publicamente (Princípio XIV).
