<!--
Sync Impact Report
- Version change: 1.6.1 → 1.7.0 (MINOR: nova seção "Conta e amizades" e expansão material dos
  Princípios V e XIV para a spec 004)
- Modified principles:
  - III. Experiência Android Offline-First: login e nuvem nunca são exigidos
  - V. Privacidade Local por Padrão: sincronização opcional com o Firebase na conta da pessoa;
    diário e medicamentos nunca saem do aparelho
  - XIV. Entrega via APK Instalável: envio particular a uma única amiga da autora
- Added sections: "Conta e amizades" em Restrições Técnicas e de Produto
- Modified sections: "Rede" (Firebase Auth e Firestore), "Desenhos de referência" (origem
  declarada pela autora: gerados por IA), "Módulos de produto"
- Removed sections: nenhuma
- Templates: nenhum template alterado (lidos em tempo de execução)
- Follow-up TODOs: atualizar `art/README.md` (origem dos desenhos e decisão de licenças) e a
  spec 001 FR-000f (backup na nuvem) dentro da spec 004
-->

# Diário Jaque Constitution

Diário Jaque é um aplicativo Android de organização pessoal, autocuidado, diário e gamificação
com bichinhos virtuais, entregue como APK offline-first em Kotlin e Jetpack Compose. Esta
constituição define as regras não negociáveis que guiam todas as etapas de especificação,
planejamento, implementação e entrega.

## Core Principles

### I. Desenvolvimento Orientado a Requisitos

- Toda funcionalidade MUST estar vinculada a um requisito identificável (ex.: `FR-###`) registrado
  em uma especificação do Spec Kit.
- Todo requisito MUST possuir critérios de aceitação verificáveis (cenários Dado/Quando/Então ou
  métricas mensuráveis).
- Código sem requisito correspondente MUST NOT ser incorporado; se surgir uma necessidade nova,
  a especificação MUST ser atualizada antes da implementação.

**Justificativa**: rastreabilidade entre requisito, código e teste permite validar objetivamente
o que foi entregue.

### II. Arquitetura Modular e Qualidade de Código

- O código MUST separar, em camadas ou módulos distintos: interface (UI), lógica de negócio
  (domínio/casos de uso), persistência de dados e regras de gamificação.
- A camada de UI MUST NOT acessar o banco de dados diretamente nem conter cálculos de XP,
  desbloqueios ou regras de negócio.
- As regras de gamificação MUST ser implementadas como lógica pura e independente da UI,
  permitindo testes unitários isolados.
- Lógica duplicada MUST ser extraída para componentes ou funções compartilhadas.
- Componentes, telas e classes excessivamente grandes MUST ser divididos; qualquer exceção MUST
  ser justificada na seção "Complexity Tracking" do plano.

**Justificativa**: módulos coesos e desacoplados tornam o app testável e sustentável à medida que
novos módulos (diário, água, refeições, medicamentos, filmes, séries, bichinhos) forem adicionados.

### III. Experiência Android Offline-First

- O app MUST ser projetado primeiro para uso em smartphone Android, com navegação intuitiva e
  consistente entre módulos.
- Layouts MUST se adaptar a diferentes tamanhos de tela, densidades e orientação retrato sem
  cortes, sobreposições ou rolagem horizontal indevida.
- Todas as funcionalidades principais MUST funcionar sem conexão com a internet, usando
  persistência local.
- Fontes, texturas, ilustrações, ícones, os desenhos de referência e as folhas de sprites do
  bichinho MUST ser empacotados no APK; fontes baixáveis (Downloadable Fonts) ou recursos
  visuais carregados da rede MUST NOT ser usados.
- Qualquer recurso que dependa de rede MUST ser opcional e degradar de forma explícita e
  amigável quando offline, sem bloquear as funcionalidades principais.
- Entrar com a conta Google é opcional: o app MUST funcionar por completo sem login, e sem
  internet com ou sem login (as mudanças feitas offline sincronizam depois).
- Capas de obras e álbuns informadas por link são conteúdo escolhido pela pessoa, não arte da
  interface; podem ser carregadas da rede com cache e ilustração substituta. A proibição de
  recursos visuais carregados da rede vale para a arte da interface.

**Justificativa**: o app é uma ferramenta pessoal de uso diário e precisa estar sempre disponível,
com a mesma aparência na primeira abertura, com ou sem internet.

### IV. Persistência e Integridade dos Dados

- Registros de diário, medicamentos, água, refeições, filmes, séries, progresso (XP, níveis,
  conquistas) e bichinhos MUST permanecer salvos após fechar, reabrir, reiniciar o aparelho ou
  atualizar o app.
- Exclusões MUST exigir confirmação explícita ou oferecer desfazer; exclusões em massa MUST
  sempre exigir confirmação.
- Atualizações e operações compostas MUST ser atômicas (transações), sem deixar dados parciais
  ou inconsistentes.
- Mudanças de esquema de banco MUST incluir migrações que preservem os dados existentes;
  migrações destrutivas (ex.: recriar o banco) MUST NOT ser usadas em builds de produção.

**Justificativa**: registros pessoais e progresso acumulado têm valor afetivo e não podem ser
perdidos por erro de software.

### V. Privacidade Local por Padrão

- Dados pessoais MUST ser armazenados localmente no dispositivo por padrão.
- O app MUST NOT coletar, transmitir ou compartilhar dados pessoais sem necessidade funcional
  comprovada e consentimento explícito, informado e revogável da pessoa usuária.
- SDKs de analytics, publicidade ou rastreamento MUST NOT ser incluídos sem consentimento
  explícito e opt-in.
- Permissões Android MUST ser limitadas ao mínimo necessário e solicitadas no momento de uso,
  com explicação do motivo.
- Exportação ou backup de dados, se existir, MUST ser iniciado pela própria pessoa usuária.
- Sincronização na nuvem: só depois de a pessoa entrar com a conta Google e ligar a
  sincronização, vendo antes o que vai para a nuvem. Os dados vão para o Firebase (Firestore do
  projeto `cozy-little-corner`, região `southamerica-east1`), guardados na conta da própria
  pessoa e protegidos por regras de acesso que só deixam a dona ler e escrever o que é dela.
- Diário e medicamentos MUST NOT sair do aparelho, nem para a nuvem nem para amigos.
- A pessoa MUST poder desligar a sincronização, sair da conta e apagar da nuvem tudo o que é
  dela (perfil, dados sincronizados e amizades), com confirmação; os dados do aparelho ficam.

**Justificativa**: diário, saúde e hábitos são informações sensíveis.

### VI. Acessibilidade

- Texto MUST ter contraste mínimo de 4,5:1 com o fundo (WCAG 2.x AA), inclusive texto grande.
- Ícones, limites de componentes essenciais (campos, seleções, botões sem fundo) e indicadores
  de estado MUST ter contraste mínimo de 3:1 com o entorno.
- Áreas de toque MUST ter no mínimo 48 × 48 dp, mesmo quando o elemento visível é menor.
- Nenhuma informação MUST ser transmitida apenas por cor: estados como favorito, concluído,
  selecionado e erro MUST combinar cor com forma, ícone, preenchimento ou texto.
- Textos MUST respeitar a escala de fonte do sistema sem cortes nem sobreposições.
- Telas MUST apresentar hierarquia visual clara (títulos, seções, ações primárias distinguíveis).
- Elementos interativos e imagens informativas MUST ter `contentDescription` ou semântica
  equivalente para TalkBack; ilustrações decorativas MUST ser ignoradas pelo leitor de tela.
- Quando o sistema indicar redução de movimento (escala de animação do Android = 0 ou
  configuração de remoção de animações), animações MUST ser substituídas por troca instantânea
  ou crossfade curto, sem desfoque, deslocamento ou loops. Para o bichinho, isso significa
  mostrar um quadro parado que represente o estado atual.
- O estado do bichinho (fome, energia, humor etc.) MUST ser informado em texto e número, não
  apenas pela animação do sprite, e cada ação de cuidado MUST ter rótulo e `contentDescription`.
- Em caso de conflito com a identidade visual (Princípios VII, VIII e XV), a acessibilidade MUST
  prevalecer. As restrições de uso de tokens derivadas disso estão na seção "Sistema de Design".

**Justificativa**: o autocuidado precisa ser acessível a todas as pessoas.

### VII. Identidade Visual "Caderno de Esboços"

- A interface MUST evocar um caderno de esboços em grafite e aquarela: onírico, delicado,
  melancólico-doce, artesanal e quieto.
- Toda tela MUST obedecer aos cinco princípios de direção de arte:
  1. **Papel e névoa**: superfícies sempre em tons de papel ou névoa; #FFFFFF é proibido.
  2. **Grafite e carvão**: texto e ícones em cinza-carvão; #000000 é proibido.
  3. **Uma cor de emoção**: no máximo um elemento de acento coral por tela, reservado ao que
     mais importa naquele momento.
  4. **Bordas que se dissolvem**: cantos suaves, sombras difusas e imagens com vinheta radial.
  5. **Introspecção**: ritmo lento, de 30% a 50% de área vazia e brilho suave em vez de
     contraste duro.
- Os quatro desenhos de referência (seção "Desenhos de referência") são a fonte da estética:
  em dúvida sobre cor, traço, textura ou atmosfera, vale o que eles mostram.
- Telas de exemplo geradas por IA (como o mockup "archive." de seis telas) servem apenas como
  ideia de organização de conteúdo; seu visual MUST NOT ser copiado (ver Princípio XV).
- A folha de sprites do gato é o bichinho animado e MUST NOT ser usada como referência de
  estética para o restante do app.
- A folha "cozy furniture" gerada pelo ChatGPT (móveis e plantas em pixel art rosa e vinho)
  serve apenas como ideia do clima da casinha; ela MUST NOT ser empacotada no APK nem ter itens
  recortados ou redesenhados a partir dela.
- As especificações exatas de cor, tipografia, forma, iconografia, ilustração, layout e
  movimento estão na seção "Sistema de Design (Normativo)" e MUST ser seguidas sem desvios,
  exceto os exigidos pelo Princípio VI.

**Justificativa**: a estética é parte central da proposta do produto, não um acabamento opcional.

### VIII. Consistência Visual por Tokens

- Cores, tipografia, espaçamentos, raios, sombras, bordas e durações/curvas de animação MUST ser
  definidos como tokens Kotlin centralizados em um único módulo de design system, com os valores
  exatos da seção "Sistema de Design".
- Telas MUST usar apenas componentes e tokens do design system; valores visuais literais nas
  telas (ex.: `Color(0xFF...)`, `Color.White`, `Color.Black`, `16.dp` solto, `FontFamily.Default`)
  MUST NOT ser usados fora do módulo de design system.
- O tema Material 3, se usado, MUST ter todas as cores, formas e estilos de texto sobrescritos
  pelos tokens, para que nenhum valor padrão do Material (cores, Roboto, formato pílula) apareça.
- Novos componentes MUST ser adicionados ao design system antes de serem usados em telas.
- Todas as telas e módulos MUST compartilhar a mesma identidade visual.

**Justificativa**: tokens e componentes únicos garantem coesão visual e permitem verificação
automática.

### IX. Testes como Critério de Conclusão

- Lógica de negócio, cálculos de XP, níveis, desbloqueios e conquistas MUST ter testes unitários
  cobrindo casos normais e de borda.
- Persistência MUST ter testes que comprovem gravação, leitura, atualização, exclusão e
  sobrevivência a reabertura do app, incluindo migrações de esquema.
- Filtros, buscas e ordenações MUST ter testes de resultado esperado.
- Fluxos de navegação principais MUST ter testes de UI ou instrumentados.
- O design system MUST ter testes automatizados que verifiquem: os valores exatos dos tokens;
  o contraste de cada par texto/fundo permitido (≥ 4,5:1); e a ausência de #000000 e #FFFFFF.
- O build MUST incluir uma verificação estática (regra de lint/detekt ou equivalente) que falhe
  ao encontrar cores, fontes ou dimensões literais fora do módulo de design system.
- Uma funcionalidade MUST NOT ser considerada concluída apenas porque sua interface foi
  implementada: ela só está concluída quando seus critérios de aceitação passam em testes e a
  suíte completa está verde.

**Justificativa**: testes são a evidência objetiva de que os requisitos foram atendidos.

### X. Segurança Funcional em Medicamentos

- O módulo de medicamentos MUST servir exclusivamente ao acompanhamento pessoal de informações
  inseridas pela própria pessoa usuária.
- O app MUST NOT recomendar, sugerir ou calcular medicamentos, doses, horários de tratamento,
  interações ou alterações terapêuticas.
- Lembretes MUST usar apenas nomes, doses e horários cadastrados pela própria pessoa usuária.
- O módulo MUST exibir aviso de que o app não substitui orientação de profissional de saúde.
- Gamificação aplicada a medicamentos MUST NOT incentivar tomar doses adicionais ou fora do
  horário registrado.

**Justificativa**: evitar qualquer risco de o app ser interpretado como orientação médica.

### XI. Gamificação Responsável

- Recompensas (XP, níveis, desbloqueios, cuidados com bichinhos) MUST incentivar autocuidado de
  forma positiva.
- O app MUST NOT aplicar punições, perda de XP, perda de itens, regressão de nível ou
  consequências negativas por ausência de uso.
- Bichinhos MUST NOT morrer, adoecer, fugir ou ficar permanentemente tristes por inatividade.
  O ciclo de cuidados inspirado em tamagotchi (Princípio XVI) MUST respeitar esta regra:
  necessidades baixas geram apenas um convite gentil, nunca dano permanente.
- Mensagens e notificações MUST NOT usar linguagem de culpa, pressão ou urgência artificial;
  sequências (streaks), se existirem, MUST NOT gerar penalidade ao serem interrompidas.
- Celebrações MUST seguir o movimento definido no Sistema de Design (traço de lápis de 600 ms,
  uma única vez, ou uma sequência curta do sprite do bichinho); confete, bounce de interface e
  explosões de cor MUST NOT ser usados.
- Progresso conquistado MUST ser permanente.

**Justificativa**: o objetivo do app é bem-estar; mecânicas punitivas ou eufóricas contradizem
esse propósito e a atmosfera quieta do app.

### XII. Entregas Incrementais com Dados Reais

- O desenvolvimento MUST ocorrer em módulos/fatias entregues e validadas uma de cada vez, cada
  uma funcional de ponta a ponta (UI, domínio, persistência e testes).
- Funcionalidades existentes MUST NOT ser substituídas por telas demonstrativas, mocks ou dados
  fictícios.
- Dados fictícios MUST ser restritos a testes automatizados e `@Preview` de desenvolvimento e
  MUST NOT aparecer em builds de produção.
- Cada entrega MUST preservar o funcionamento e os dados dos módulos já entregues.

**Justificativa**: entregas reais e cumulativas evitam regressões e "progresso aparente".

### XIII. Documentação Viva

- Decisões arquiteturais relevantes (versões de SDK, banco, estrutura de módulos, estratégia de
  migração, bibliotecas significativas) MUST ser registradas como ADRs em `docs/adr/`.
- Os artefatos do Spec Kit (spec, plan, tasks e esta constituição) MUST ser atualizados quando a
  implementação divergir do que estava documentado.
- Toda arte que não foi gerada pelo código do projeto (desenhos de referência, sprites) MUST ter
  origem, autoria e licença ou permissão de uso registradas em `art/README.md` antes de entrar
  no APK. Quando a origem for desconhecida, o registro MUST dizer isso explicitamente, com o que
  se sabe da busca, e a arte fica sujeita à restrição de distribuição do Princípio XIV.
- Uma funcionalidade MUST NOT ser considerada concluída com documentação desatualizada.

**Justificativa**: documentação alinhada ao código preserva o contexto das decisões.

### XIV. Entrega via APK Instalável

- O resultado de cada entrega MUST ser um aplicativo Android funcional, compilável a partir do
  repositório com um comando Gradle documentado, e instalável por meio de APK.
- O build MUST ser reproduzível sem etapas manuais não documentadas.
- Uma entrega MUST NOT ser considerada válida se o APK não compilar, não instalar ou falhar ao
  abrir em um dispositivo ou emulador Android suportado.
- O APK é de uso pessoal e não comercial e MUST NOT ser distribuído publicamente: nada de
  loja, link público ou repositório público com os arquivos.
- Exceção decidida pela autora em 2026-12-09: o APK MAY ser enviado em particular, sem custo,
  a uma única amiga dela, para as duas usarem as amizades. A autora considerou que isso cabe
  nas licenças não comerciais dos packs da casinha (shubibubi, Kelano) e assumiu a ressalva da
  versão grátis da ToffeeCraft, que diz "uso pessoal; não redistribuir". Enviar a qualquer
  outra pessoa MUST ser uma nova emenda.
- Para distribuir além disso, a arte com licença restrita MUST ser removida ou ter a licença
  adequada antes.

**Justificativa**: o produto final é um app utilizável, não apenas código-fonte.

### XV. Bloqueio de Estética Genérica

- O app MUST NOT usar as fontes Inter, Roboto ou Montserrat, inclusive como fallback visível de
  componentes do Material.
- O app MUST NOT usar gradientes roxo/índigo, ícones de brilho (sparkles) ou varinha mágica,
  selos ou badges de "IA", emojis coloridos em listas, nem pílulas/chips multicoloridos.
- Fundos MUST NOT ser creme liso sem a textura de grão de papel.
- O coral MUST permanecer #EE8788 (ou coral-deep #B4484D para texto); tons puxados para
  terracota ou laranja MUST NOT ser usados.
- Estrelas rabiscadas à mão em grafite MUST aparecer somente dentro de ilustrações, nunca como
  ícone, avaliação ou decoração de interface.
- Texto em fonte serifada (Cormorant Garamond) MUST NOT ser itálico. Itálico também MUST NOT
  ser usado para simular "voz poética" em subtítulos, citações ou saudações.
- Os sinais de "cara de IA" do mockup de referência MUST NOT ser reproduzidos: ✦ ou ♡ ao lado
  de títulos e dentro de frases; saudações genéricas ("olá, ♡", "que bom te ver aqui"); grade
  uniforme de cartões-foto com ícone de contorno por cima; todo bloco como cartão translúcido
  de cantos iguais; botão flutuante "+" circular; e imagens de pessoas reais como decoração.

**Justificativa**: a identidade artesanal do Diário Jaque precisa ser inconfundível e não pode
regredir para padrões visuais genéricos de apps e de produtos de IA.

### XVI. Bichinho Virtual Estilo Tamagotchi

- O bichinho MUST ser apresentado como um tamagotchi digital: um aparelho desenhado (casca em
  forma de ovo com uma telinha) onde o bichinho vive e se move, com ações de cuidado ao redor.
- A casca e os controles MUST seguir o Sistema de Design (papel, grafite, traço de lápis);
  cascas de plástico colorido, brilho de plástico e botões amarelos MUST NOT ser usados.
- O bichinho MUST ser animado quadro a quadro a partir de folhas de sprites empacotadas no APK.
  O primeiro bichinho é o gato de `Cat Sprite Sheet.png`, "2D Pixel Art Cat Sprites" de
  Elthen's Pixel Art Shop (https://elthen.itch.io/2d-pixel-art-cat-sprites), usado sem
  redesenho nem recoloração.
- A folha do gato tem quadros de 32 × 32 px em 10 linhas: parado ×2, lambendo-se ×2,
  andando ×2, dormindo, patinha, pulo e assustado.
- A coleção é formada por 13 bichinhos em pixel art: o gato da Elthen (o primeiro); os 2 gatos,
  o coelho e o golden retriever do pack da ToffeeCraft; e os 8 bichinhos de
  `art/sprites/bichinhos/` (hamster, ouriço, tartaruga, axolote, patinho, sapo, cobra e
  peixinho; quadros de 32 × 32 px em 4 linhas: parado, andando, dormindo e feliz).
- Cada bichinho MUST usar só as animações da própria folha. Quando falta a animação pedida, a
  substituição MUST seguir a ordem feliz → parado → quadro parado. O mapeamento
  bichinho × estado → linha MUST ficar em um único lugar do código e ser testado para todos os
  bichinhos.
- Animações tristes, chorosas ou assustadas (como "assustado" do gato e o choro dos gatos da
  ToffeeCraft) MUST NOT ser usadas (Princípio XI).
- As ações de cuidado MUST incluir, no mínimo, alimentar, brincar e pôr para dormir, e cada
  ação MUST disparar uma animação da folha do bichinho ativo (com a substituição acima).
- Novos bichinhos MUST vir com folha de sprites própria em quadros de tamanho inteiro, com pelo
  menos uma animação de "parado", origem registrada em `art/README.md` e mapeamento testado;
  bichinhos sem sprites, como as ilustrações a lápis da versão anterior, MUST NOT ser
  oferecidos como colecionáveis.
- Recompensas por nível MUST ser itens do quarto (decoração ou brinquedos dos packs); roupas e
  acessórios vestidos MUST NOT existir, porque os sprites não podem ser redesenhados.
- O cenário da telinha MUST ser um dos dois quartos em pixel art de `art/backgrounds/`
  (`quarto-dia.png` e `quarto-noite.png`, 144 × 256 px), feitos pelo Claude a pedido da autora
  do projeto.
- A arte gerada por IA permitida no espaço do bichinho é só: os dois quartos acima e os 8
  bichinhos de `art/sprites/bichinhos/`, todos feitos a pedido da autora do projeto e
  registrados como tal em `art/README.md` e na tela de créditos.
- O quarto MUST seguir o relógio local do aparelho: versão dia das 06:00 às 17:59 e versão noite
  das 18:00 às 05:59. A troca MUST acontecer também com o app aberto, sem precisar reabrir, e o
  cálculo da faixa de horário MUST ser lógica pura e testada (incluindo 05:59, 06:00, 17:59 e
  18:00).
- Os demais itens do espaço do bichinho (telinha e casinha) MUST usar apenas estes packs de
  pixel art, sem recoloração nem redesenho:
  - **Cama, tigelas, brinquedos e acessórios**: "Pet Mobile Pixel Asset Pack", de ToffeeCraft
    (https://toffeecraft.itch.io/pet-virtual-mobile-pixel-asset).
  - **Móveis e decoração**: "Cozy Interior Asset Pack", de shubibubi
    (https://shubibubi.itch.io/cozy-interior).
  - **Plantas**: "Cozy Houseplants", de Kelano Studio
    (https://kelano-studio.itch.io/cozy-houseplants).
- Itens novos para a casinha MUST vir de um pack com licença registrada em `art/README.md`;
  fora as exceções de IA acima, itens desenhados ou gerados por IA MUST NOT ser misturados aos
  packs.
- Pixel art MUST aparecer apenas no espaço do bichinho; o restante do app segue o Sistema de
  Design em grafite e papel.

**Justificativa**: o cuidado diário com um bichinho que reage é o coração lúdico do app, e a
referência de tamagotchi dá esse ritmo de cuidado sem quebrar a atmosfera quieta.

## Sistema de Design (Normativo)

Esta seção é a fonte única dos valores visuais. Os tokens Kotlin MUST reproduzir estes valores
exatamente.

### Cores

| Token | Hex | Uso |
|---|---|---|
| paper | #F8F3E3 | Fundo principal (claro) |
| paper-2 | #F1EDDD | Cartões elevados |
| paper-3 | #E9E4D8 | Divisores e fundo de campos |
| mist | #E3E9EE | Fundo alternativo e telas de descanso |
| mist-2 | #D4D9DD | Bordas decorativas e estados desativados |
| graphite | #938E86 | Linhas, traços e ilustração (não é cor de texto) |
| stone | #A6AAAE | Ícones e traços no escuro (não é cor de texto) |
| charcoal | #3E463F | Texto principal no claro; fundo no escuro |
| moss | #3C4A38 | Botões primários; superfícies no escuro |
| moss-2 | #616A58 | Hover/pressionado, texto secundário e terciário no claro |
| coral | #EE8788 | Acento único: favorito, destaque, notificação |
| coral-deep | #B4484D | Texto e contorno de ícone em coral |
| blush | #D1B1B0 | Fundos selecionados e tags |
| bruise-blue | #9DB0C8 | Segundo acento frio: informação, links visitados |
| moonlight | #F4F4F0 | Brilho, realces; texto principal e de apoio no escuro |

Regras cromáticas:

- #000000 e #FFFFFF MUST NOT aparecer em nenhum lugar da interface.
- Coral MUST NOT ocupar blocos grandes (fundos de tela, cartões inteiros, barras) e MUST NOT
  aparecer lado a lado com bruise-blue na mesma área.
- Gradientes MUST ocorrer apenas entre tons vizinhos: paper ↔ mist e charcoal ↔ moss.

Pares de texto permitidos (contraste WCAG calculado):

| Texto | Fundo | Contraste |
|---|---|---|
| charcoal | paper / paper-2 / paper-3 / mist / blush | 8,79 / 8,31 / 7,69 / 7,97 / 4,94 |
| moss-2 | paper / paper-2 | 5,10 / 4,82 |
| coral-deep | paper / paper-2 | 4,76 / 4,50 |
| moonlight | charcoal / moss | 8,85 / 8,55 |
| paper | moss | 8,49 |

Restrições derivadas do Princípio VI:

- graphite (2,93:1 sobre paper), stone (4,17:1 sobre charcoal), coral (2,24:1 sobre paper) e
  bruise-blue MUST NOT ser usados como cor de texto.
- coral-deep MUST NOT ser usado sobre blush (2,67:1); texto MUST NOT ser colocado sobre
  bruise-blue (charcoal sobre bruise-blue = 4,40:1).
- Ícones em estado ativo preenchidos com coral MUST ter contorno coral-deep, e o estado MUST
  também ser indicado pela forma (preenchido × vazado).
- Bordas paper-3 e mist-2 são decorativas; campos e controles MUST ter um indicador de limite ou
  foco com contraste ≥ 3:1 (ex.: linha inferior em moss-2).
- Qualquer novo par texto/fundo MUST ser adicionado a esta tabela com contraste ≥ 4,5:1 antes do
  uso.

### Tipografia

- Escala modular de razão 1,25: **13 / 16 / 20 / 25 / 31 / 39 sp**. Todo tamanho de texto MUST
  ser um desses degraus.
- **Títulos**: Cormorant Garamond, peso 500, 31 ou 39 sp (25 sp para subtítulos), entrelinha
  1,15; sempre em estilo normal, nunca itálico. Peso 700 ou maior MUST NOT ser usado em
  títulos.
- **Corpo**: Nunito Sans, peso 400, 16 sp, entrelinha 1,6. Texto corrido MUST NOT ficar abaixo
  de 16 sp.
- **Rótulos e botões**: Nunito Sans, peso 600, 13 sp, tracking +0,02em. Caixa alta apenas em
  rótulos curtos (até 3 palavras), nunca em títulos.
- **Anotações e estados vazios**: Caveat, peso 400, 20 sp.
- As três famílias MUST ser incluídas em `res/font` (licença SIL OFL) e são as únicas permitidas.
- Itálico MUST NOT ser usado em nenhuma família serifada; ênfase em títulos se faz por tamanho,
  peso 500/600 ou espaço, não por inclinação.

### Texturas, formas e iconografia

- Todo fundo MUST receber textura de ruído de papel com opacidade entre 3% e 5%.
- Sombras MUST ser difusas e quentes: deslocamento y 8 dp, desfoque 24 dp, cor charcoal a 10%
  (rgba(62,70,63,0.10)). Sombras duras, glassmorphism e cartões aninhados MUST NOT ser usados.
- Raios: cartões 16 dp; campos 12 dp; botões 10 dp com contorno levemente irregular desenhado
  em vetor. Botões em formato pílula MUST NOT ser usados.
- Bordas: 1 dp em paper-3 ou mist-2. Elementos em destaque recebem linha irregular de lápis
  (`Path` com leve tremor). O tremor MUST ser determinístico (semente fixa por elemento) para
  não mudar a cada recomposição e permitir testes de captura de tela.
- Imagens, capas e avatares MUST usar máscara com borda esfumada (vinheta radial).
- Ícones: traço de 1,5 dp, terminais arredondados, leve irregularidade manual, sem preenchimento
  exceto no estado ativo (blush ou coral).
- Ilustrações: grafite em escala de cinza com no máximo uma mancha de cor (coral ou
  bruise-blue); personagens de fantasia suave (orelhas pontudas, galhadas, coroas de flores,
  olhos fechados ou perfil).
- Estados vazios: cena noturna com fundo charcoal, ilustração em moonlight e frase curta em
  Caveat (moonlight sobre charcoal).

### Desenhos de referência

Quatro desenhos em grafite e pastel definem a estética e MUST ser empacotados no APK, guardados
no repositório em `art/reference/` e copiados para `res/drawable-nodpi`.

Origem: gerados por IA, segundo a autora (declaração de 2026-12-09). Nota mantida da busca
reversa de 2026-12-07: o primeiro desenho circula no Duitang como avatar, com crédito não
confirmado a @conyang_316, cuja busca no perfil não encontrou nenhum dos quatro. Valem a regra
de distribuição do Princípio XIV e o registro em `art/README.md` do Princípio XIII.

| Desenho | O que ensina |
|---|---|
| Rosto élfico de gola alta escura, mancha azul no rosto | névoa azul-clara, carvão esfumado, uma mancha fria (bruise-blue) |
| Perfil de olhos fechados com galhadas e trança | papel creme, grafite suave, traço solto, quase sem cor |
| Cabelo coral longo, mão no rosto, orelha pontuda | a única cor de emoção (coral) sobre cinza e branco-névoa |
| Figura abraçando a lua sobre fundo escuro, estrelas rabiscadas | cena noturna dos estados vazios: charcoal com moonlight |

- Os desenhos MUST aparecer em momentos de destaque (boas-vindas, estados vazios, cabeçalhos de
  seção ou telas de descanso), com vinheta radial e sem recoloração, filtro ou redesenho.
- Os desenhos MUST ser marcados como decorativos para o TalkBack, salvo quando transmitirem
  informação.
- Os tokens de cor da seção "Cores" já seguem a paleta desses desenhos; ilustrações novas MUST
  imitar a técnica deles (grafite esfumado, bordas que se dissolvem, no máximo uma mancha de
  cor) e MUST NOT parecer vetor liso.

### Tela do bichinho (sprites)

- **Aparelho**: casca em forma de ovo desenhada com traço de lápis (charcoal, 1,5 dp) sobre
  preenchimento paper-2 com grão de papel; telinha em mist com borda moss-2 (≥ 3:1).
- **Sprites**: desenhados com escala inteira e filtragem por vizinho mais próximo (`FilterQuality.None`); suavização, escala fracionária e
  distorção MUST NOT ser usadas.
- **Cenário**: o fundo da telinha é o quarto do dia ou da noite (Princípio XVI), preenchendo a
  telinha em escala inteira; tigela e brinquedos da ToffeeCraft ficam sobre ele. O quarto já
  tem cama própria, então a cama do pack MUST NOT ser posta por cima dela.
- **Troca dia/noite**: crossfade de 300 ms (ou troca instantânea com redução de movimento),
  sem animar o céu entre os dois estados.
- **Escala única**: todos os bitmaps de pixel art de uma mesma cena (bichinho, cenário, móveis,
  plantas) MUST usar o mesmo fator inteiro de escala, para que o "pixel" tenha o mesmo tamanho
  na tela inteira. Na Casinha, a telinha usa 4× e mostra uma janela do quarto que acompanha o
  bichinho (câmera), sempre dentro do quarto, para que o bichinho fique legível (um quadro de
  32 px fica com 128 dp). Onde o quarto precisa aparecer inteiro (tela Decorar), o fator é o
  maior inteiro em que ele cabe, com mínimo de 2×; a sobra vira margem de papel, sem esticar
  nem cortar.
- As cores dentro dos bitmaps de pixel art são as originais de cada folha ou pack e não passam
  pela regra de tokens nem pela proibição de #000000 e #FFFFFF; o restante da tela do bichinho
  segue os tokens normalmente.
- **Ações**: botões do design system ao redor do aparelho, cada um com ícone e rótulo e alvo
  ≥ 48 dp; os "botões físicos" do aparelho, se existirem, MUST repetir ações já rotuladas.
- **Necessidades**: `SoftMeter` com rótulo e número, fora da telinha.

### Layout

- Grade base de 8 dp; margens laterais de 24 dp; 32 a 48 dp entre seções.
- Composição assimétrica suave; texto corrido alinhado à esquerda.
- Cada tela MUST manter de 30% a 50% de área vazia e mostrar no máximo 5 a 7 itens antes de
  rolar.

### Movimento

| Evento | Duração | Curva | Efeito |
|---|---|---|---|
| Entrada de tela | 400–500 ms | ease-out | fade + subida de 8 dp + desfoque |
| Toque em botão | 250 ms | ease-in-out | halo de moonlight |
| Favoritar/concluir | 600 ms, uma vez | ease-in-out | traço de lápis circulando e preenchendo em coral |
| Carregamento | ciclo de 1,6 s | linear/ease-in-out | traço de lápis ou névoa pulsando |
| Troca de abas | 300 ms | ease-in-out | crossfade, sem deslizamento lateral |
| Animação do bichinho | 125 ms por quadro (8 qps) | degrau, sem interpolação | quadros da folha de sprites; parado em loop, ações uma vez |

- Bounce, spring com overshoot perceptível e confete MUST NOT ser usados na interface. Pulos e
  quiques desenhados nos quadros do sprite são permitidos, porque fazem parte da animação do
  bichinho, não da interface.
- O loop do bichinho parado MUST pausar quando a tela não está visível.
- Em APIs sem suporte a desfoque, a entrada de tela MUST usar apenas fade + subida.
- Com redução de movimento ativa, aplica-se o Princípio VI.

## Restrições Técnicas e de Produto

- **Plataforma e stack**: Android nativo em Kotlin com Jetpack Compose para toda a UI. Views XML
  MUST NOT ser usadas para telas novas. Versões mínima e alvo de SDK, biblioteca de persistência
  e injeção de dependências MUST ser definidas no primeiro plano e registradas em ADR
  (TODO(MIN_SDK)).
- **Build**: Gradle com Kotlin DSL; o APK MUST ser gerado por comando documentado
  (Princípio XIV).
- **Armazenamento**: banco de dados local no dispositivo, com migrações versionadas
  (Princípio IV).
- **Rede**: nenhuma funcionalidade principal pode depender de internet (Princípio III). Os
  serviços online opcionais permitidos são a busca de obras no TMDB e a busca de álbuns no
  MusicBrainz (com capas do Cover Art Archive), só de leitura. Cada um MUST vir desligado
  (inclusive em atualizações), ser ligado por consentimento próprio depois de a pessoa ver o que
  é enviado e poder ser desligado a qualquer momento; só o texto buscado pode sair do aparelho.
  As chaves de acesso MUST NOT ser gravadas no repositório. Além desses, o Firebase
  Authentication (só login Google) e o Firestore MAY ser usados, só para a conta, a
  sincronização e as amizades; Analytics, Crashlytics, publicidade ou qualquer outro SDK de
  rastreamento do Firebase MUST NOT ser incluídos. O `google-services.json` MUST NOT ser
  gravado no repositório.
- **Histórico de músicas**: o app pode contar as músicas que tocam no aparelho lendo as sessões
  de mídia, o que exige o "Acesso a notificações" do Android. Esse acesso MUST ser pedido só na
  seção de histórico, com a explicação do que o Android avisa e do que o app realmente lê
  (título, artista, álbum, duração e capa da música); o conteúdo das notificações MUST NOT ser lido
  nem guardado. As escutas e as miniaturas das capas ficam só no aparelho, a contagem MUST poder ser pausada e o histórico
  MUST poder ser apagado (com confirmação).
- **Conta e amizades**: a amizade MUST nascer de um pedido aceito pela outra pessoa; qualquer
  uma das duas MUST poder desfazer a amizade e bloquear, e quem bloqueia some para a outra
  (sem aviso a ela). Amigos só veem o que a pessoa liberou, item por item, com um interruptor
  para cada um: música, séries e filmes, álbuns e bichinho. Tudo começa escondido até a pessoa
  liberar; diário e medicamentos nunca aparecem. A busca de amigos MUST exigir o código ou o
  e-mail exato da pessoa (sem lista pública de perfis).
- **Módulos de produto**: diário, medicamentos, água, refeições, filmes, séries, música
  (álbuns), progresso/XP, bichinhos virtuais e conta e amizades (opcional). Cada módulo MUST respeitar os princípios II, IV, IX e XI.
- **Hierarquia de precedência em conflitos**: Segurança funcional (X) e Privacidade (V) >
  Integridade de dados (IV) > Acessibilidade (VI) > Gamificação responsável (XI) > Identidade e
  consistência visual (VII, VIII, XV, XVI e Sistema de Design) > demais princípios.

## Fluxo de Desenvolvimento e Portões de Qualidade

1. **Especificar** (`/speckit-specify`): requisitos com IDs e critérios de aceitação (Princípio I).
2. **Clarificar** (`/speckit-clarify`) quando houver ambiguidade.
3. **Planejar** (`/speckit-plan`): o "Constitution Check" MUST verificar todos os princípios e o
   Sistema de Design; violações MUST ser justificadas em "Complexity Tracking" ou o plano MUST
   ser revisto.
4. **Gerar tarefas** (`/speckit-tasks`): tarefas de teste MUST constar para os itens do
   Princípio IX.
5. **Implementar** (`/speckit-implement`) em fatias incrementais (Princípio XII).

Portões obrigatórios antes de considerar uma funcionalidade concluída:

- [ ] Requisitos e critérios de aceitação rastreáveis até os testes.
- [ ] Suíte de testes completa passando, incluindo testes de tokens e contraste.
- [ ] Verificação estática sem cores, fontes ou dimensões literais fora do design system.
- [ ] Acessibilidade: contraste de texto ≥ 4,5:1, ícones/limites ≥ 3:1, alvos ≥ 48 × 48 dp,
      escala de fonte, TalkBack, nada só por cor, redução de movimento.
- [ ] Direção de arte: um único acento coral por tela, sem #000/#FFF, grão de papel em todos os
      fundos, 30–50% de área vazia, nenhum item do Princípio XV, nenhum itálico em serifa.
- [ ] Bichinho: animado por sprites em escala inteira e sem suavização, estado em texto e
      número, quadro parado com redução de movimento; mapeamento de animações testado para os
      13 bichinhos, sem nenhuma animação triste, chorosa ou assustada.
- [ ] Origem e licença de toda arte externa registradas em `art/README.md`.
- [ ] Nenhum dado fictício no build de produção; dados existentes preservados.
- [ ] APK compila, instala e abre sem falhas.
- [ ] Documentação do Spec Kit e ADRs atualizados.

## Governance

- Esta constituição prevalece sobre quaisquer outras práticas, preferências ou convenções do
  projeto.
- **Emendas**: MUST ser propostas por escrito com justificativa, impacto nos artefatos existentes
  e plano de migração quando aplicável; MUST ser aplicadas via `/speckit-constitution`.
  Alterações de tokens do Sistema de Design são emendas e MUST manter os pares de texto com
  contraste ≥ 4,5:1.
- **Versionamento** (SemVer):
  - MAJOR: remoção ou redefinição incompatível de princípios ou governança.
  - MINOR: novo princípio/seção ou expansão material de orientação.
  - PATCH: esclarecimentos, redação e correções não semânticas.
- **Conformidade**: todo plano MUST passar pelo "Constitution Check"; toda revisão de código MUST
  verificar aderência aos princípios; `/speckit-analyze` SHOULD ser executado antes da
  implementação para detectar inconsistências entre spec, plan e tasks.
- Complexidade ou exceções MUST ser justificadas e registradas; exceções não registradas são
  consideradas violações.

**Version**: 1.7.0 | **Ratified**: 2026-12-05 | **Last Amended**: 2026-12-09
