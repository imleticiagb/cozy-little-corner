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

### `backgrounds/` (cenário da telinha, Princípio XVI)

| Arquivo | Uso |
|---|---|
| `quarto-dia.png` | das 06:00 às 17:59 (céu azul com nuvens) |
| `quarto-noite.png` | das 18:00 às 05:59 (lua e estrelas na janela) |

- **Origem:** pixel art de 144 × 256 px e 22 cores, feita pelo Claude a pedido da autora do
  projeto (2026-12-07). Não foi verificado se algum trecho reaproveita peças dos packs abaixo.
- **Ajuste de 2026-12-08:** `quarto-noite.png` foi escurecido (cada cor × 0,58 / 0,62 / 0,82 em
  R/G/B, ficando azulada) para a noite aparecer no recorte da câmera da Casinha. A janela, as
  estrelas, a lua e a mancha de luz da lua no chão ficaram como estavam; agora são 32 cores.
- **Permissão:** de uso livre pela autora; ainda assim o repositório segue privado pelos packs.
- **Exceção registrada:** junto com `sprites/bichinhos/`, é a única arte gerada por IA
  permitida no espaço do bichinho (constituição v1.4.0).

### `sprites/bichinhos/` (8 bichinhos da coleção, Princípio XVI)

| Arquivo | Bichinho |
|---|---|
| `hamster.png` | Hamster |
| `ourico.png` | Ouriço |
| `tartaruga.png` | Tartaruga |
| `axolote.png` | Axolote |
| `patinho.png` | Patinho |
| `sapo.png` | Sapo |
| `cobra.png` | Cobra |
| `peixinho.png` | Peixinho |

- **Formato:** 256 × 128 px, quadros de 32 × 32 px, fundo transparente, 4 linhas: parado (4),
  andando/nadando/pulando/rastejando (6), dormindo (4) e feliz (4). Detalhes em
  `animacoes.json` e `LEIA-ME.md`, que vieram com o pacote.
- **Origem:** gerados por IA a pedido da autora do projeto (pacote `bichinhos_sprites.zip`,
  2026-12-08). As prévias em GIF e a folha de prévia do pacote não foram trazidas.
- **Permissão:** de uso livre pela autora; aparecem na tela de créditos como gerados por IA.
- **Uso:** sem redesenho nem recoloração; o coração e o brilho da linha "feliz" fazem parte do
  sprite e não contam como ♡/✦ de texto (constituição, Princípio XV).

### `packs/` (espaço do bichinho, Princípio XVI)

Versões grátis, baixadas em 2026-12-07. Licenças copiadas das páginas do itch.io nessa data.
Todos proíbem redistribuir os arquivos; por isso o repositório não pode ser público
(Princípio XIV). O envio particular do APK à amiga está registrado no fim deste arquivo.

| Pasta | Pack | Autor e fonte | Licença (versão grátis) |
|---|---|---|---|
| `toffeecraft-pet-mobile/` | Pet Mobile Pixel Asset Pack: cama, tigelas, brinquedos, arranhador, casinha, gatos, cachorro, coelho | ToffeeCraft, https://toffeecraft.itch.io/pet-virtual-mobile-pixel-asset | Uso pessoal; pode editar; não redistribuir nem revender |
| `shubibubi-cozy-interior/` | Cozy Interior Asset Pack (mesa, cadeira, papéis de parede, piso, tapete, prateleira, planta, TV, vela, quadro, pôsteres) | shubibubi, https://shubibubi.itch.io/cozy-interior | Só projetos não comerciais; pode modificar; não redistribuir nem revender; crédito apreciado |
| `kelano-cozy-houseplants/` | Cozy Houseplants: 30 plantas em 32, 64 e 128 px e paleta de 16 cores | Kelano Studio, https://kelano-studio.itch.io/cozy-houseplants | Uso pessoal e comercial; crédito apreciado, não exigido; não revender nem redistribuir como pack |

- A versão grátis da ToffeeCraft não traz os 20 cenários de quarto; eles vêm só no pack pago.
- Os gatos, o cachorro e o coelho da ToffeeCraft não substituem o gato da Elthen como bichinho
  sem uma mudança na spec.
- A folha "cozy furniture" gerada pelo ChatGPT **não** está aqui de propósito: é só ideia de
  clima (Princípio VII).

### `reference/*.jpg` (quatro desenhos de referência)

| Arquivo | Desenho |
|---|---|
| `ref-elfo-gola-alta.jpg` | rosto élfico de gola alta escura, mancha azul no rosto |
| `ref-perfil-galhadas.jpg` | perfil de olhos fechados com galhadas e trança |
| `ref-cabelo-coral.jpg` | cabelo coral longo, mão no rosto, orelha pontuda |
| `ref-abraco-lua.jpg` | figura abraçando a lua sobre fundo escuro |

- **Origem:** gerados por IA, segundo a autora (declaração de 2026-12-09). Busca reversa em
  2026-12-07: o Google Lens encontrou `ref-elfo-gola-alta.jpg` no Duitang como avatar, com
  crédito "ins: conyang_316". A busca no perfil de @conyang_316 (portfólio e Instagram) não
  encontrou nenhum dos quatro desenhos, e o estilo dela é diferente; os sinais (mesmo formato
  960 × 960, textura uniforme, anatomia que se desfaz) batem com a declaração da autora.
- **Restrição:** uso pessoal. O APK e o repositório MUST NOT ser distribuídos publicamente
  (Princípio XIV).

### Envio particular à amiga (decisão da autora, 2026-12-09)

A constituição v1.7.0 permite enviar o APK, em particular e sem custo, a uma única amiga da
autora, para as duas usarem a amizade (spec 004). A autora decidiu que isso cabe:

- nas licenças **não comerciais** da shubibubi e da Kelano Studio (nenhuma venda, nenhum uso
  comercial, os arquivos não são redistribuídos como pack, só dentro do app);
- na licença da Elthen (permite uso comercial e não comercial);
- nos desenhos de referência, gerados por IA segundo a autora.

**Ressalva assumida pela autora:** a versão grátis da ToffeeCraft diz "uso pessoal; não
redistribuir". Enviar o APK à amiga é um uso além do pessoal estrito; a autora registrou que
assume essa ressalva. Qualquer outra pessoa além da amiga exige uma nova emenda da constituição
(e, para a ToffeeCraft, a licença paga ou trocar esses itens).
