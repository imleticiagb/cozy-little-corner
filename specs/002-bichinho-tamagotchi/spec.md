# Feature Specification: Bichinho estilo tamagotchi, quarto em pixel art e desenhos de referência

**Feature Branch**: `002-bichinho-tamagotchi`

**Created**: 2026-12-07

**Status**: Draft

**Input**: User description: "atualize as specs conforme a constitution e o histórico de conversas"
(constituição v1.3.0, com as decisões de 2026-12-07: bichinho estilo tamagotchi animado pela
folha de sprites do gato de Elthen; quarto em pixel art que troca entre dia e noite pelo relógio
do celular; móveis, decoração e plantas dos packs ToffeeCraft, shubibubi e Kelano Studio; os
quatro desenhos de referência dentro do app; nada de itálico em fonte serifada; nenhum dos
sinais de "cara de IA" do mockup).

Esta especificação é uma emenda à `specs/001-diario-jaque-app/spec.md`: tudo o que não está
aqui continua valendo como lá. A seção "Relação com a especificação 001" lista o que é
substituído.

## Clarifications

### Session 2026-12-07

- Q: Quando o quarto e o gatinho não cabem juntos na telinha no tamanho mínimo, qual regra
  cede? (substituída em 2026-12-08, ver abaixo) → A: Mesmo pixel na cena toda, no maior tamanho inteiro que couber (2× ou 3×); o mínimo
  de 4× da constituição dá lugar a essa regra (requer emenda da constituição).
- Q: O que acontece com a coleção de bichinhos liberados a cada 150 XP? → A: Coleção de 13
  bichinhos em pixel art: o gato da Elthen como primeiro, os 4 da ToffeeCraft (2 gatos, coelho,
  golden retriever) e os 8 do pacote "bichinhos_sprites" (hamster, ouriço, tartaruga, axolote,
  patinho, sapo, cobra, peixinho), cada um usando só as animações da própria folha. Os 10
  bichinhos desenhados a lápis da versão anterior saem; o progresso e os nomes dados são
  preservados. Os sprites do pacote foram gerados por IA a pedido da autora.
- Q: O que acontece com o guarda-roupa e com as roupas já vestidas? → A: O guarda-roupa sai;
  cada nível passa a liberar um item de decoração ou brinquedo dos packs, e as roupas já
  ganhas viram itens equivalentes do quarto, sem perder nível nem XP.

### Session 2026-12-08

- Q: O gatinho cinza ficou pequeno demais com o quarto inteiro a 2×; como aumentar? → A: Câmera
  que segue o bichinho: a telinha da Casinha mostra um pedaço do quarto ampliado 4× e desliza
  acompanhando o bichinho; o quarto inteiro aparece na tela Decorar.
- Q: A tigela ficou maior que o gatinho; como acertar? → A: Bichinhos e objetos ficam
  proporcionais ao gato cinza (12 px de altura). Folhas desenhadas em outra escala (ToffeeCraft
  e os 8 bichinhos de IA) entram reduzidas por um fator próprio; cada pixel da folha continua
  um bloco duro, só que menor. A tigela passa a ser a pequena do pacote.
- Q: A casca de ovo em volta da telinha deve ficar? → A: Não; a telinha aparece sozinha, com
  borda fina.
- Q: Onde entram os desenhos de referência? → A: Também numa tela de carregamento ao abrir o
  app (um dos quatro, sorteado), além dos lugares de FR-130.
- Q: Como ver as listas do Diário? → A: Como to-do: o cartão da lista mostra os itens com
  caixa de marcar, e marcar ali conta como concluir o item.
- Q: Os bichinhos podem ser maiores? → A: Sim, todos 1,25× (gato cinza com 15 px), mantendo a
  proporção entre eles; tigela e brinquedo acompanham.
- Q: Qual o nome do app? → A: "cozy little corner" (só o nome exibido; o pacote continua o mesmo
  para não perder os dados).
- Q: E o ícone? → A: Os desenhos de referência, trocando pelo relógio como o quarto: perfil com
  galhadas das 06:00 às 17:59 e a figura abraçando a lua das 18:00 às 05:59.
- Q: A noite quase não aparecia no recorte da câmera; o que fazer? → A: O próprio quarto de
  noite foi escurecido e azulado, menos a janela e a luz da lua no chão. Bichinhos e itens dos
  packs seguem sem recoloração.

### Session 2026-12-09

- Q: O que muda na aparência da Casinha e do Início? → A: As ações de cuidado ficam num menu
  "Cuidar de {nome}" (os quatro botões ocupavam meia tela). A prévia do bichinho no Início e os
  desenhos de referência ganham cantos arredondados, sem moldura (o esfumado fica só na cena
  noturna). A prateleira e as velas passam a ser de parede; itens guardados fora da sua área
  voltam para a posição inicial. A telinha da Casinha deixa o bichinho perto do pé da janela,
  para aparecer também o pé da parede com quadros e prateleiras.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Cuidar do bichinho no aparelho de tamagotchi (Priority: P1)

A pessoa abre a Casinha e vê um aparelho em forma de ovo, desenhado a lápis, com uma telinha. Na
telinha, o gatinho em pixel art vive num quartinho: fica parado respirando, se lambe, anda de um
lado para o outro. Ao redor do aparelho estão as ações de cuidado e, abaixo, as necessidades do
bichinho em texto e número. Cada ação faz o gatinho reagir com uma animação própria.

**Why this priority**: é o coração lúdico do app e a mudança mais visível pedida; sem ela a
Casinha continua com a ilustração parada da versão anterior.

**Independent Test**: abrir a Casinha, observar o bichinho parado por 10 s, tocar em cada uma
das quatro ações e conferir a animação, a mudança do indicador e o XP; repetir com "remover
animações" ligado no sistema.

**Acceptance Scenarios**:

1. **Given** a Casinha aberta, **When** nenhuma ação é tocada, **Then** o gatinho aparece na
   telinha em animação de "parado", com o pixel nítido (sem borrão) e do mesmo tamanho que o
   pixel do quarto.
2. **Given** Fome em 60, **When** a pessoa toca "Alimentar", **Then** uma tigela com comida
   aparece no chão do quarto, o gatinho anda até ela e depois se lambe uma vez, e Fome sobe para
   85, mostrado em texto e número.
3. **Given** a Casinha aberta, **When** a pessoa toca "Brincar", **Then** um brinquedo aparece,
   o gatinho dá patadas nele e um pulo, uma única vez, e Humor sobe 20.
4. **Given** a Casinha aberta, **When** a pessoa toca "Colocar para dormir", **Then** o gatinho
   vai até a cama do quarto e fica na animação de dormir até a pessoa tocar outra ação ou sair
   da Casinha, e Descanso sobe 30.
5. **Given** a Casinha aberta, **When** a pessoa toca "Fazer carinho", **Then** o gatinho se
   lambe uma vez, Carinho sobe 20 e Humor sobe 5.
6. **Given** "remover animações" ligado no sistema, **When** a pessoa abre a Casinha e toca
   qualquer ação, **Then** o gatinho aparece num quadro parado que representa o estado atual
   (por exemplo, dormindo depois de "Colocar para dormir") e os indicadores mudam normalmente.
7. **Given** Fome em 50, **When** a Casinha é exibida, **Then** o gatinho não aparece assustado
   nem triste; o app mostra apenas um convite gentil em texto, como "Que tal um lanchinho?".
8. **Given** uma ação tocada duas vezes em menos de 30 min, **When** a segunda termina, **Then**
   o indicador sobe nas duas vezes, mas só a primeira concede XP, como na especificação 001.

---

### User Story 2 - Quarto que acompanha o dia e a noite (Priority: P1)

O quartinho do gatinho tem uma janela. Das 6h às 17h59 é dia: céu azul com nuvens. Das 18h às
5h59 é noite: lua e estrelas. O app segue o relógio do celular, mesmo se ficar aberto na hora da
troca.

**Why this priority**: é o cenário de todas as cenas do bichinho; sem ele a telinha fica vazia.

**Independent Test**: com o relógio do aparelho em 17:59, abrir a Casinha, esperar virar 18:00
com o app aberto e conferir a troca; repetir em 05:59 → 06:00.

**Acceptance Scenarios**:

1. **Given** o relógio do celular marca 06:00, **When** a Casinha é aberta, **Then** o quarto de
   dia aparece.
2. **Given** o relógio marca 17:59, **When** a Casinha é aberta, **Then** o quarto de dia aparece.
3. **Given** o relógio marca 18:00, **When** a Casinha é aberta, **Then** o quarto de noite
   aparece.
4. **Given** o relógio marca 05:59, **When** a Casinha é aberta, **Then** o quarto de noite
   aparece.
5. **Given** a Casinha aberta às 17:59:50, **When** o relógio passa para 18:00, **Then** o quarto
   troca para a noite em até 1 minuto, com um esmaecimento de 300 ms, sem reabrir a tela.
6. **Given** "remover animações" ligado, **When** acontece a troca de dia para noite, **Then** o
   quarto troca de uma vez, sem esmaecimento.
7. **Given** a tela inicial, **When** o cartão do bichinho é exibido, **Then** ele mostra o
   gatinho no mesmo quarto (dia ou noite) que a Casinha mostraria naquele horário.

---

### User Story 3 - Decorar o quarto com móveis e plantinhas (Priority: P2)

Conforme ganha XP, a pessoa libera móveis, objetos e plantinhas em pixel art e os coloca no
quarto do gatinho, onde ficam mesmo depois de fechar o app.

**Why this priority**: é a recompensa de longo prazo; depende do XP e do quarto (US2).

**Independent Test**: com XP suficiente, abrir a decoração, colocar uma planta e um quadro no
quarto, mover um deles, tirar o outro, reabrir o app e conferir.

**Acceptance Scenarios**:

1. **Given** primeiro uso, **When** a pessoa abre a decoração, **Then** vê os itens iniciais
   liberados e os demais com o XP necessário escrito em texto.
2. **Given** uma planta liberada, **When** a pessoa a coloca num ponto do chão do quarto, **Then**
   ela aparece ali, no mesmo tamanho de pixel do quarto, e continua lá após reabrir o app.
3. **Given** um item no quarto, **When** a pessoa o arrasta para outro ponto, **Then** ele fica no
   novo ponto, sem sair dos limites do quarto.
4. **Given** um item no quarto, **When** a pessoa o retira, **Then** ele volta para a lista de
   itens liberados e pode ser colocado de novo.
5. **Given** itens colocados, **When** o quarto troca de dia para noite, **Then** os itens
   continuam nos mesmos lugares.
6. **Given** a decoração da versão anterior já tinha itens liberados e posicionados, **When** o
   app é atualizado, **Then** nenhum item liberado é perdido (cada um passa a ser o item
   equivalente dos packs) e o XP continua o mesmo.

---

### User Story 4 - Desenhos de referência e tipografia sem itálico (Priority: P2)

Os quatro desenhos em grafite e pastel aparecem nos momentos de destaque do app, e nenhum texto
em fonte serifada fica em itálico. O app também perde os sinais de "cara de IA" do mockup.

**Why this priority**: muda a atmosfera do app inteiro, mas não bloqueia nenhuma função.

**Independent Test**: abrir o app pela primeira vez, abrir o diário e as séries vazios, abrir
Configurações e conferir onde cada desenho aparece; percorrer todas as telas procurando itálico
e os sinais proibidos.

**Acceptance Scenarios**:

1. **Given** o app aberto pela primeira vez, **When** a tela de boas-vindas aparece, **Then** ela
   mostra o desenho do rosto élfico de gola alta, o nome do app e um único botão para começar,
   e não volta a aparecer depois.
2. **Given** uma lista vazia (diário, séries, refeições ou filtro sem resultado), **When** o estado
   vazio aparece, **Then** ele mostra o desenho da figura abraçando a lua, com a frase curta do
   estado vazio.
3. **Given** a tela do diário, **When** ela é exibida, **Then** o cabeçalho mostra o desenho do
   perfil com galhadas, com borda esfumada.
4. **Given** a área Séries, **When** ela é exibida, **Then** o cabeçalho mostra o desenho do cabelo
   coral, com borda esfumada, e nenhum outro elemento coral fica visível em repouso na mesma
   tela.
5. **Given** qualquer tela, **When** ela é exibida, **Then** nenhum texto em fonte serifada está
   em itálico.
6. **Given** qualquer tela, **When** ela é exibida, **Then** não há ✦ nem ♡ junto de títulos ou
   frases, nenhuma saudação genérica ("olá", "que bom te ver aqui"), nenhum botão flutuante "+"
   circular e nenhuma grade uniforme de cartões com foto e ícone por cima.
7. **Given** o leitor de tela ligado, **When** passa por um desenho de referência, **Then** o
   desenho é ignorado como decorativo.

---

### User Story 5 - Créditos das artes (Priority: P3)

A pessoa encontra, em Configurações, quem fez cada arte do app e de onde veio.

**Why this priority**: os packs pedem crédito como gentileza e a constituição exige registro de
origem; é pequeno e não bloqueia nada.

**Independent Test**: abrir Configurações → Créditos e conferir os nomes e links.

**Acceptance Scenarios**:

1. **Given** Configurações aberta, **When** a pessoa toca em "Créditos das artes", **Then** vê
   Elthen's Pixel Art Shop, ToffeeCraft, shubibubi e Kelano Studio com o nome de cada pack e o
   endereço da página.
2. **Given** a tela de créditos, **When** a pessoa lê sobre os desenhos de referência, **Then** o
   texto informa que a origem é desconhecida.
3. **Given** o aparelho offline, **When** a tela de créditos é aberta, **Then** ela aparece inteira,
   sem tentar carregar nada da internet.

---

### Edge Cases

- **Troca de horário exatamente na virada**: 05:59:59 é noite e 06:00:00 é dia; 17:59:59 é dia
  e 18:00:00 é noite.
- **Mudança de fuso ou de hora do aparelho** com o app aberto: o quarto passa a seguir a nova
  hora local em até 1 minuto.
- **Relógio atrasado ou adiantado**: o quarto segue o relógio do aparelho, sem tentar corrigi-lo.
- **Bichinho dormindo e a pessoa sai da Casinha**: ao voltar, o gatinho está parado e acordado;
  o efeito em Descanso já foi aplicado.
- **Ação tocada durante outra animação**: a animação em curso é interrompida e a nova começa; o
  indicador da nova ação muda normalmente.
- **Tela da Casinha fora da vista** (app em segundo plano ou outra aba): a animação para e volta
  ao abrir de novo.
- **Telas estreitas ou muito largas**: o quarto inteiro cabe na largura disponível, ampliado por
  um número inteiro de vezes; sobra de espaço vira margem de papel, nunca esticamento.
- **Item de decoração arrastado para fora do quarto**: fica no ponto válido mais próximo.
- **Itens de parede e de chão**: item de parede (quadro, floreira, planta pendurada, macramê)
  fica só na faixa da parede; item de chão fica só no chão e pode ficar em cima da cama. O
  gatinho anda pelo chão sem colidir com os itens.
- **Texto grande**: os rótulos das ações e os indicadores crescem com a fonte do sistema e
  continuam alcançáveis por rolagem; o quarto não diminui abaixo da escala 2×.
- **Leitor de tela na Casinha**: anuncia o nome do bichinho, o que ele está fazendo ("dormindo",
  "parado") e cada indicador com valor.

## Requirements *(mandatory)*

### Functional Requirements

#### Aparelho e telinha

- **FR-100**: A Casinha MUST mostrar o bichinho dentro de um aparelho em forma de ovo desenhado a
  lápis, com uma telinha; as ações de cuidado ficam ao redor do aparelho e as necessidades fora
  da telinha.
- **FR-101**: O aparelho MUST seguir as cores, o traço e a textura de papel do Sistema de Design;
  ele MUST NOT ter aparência de plástico colorido nem botões amarelos.
- **FR-102**: O cenário da telinha MUST ser o quarto de dia das 06:00 às 17:59 e o quarto de noite
  das 18:00 às 05:59, pelo relógio local do aparelho.
- **FR-103**: Com a Casinha ou a tela inicial abertas, o quarto MUST trocar sozinho em até 1
  minuto depois da virada de horário, com esmaecimento de 300 ms, ou de uma vez com redução de
  movimento.
- **FR-104**: Toda a pixel art de uma cena (quarto, bichinho, tigela, brinquedos, decoração) MUST
  ser exibida com o mesmo tamanho de pixel na tela, ampliada por um número inteiro de vezes e sem
  borrão.
- **FR-105**: Na Casinha, a telinha MUST mostrar uma janela do quarto ampliada 4× que acompanha
  o bichinho (câmera), sempre dentro dos limites do quarto e sem esticar nem borrar; na tela
  Decorar e no cartão da Início, o quarto (ou o recorte do cartão) aparece na maior escala
  inteira que cabe, com mínimo de 2×.
- **FR-106**: Dentro de cada cena, o bichinho, a tigela, os brinquedos e a decoração MUST usar a
  mesma escala do quarto. Na Casinha a escala é 4× (um quadro de 32 px fica com 128 dp); a
  janela da câmera tem a largura útil da telinha dividida por 4, até o quarto inteiro.

#### Bichinho e animações

- **FR-110**: O primeiro bichinho, disponível desde o início, MUST ser o gato da folha "2D Pixel
  Art Cat Sprites" (Elthen). Todo bichinho MUST ser exibido sem redesenho nem recoloração,
  animado quadro a quadro a 8 quadros por segundo.
- **FR-111**: Para o gato da Elthen, cada estado e ação MUST usar uma animação da folha, conforme
  a tabela (os demais bichinhos seguem FR-119b):

  | Situação | Animação |
  |---|---|
  | Parado (padrão) | parado; de vez em quando lambendo-se ou andando pelo chão |
  | Alimentar | tigela aparece; andando até ela; lambendo-se uma vez |
  | Fazer carinho | lambendo-se uma vez |
  | Brincar | brinquedo aparece; patinha; pulo uma vez |
  | Colocar para dormir | andando até a cama; dormindo, até outra ação ou sair da Casinha |
  | Subir de nível ou liberar item | pulo uma vez |

- **FR-112**: Nenhuma animação assustada, chorosa ou triste MUST ser usada, em nenhum bichinho
  (por exemplo, "assustado" do gato da Elthen e a linha de choro dos gatos da ToffeeCraft).
- **FR-113**: Necessidades baixas MUST gerar apenas um convite gentil em texto, sem animação
  triste, assustada ou de dor.
- **FR-114**: A tigela, a comida e os brinquedos que aparecem nas ações MUST vir do pack da
  ToffeeCraft; a cama MUST ser a do próprio quarto.
- **FR-115**: A animação MUST parar quando a Casinha não estiver visível e recomeçar ao voltar.
- **FR-116**: Com redução de movimento, o bichinho MUST ser mostrado num quadro parado que
  represente o estado atual (parado, dormindo).
- **FR-117**: O leitor de tela MUST anunciar o nome do bichinho, o que ele está fazendo e cada
  necessidade com seu valor; cada ação MUST ter rótulo em texto.
- **FR-118**: O cartão do bichinho na tela inicial MUST mostrar o gatinho em animação de parado
  num recorte do quarto do horário atual, com nome, nível e XP como na especificação 001.
- **FR-119**: A coleção MUST ter 13 bichinhos em pixel art: o gato da Elthen; os 2 gatos, o
  coelho e o golden retriever da ToffeeCraft; e o hamster, o ouriço, a tartaruga, o axolote, o
  patinho, o sapo, a cobra e o peixinho do pacote "bichinhos_sprites". O bichinho n (n = 2..13)
  MUST ser desbloqueado ao atingir 150 × (n − 1) XP (150 a 1800 XP), com a mensagem gentil
  única da especificação 001; a pessoa MUST poder escolher o bichinho ativo e renomear qualquer
  um (até 24 caracteres). A ordem dos bichinhos 2 a 13 é definida no planejamento.
- **FR-119a**: Os 10 bichinhos desenhados a lápis da versão anterior MUST sair da coleção. Na
  atualização, a quantidade de bichinhos desbloqueados MUST continuar a mesma (o XP não muda),
  o bichinho ativo e os nomes dados MUST passar para o bichinho de mesma posição na nova
  coleção, e nenhum XP MUST ser perdido.
- **FR-119b**: Cada bichinho MUST usar só as animações da própria folha. Quando falta a
  animação pedida, MUST valer esta ordem de substituição: a animação de "feliz", depois a de
  "parado", depois um quadro parado; "Colocar para dormir" usa "dormindo" se existir e, se não,
  o bichinho fica parado ao lado da cama. Para os 8 bichinhos do pacote "bichinhos_sprites":

  | Situação | Animação |
  |---|---|
  | Parado (padrão) | parado; de vez em quando andando (nadando, pulando ou rastejando) |
  | Alimentar | tigela aparece; andando até ela; feliz uma vez |
  | Fazer carinho | feliz uma vez |
  | Brincar | brinquedo aparece; feliz uma vez |
  | Colocar para dormir | andando até a cama; dormindo, até outra ação ou sair da Casinha |
  | Subir de nível ou liberar item | feliz uma vez |

#### Decoração

- **FR-120**: Os itens de decoração MUST vir dos packs Cozy Interior (shubibubi), Cozy
  Houseplants (Kelano Studio) e Pet Mobile (ToffeeCraft), sem recoloração; nenhum item gerado por
  IA ou desenhado à parte MUST ser misturado a eles.
- **FR-121**: O catálogo de decoração MUST ter pelo menos 12 itens, com 4 iniciais e um novo a cada
  200 XP acumulados, como na especificação 001; itens bloqueados MUST mostrar o XP necessário em
  texto.
- **FR-122**: A pessoa MUST poder colocar, mover e retirar itens liberados no quarto; as posições
  MUST persistir e valer para os dois quartos (dia e noite). Cada item tem uma área (chão ou
  parede) e MUST ser colocado só nela.
- **FR-123**: Na atualização, cada item de decoração da versão anterior MUST ser trocado por um
  item equivalente dos packs, mantendo o estado liberado e, quando houver, a posição; nenhum item
  liberado MUST ser perdido.
- **FR-124**: O guarda-roupa MUST sair do app. Em seu lugar, MUST haver 12 itens de decoração ou
  brinquedos dos packs liberados por nível, no mesmo ritmo da especificação 001 (2 no nível 1 e
  um novo a cada nível do 2 ao 11), além dos itens de FR-121; itens bloqueados MUST mostrar em
  texto o nível necessário.
- **FR-124a**: Na atualização, cada roupa da versão anterior MUST ser trocada pelo item de quarto
  equivalente, já liberado se a roupa estava liberada; as roupas vestidas MUST ser retiradas
  sem aviso de perda, e o nível e o XP MUST continuar os mesmos.

#### Desenhos de referência, tipografia e estética

- **FR-130**: Os quatro desenhos de referência MUST aparecer nos lugares abaixo, com borda
  esfumada, sem recoloração nem filtro, e ignorados pelo leitor de tela:

  | Desenho | Lugar |
  |---|---|
  | Rosto élfico de gola alta | tela de boas-vindas no primeiro uso |
  | Perfil com galhadas | cabeçalho do Diário |
  | Cabelo coral | cabeçalho da área Séries |
  | Figura abraçando a lua | estados vazios de todas as listas |

- **FR-131**: A tela de boas-vindas MUST aparecer só no primeiro uso, com o desenho, o nome do app
  e um único botão para começar; ela MUST NOT ter saudação genérica nem ícones decorativos.
- **FR-132**: Nenhum texto em fonte serifada MUST ser exibido em itálico, e a versão itálica da
  fonte serifada MUST NOT ser incluída no app.
- **FR-133**: Nenhuma tela MUST ter: ✦ ou ♡ junto de títulos ou frases; saudações genéricas;
  botão flutuante "+" circular; grade uniforme de cartões com foto e ícone por cima; todos os
  blocos como cartões translúcidos de cantos iguais; fotos de pessoas reais como decoração.
- **FR-134**: A pixel art MUST aparecer só no espaço do bichinho (telinha da Casinha, cartão da
  tela inicial, coleção de bichinhos e catálogo de decoração); o restante do app continua em grafite e papel.

#### Créditos

- **FR-140**: Configurações MUST ter uma tela "Créditos das artes" com o autor, o nome do pack e o
  endereço de cada arte externa, a nota de origem desconhecida dos desenhos de referência e a
  nota de que os quartos e os 8 bichinhos do pacote "bichinhos_sprites" foram gerados por IA,
  disponível offline e sem abrir links automaticamente.

### Relação com a especificação 001

| Requisito da 001 | Situação |
|---|---|
| FR-004 (cartão do bichinho) | ilustração passa a ser o sprite no quarto (FR-118) |
| FR-060 (ilustração da Casinha) | substituído por FR-100 a FR-105 e FR-110 |
| FR-061, FR-061a, FR-063 a FR-066, FR-073 | sem mudança |
| FR-062 (ações e efeitos) | efeitos numéricos mantidos; feedback passa a ser a animação de FR-111 |
| FR-067, FR-068 (coleção de 10 bichinhos) | substituídos por FR-119 a FR-119b (13 bichinhos em pixel art) |
| FR-069, FR-070 (guarda-roupa) | substituídos por FR-124 e FR-124a (recompensas por nível viram itens do quarto) |
| FR-071, FR-072 (decoração) | substituídos por FR-120 a FR-123 |
| US5, cenários 1, 2 e 7 | substituídos pela US1 desta especificação |
| US8 | cenários 1 e 2 (guarda-roupa) removidos; 3 e 4 substituídos pela US3 |

### Key Entities *(include if feature involves data)*

- **Quarto**: versão (dia ou noite) derivada da hora local; não é guardado.
- **Bichinho**: espécie, folha de sprites, animações disponíveis, XP de desbloqueio, posição
  na coleção, nome dado pela pessoa, ativo ou não.
- **Estado de animação do bichinho**: o que ele está fazendo agora (parado, comendo, brincando,
  dormindo, celebrando); não é guardado entre aberturas do app.
- **Item de decoração**: nome, pack de origem, XP ou nível necessário, colocado ou não, posição no quarto
  (relativa ao quarto, igual para dia e noite).
- **Equivalência de decoração**: para cada item de decoração e cada roupa da versão anterior, o
  item dos packs que o substitui.
- **Boas-vindas vista**: marca se a tela de boas-vindas já foi mostrada.
- **Crédito de arte**: autor, nome do pack ou obra, endereço (quando houver), licença resumida,
  nota de origem (desconhecida, gerada por IA a pedido da autora).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-100**: Nos quatro horários-limite (05:59, 06:00, 17:59, 18:00), o quarto correto aparece
  em 100% das verificações, e com o app aberto a troca acontece em até 1 minuto.
- **SC-101**: Cada uma das quatro ações de cuidado mostra sua animação e muda o indicador em
  menos de 1 s depois do toque.
- **SC-102**: Em 100% das capturas da Casinha, o tamanho do pixel é igual no quarto, no
  bichinho e na decoração, e nenhuma borda de pixel aparece borrada.
- **SC-103**: Depois da atualização, 100% dos itens de decoração e roupas liberados (como itens
  do quarto), dos bichinhos desbloqueados, do nível e do XP da versão anterior continuam
  disponíveis.
- **SC-104**: Uma revisão de todas as telas encontra 0 textos serifados em itálico e 0 sinais da
  lista de FR-133.
- **SC-105**: Com redução de movimento, 0 animações em loop ficam rodando em qualquer tela.
- **SC-106**: A pessoa coloca um item de decoração no quarto em no máximo 3 toques a partir da
  Casinha.
- **SC-107**: Todos os critérios de acessibilidade da especificação 001 (contraste, alvos de
  48 dp, fonte grande, leitor de tela) continuam passando em 100% das telas novas.
- **SC-108**: Cada um dos 13 bichinhos mostra uma reação para cada uma das quatro ações, e 0
  animações tristes, chorosas ou assustadas aparecem em qualquer bichinho.

## Assumptions

- A pessoa usa o app sozinha, num celular em retrato, como na especificação 001.
- "Dia" e "noite" seguem só o relógio do aparelho, sem considerar nascer ou pôr do sol.
- Os valores de XP, limites diários, efeitos das ações e decaimento das necessidades da
  especificação 001 não mudam.
- O pack da ToffeeCraft no projeto é a versão grátis, sem os 20 cenários; os quartos de dia e de
  noite substituem esses cenários.
- O catálogo de decoração usa os itens que existem nas versões grátis dos packs, somando 24
  itens (12 por XP e 12 por nível); se faltarem itens distintos, as plantas da Kelano completam
  a lista.
- A tela de boas-vindas não pede nenhum dado; ela só apresenta o app.
- As frases dos convites gentis e dos estados vazios são definidas no planejamento, em
  português do Brasil e sem culpa ou pressão.
- A constituição (Princípio XVI e "Tela do bichinho") ainda pede escala mínima de 4×, folhas de
  sprites no mesmo formato da do gato para novos bichinhos e nenhuma arte de IA além dos dois
  quartos; ela foi emendada para FR-105, FR-106, FR-119 e FR-119b (v1.4.0 e v1.4.1).
- Os 8 sprites do pacote "bichinhos_sprites" (32×32 px por quadro; linhas parado, andando,
  dormindo e feliz) entram em `art/` com o registro de origem em `art/README.md`.
- O APK é só para uso pessoal (constituição, Princípio XIV), então a tela de créditos não
  precisa de licenças completas, só autor, pack e endereço.
