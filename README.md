# cozy little corner

Um diário de autocuidado para Android, com cara de caderno de esboços: remédios, água, refeições,
diário, séries e filmes, as músicas que você ouve e um bichinho em pixel art que mora numa
casinha e cresce com o seu cuidado. Funciona inteiro sem internet. A conta Google é opcional e
existe para duas amigas que moram em cidades diferentes poderem ver o que a outra anda ouvindo,
assistindo e como está o bichinho dela.

O projeto foi feito com **Spec-Driven Development (SDD)** usando o [Spec Kit](https://github.com/github/spec-kit):
cada funcionalidade nasceu de uma especificação escrita antes do código, e todos esses documentos
estão neste repositório.

> **Uso particular.** O app não é distribuído em loja nem por link público. Os packs de pixel art
> usados (ToffeeCraft, shubibubi, Kelano Studio) proíbem redistribuir os arquivos, por isso este
> repositório deve ficar **privado** (constituição, Princípio XIV; detalhes em
> [`art/README.md`](art/README.md)). O APK é enviado em particular a uma única amiga da autora,
> exceção registrada na constituição v1.7.0.

---

## Sumário

- [O que o app faz](#o-que-o-app-faz)
- [Privacidade](#privacidade)
- [Como foi feito: Spec-Driven Development](#como-foi-feito-spec-driven-development)
- [Os documentos do projeto](#os-documentos-do-projeto)
- [Arquitetura](#arquitetura)
- [Tecnologias](#tecnologias)
- [Como compilar e rodar](#como-compilar-e-rodar)
- [Testes](#testes)
- [Estrutura de pastas](#estrutura-de-pastas)
- [Arte e créditos](#arte-e-créditos)

---

## O que o app faz

O app tem cinco abas na barra de baixo (Início, Séries, Música, Diário e Casinha), mais
Configurações. Cada aba tem a sua cor, tirada do desenho que aparece no topo dela.

### Início

- A data por extenso, o bichinho ativo num recorte do quarto, com nível e XP.
- Atalhos para registrar água, escrever no diário e visitar a Casinha.
- O resumo do dia: doses de remédio, água bebida, refeições e lembretes.
- Com a conta ligada, aparecem os pedidos de amizade e um cartão para cada amiga.

### Bem-estar: remédios, água e refeições (spec 001)

- **Remédios**: cadastro com dias e horários, doses do dia para marcar como tomadas e
  lembretes no horário. O app só acompanha o que a pessoa cadastrou: não sugere nem calcula
  remédio, dose ou horário, avisa que não substitui orientação profissional e não dá XP por dose
  extra (Princípio X).
- **Água**: botão de +200 ml, meta diária ajustável e histórico dos dias anteriores.
- **Refeições**: registro por tipo (café da manhã, almoço, lanche, jantar, ceia), com data e
  hora.

### Diário (spec 001)

- Notas, lembretes com data e hora (que viram notificação) e listas que funcionam como to-do.
- Abas Todos, Notas, Lembretes, Listas e Concluídos; cada aba de tipo tem o seu botão de
  adicionar.
- Calendário para ver os registros de um dia e cadernos para agrupar as notas.
- Diário e remédios **nunca saem do aparelho**, nem com a conta ligada.

### Séries e filmes (specs 001 e 003)

- Catálogo de filmes, séries, doramas e animes, com status (quero assistir, assistindo,
  terminei), temporada e episódio, avaliação em luas, favorito e observações.
- Obras novas entram pela busca online no TMDB (The Movie Database): a pessoa digita o nome,
  escolhe o resultado, e capa, tipo e sinopse vêm prontos. A busca só funciona depois que a
  pessoa permite, uma vez.
- Filtros num menu suspenso; busca local que acompanha a digitação mesmo com 500 obras.

### Música (spec 003)

- O app conta as músicas que tocam no celular, em qualquer player, lendo o que o player publica
  (título, artista, álbum, duração e capa). Precisa do "Acesso a notificações" do Android, pedido
  com uma explicação antes. Uma música conta depois de 30 segundos tocando (um "scrobble").
- Um menu troca entre **Músicas tocadas** (separadas por dia), **Mais ouvidas**, **Álbuns mais
  ouvidos** e **Artistas mais ouvidos**, com período de 7 dias, 30 dias, 12 meses ou sempre.
- Só o primeiro artista conta nos rankings ("Dua Lipa e DaBaby" conta para Dua Lipa).
- Tudo fica só no aparelho; dá para pausar a contagem e apagar o histórico em Configurações.

### Casinha: o bichinho (specs 001 e 002)

- Um bichinho em pixel art, estilo tamagotchi, num quarto que fica de dia ou de noite conforme
  o relógio. Ele anda, dorme, come e brinca a 8 quadros por segundo; com "reduzir animações" do
  Android, fica parado.
- Quatro cuidados (alimentar, fazer carinho, colocar para dormir, brincar) e quatro necessidades
  (humor, fome, carinho, descanso), que caem devagar com o tempo, sem punição.
- XP vem de cuidar de si (tomar remédio, beber água, registrar refeição, escrever) e do
  bichinho, com limites diários para não virar obrigação (Princípio XI).
- **Coleção** de 13 bichinhos que chegam com o XP, e **Decorar**, com 24 itens de chão e de
  parede (plantas, quadros, prateleira, tapete...) que chegam por XP e por nível.
- O ícone do app também muda entre dia e noite.

### Conta e amizades (spec 004, em andamento)

- **Entrar com Google** em Configurações, de forma opcional. Sem conta, o app é exatamente o
  mesmo.
- Cada pessoa escolhe um **apelido** e ganha um **código de amizade** (`XXXX-XXXX`). Para fazer
  amizade é preciso o código ou o e-mail exato da outra pessoa: não existe lista pública nem
  busca por nome.
- Pedido e aceite, desfazer amizade e **bloquear**. Quem foi bloqueada não recebe aviso e não
  consegue mais achar quem bloqueou.
- Próximas etapas: escolher o que a amiga vê (música, séries e filmes, bichinho, tudo desligado
  no começo) e guardar os dados na conta para trocar de celular.

### Configurações

- Tema claro, escuro ou do sistema; meta de água; busca online do TMDB (ligar e desligar);
  contagem de músicas (acesso, pausa e apagar); conta e amizades; créditos das artes.
- A seção **Seus dados** diz em texto simples o que fica no aparelho e o que sai dele.

---

## Privacidade

O app foi desenhado para guardar tudo no celular (constituição, Princípios III e V):

| Dado | Onde fica |
|---|---|
| Diário, cadernos, remédios e doses | Só no aparelho. Nunca saem, com ou sem conta. |
| Água, refeições, obras, músicas, bichinho | No aparelho. Com conta e "guardar meus dados" ligado (spec 004, US4), também na conta da própria pessoa. |
| Texto digitado na busca de séries e filmes | Vai ao TMDB só depois de a pessoa permitir. |
| Apelido e código de amizade | Na nuvem, visíveis só para amigas e para quem tem pedido com a pessoa. |
| E-mail | Fica na conta da própria pessoa; para a busca de amizade, só um resumo embaralhado (SHA-256). |

Não há analytics, Crashlytics, anúncios nem rastreamento de nenhum tipo; um teste confere que
essas bibliotecas não estão no app. As regras de acesso da nuvem estão em
[`firebase/firestore.rules`](firebase/firestore.rules) e têm testes próprios.

---

## Como foi feito: Spec-Driven Development

**Spec-Driven Development (SDD)** é um jeito de construir software em que a especificação vem
antes do código e manda nele. Em vez de começar programando e documentar depois (quando
documenta), cada funcionalidade passa por documentos escritos e revisados: o que fazer e por quê,
depois como fazer, depois as tarefas, e só então o código. Os documentos não são descartados:
eles continuam no repositório e são atualizados quando o app muda.

Este projeto usa o **Spec Kit**, um kit de comandos que guia esse fluxo com um assistente de IA
(aqui, o Claude Code). Cada passo gera um arquivo:

| Passo | Comando | O que produz |
|---|---|---|
| 1. Princípios | `/speckit-constitution` | A **constituição**: regras que valem para o projeto inteiro (privacidade, acessibilidade, design, testes). Toda decisão posterior é conferida contra ela. |
| 2. Especificar | `/speckit-specify` | `spec.md`: histórias de usuário com prioridade, cenários de aceite (Dado/Quando/Então), requisitos numerados (`FR-###`) e critérios de sucesso mensuráveis (`SC-###`). Sem detalhes técnicos. |
| 3. Esclarecer | `/speckit-clarify` | Até 5 perguntas sobre o que ficou ambíguo; as respostas entram na própria spec, na seção "Clarifications". |
| 4. Planejar | `/speckit-plan` | `plan.md` (stack, estrutura, checagem da constituição), `research.md` (decisões e alternativas descartadas), `data-model.md`, `contracts/` (interfaces e regras) e `quickstart.md` (roteiro de validação). |
| 5. Tarefas | `/speckit-tasks` | `tasks.md`: tarefas numeradas (`T###`) agrupadas por história, com arquivos, dependências e o que pode rodar em paralelo. |
| 6. Analisar | `/speckit-analyze` | Relatório de consistência entre spec, plano e tarefas (requisito sem tarefa, termos divergentes, conflitos com a constituição). Não altera nada. |
| 7. Implementar | `/speckit-implement` | O código, tarefa por tarefa, com os testes; cada tarefa concluída é marcada `[X]` no `tasks.md`. |

Como isso aparece na prática:

- **Rastreabilidade.** Requisitos têm número (`FR-230a`, `SC-303`) e aparecem nas tarefas, nos
  comentários do código e nos testes. Dá para ir de uma regra da spec até o teste que a garante.
- **Testes como parte da tarefa.** Pelo Princípio IX, uma tarefa só termina com os testes
  verdes. Regras de negócio puras (XP, doses, junção de dados, código de amizade) ficam num
  módulo sem Android e são testadas isoladamente.
- **Mudanças passam pelos documentos.** Quando o uso real mostrou algo diferente (a regra de 30
  segundos para contar uma música, a troca do Last.fm pelo histórico local, as abas do Diário),
  a mudança entrou primeiro na spec como revisão datada, depois no código.
- **Decisões registradas.** Escolhas técnicas importantes viram ADRs (Architecture Decision
  Records) em [`docs/adr/`](docs/adr/), com contexto, decisão, motivo e alternativas.
- **Constituição versionada.** As regras gerais mudam por emenda, com versão semântica e um
  relatório do impacto (hoje na v1.7.0).

---

## Os documentos do projeto

### Constituição

[`.specify/memory/constitution.md`](.specify/memory/constitution.md), versão 1.7.0. Dezesseis
princípios, entre eles:

| Princípio | Em uma frase |
|---|---|
| I. Desenvolvimento orientado a requisitos | Todo código liga a um requisito com critério de aceite. |
| III. Offline-first | Nada principal depende de internet ou de conta. |
| V. Privacidade local por padrão | O que sai do aparelho sai com consentimento explícito e revogável; diário e remédios nunca saem. |
| VI. Acessibilidade | Alvos de 48 dp, TalkBack, fonte a 200%, contraste verificado por teste. |
| VII e XV. Identidade "caderno de esboços" | Papel com grão, traço de lápis, sem Material Design, sem estética genérica. |
| IX. Testes como critério de conclusão | Tarefa sem teste verde não está pronta. |
| X. Segurança em medicamentos | O app só acompanha o que a pessoa cadastra; nunca recomenda dose nem horário. |
| XI. Gamificação responsável | Recompensa sem culpa, com limites diários. |
| XIV. Entrega via APK instalável | Sem loja e sem distribuição pública. |
| XVI. Bichinho estilo tamagotchi | Escala, movimento e quarto do bichinho. |

Ela também traz o sistema de design (cores, tipografia, espaçamentos, movimento) como norma.

### Especificações

Cada pasta em [`specs/`](specs/) é uma funcionalidade, com o mesmo conjunto de arquivos (`spec.md`,
`plan.md`, `research.md`, `data-model.md`, `contracts/`, `quickstart.md`, `tasks.md`,
`checklists/`):

| Spec | O que cobre | Situação |
|---|---|---|
| [001 — Diário Jaque](specs/001-diario-jaque-app/spec.md) | O app base: Início, remédios, água, refeições, diário, catálogo de obras, XP e bichinho | Implementada (150 de 152 tarefas; as 2 abertas são validações no aparelho) |
| [002 — Bichinho tamagotchi](specs/002-bichinho-tamagotchi/spec.md) | Quarto em pixel art de dia e de noite, coleção de 13 bichinhos, decoração, desenhos de referência, créditos | Implementada (56 de 63; as abertas são polimento e validações) |
| [003 — Busca online e Música](specs/003-busca-online-musica/spec.md) | Busca no TMDB, aba Música com histórico contado no aparelho, consentimento por serviço | Implementada (82 de 82) |
| [004 — Conta e amizades](specs/004-conta-amizades/spec.md) | Login Google opcional, amizades, o que a amiga vê, sincronização | MVP implementado (41 de 60: login e amizades); faltam o que a amiga vê e a sincronização |

### Decisões de arquitetura

[`docs/adr/`](docs/adr/) tem 15 ADRs, por exemplo: interface sem Material (0002), domínio puro em
Kotlin (0004), lembretes com AlarmManager (0005), pixel art desenhada em Canvas (0009), música sem
Last.fm (0013), conta e amizades sem servidor próprio (0014) e o banco v5 com `sync_ref` (0015).

### Outros

- [`docs/design-review.md`](docs/design-review.md): revisão de design contra a constituição.
- [`docs/validation/`](docs/validation/): registros de validação das versões.
- [`art/README.md`](art/README.md): origem, autoria e licença de cada arte externa.
- [`.claude/skills/`](.claude/skills/) e [`.specify/`](.specify/): os comandos do Spec Kit e os
  modelos de documento usados para gerar tudo isso.

---

## Arquitetura

Três módulos Gradle:

| Módulo | Papel |
|---|---|
| `:domain` | Regras puras em Kotlin, sem Android: XP e níveis, doses, água, filtros, contagem de músicas, primeiro artista, código de amizade, junção de dados, câmera e escala do quarto. Testado com JUnit 5. |
| `:app` | O aplicativo Android: telas em Jetpack Compose, banco Room, preferências em DataStore, notificações, leitura do player de música e acesso à nuvem. |
| `:lint-rules` | Regras de lint próprias que barram o que a constituição proíbe: valores visuais fora do design system, fontes proibidas, itálico em serifa e imports do Material. |

Dentro de `:app`:

- `core/theme`: o design system próprio (sem Material): paleta e cores por tela, tipografia,
  formas com contorno de lápis, componentes (cartões, botões, menus suspensos, campos, folhas),
  desenhos de referência e névoa de fundo.
- `core/database`: Room, banco na versão 5, com migrações escritas à mão e testadas (nunca
  destrutivas, Princípio IV); triggers do SQLite mantêm a tabela `sync_ref` para a
  sincronização.
- `core/data`, `core/listening`, `core/online`, `core/cloud`: repositórios, histórico de músicas,
  serviços online e conta. Só `core/cloud` conhece o Firebase, e um teste de arquitetura garante
  isso.
- `feature/*`: uma pasta por tela, cada uma com seu ViewModel.
- `di/AppContainer.kt`: injeção de dependências manual, sem framework.

---

## Tecnologias

- Kotlin 2.5, Jetpack Compose (BOM 2026.12), sem Material Design
- Room 2.8 (SQLite), DataStore, Navigation Compose com rotas tipadas
- Coil 3 para capas, OkHttp e kotlinx.serialization para o TMDB
- Firebase Auth (só Google) e Firestore, com Credential Manager; projeto `cozy-little-corner`,
  região `southamerica-east1`
- Android 8.0 ou mais novo (`minSdk 26`, `targetSdk 35`)
- Testes: JUnit 5, JUnit 4 + Robolectric, Compose UI Test, Roborazzi (capturas de tela), testes
  instrumentados no Android 8, e as regras do Firestore no emulador do Firebase

---

## Como compilar e rodar

Precisa do JDK 17 ou mais novo e do Android SDK (o Android Studio já traz os dois).

```bash
./gradlew :app:assembleDebug
```

O APK sai em `app/build/outputs/apk/debug/cozy-little-corner-<versão>-debug.apk`. A versão fica
em [`app/build.gradle.kts`](app/build.gradle.kts) (`appVersionName`) e sobe a cada APK de teste.

Arquivos opcionais, que ficam só na máquina de quem compila e **nunca vão para o git**:

| Arquivo | Para quê | Sem ele |
|---|---|---|
| `local.properties` com `tmdb.token=...` | Busca de séries e filmes no TMDB | A busca aparece como indisponível |
| `app/google-services.json` | Conta Google e amizades (Firebase) | A conta aparece como "Indisponível nesta versão do app." |
| `keystore.properties` + chave `.jks` | Assinar o build de release (modelo em [`keystore.properties.example`](keystore.properties.example)) | `assembleRelease` falha com mensagem clara |

Para a conta funcionar, a impressão SHA-1 da chave que assina o APK precisa estar cadastrada no
projeto do Firebase, e as regras precisam estar publicadas. O passo a passo está no
[quickstart da spec 004](specs/004-conta-amizades/quickstart.md).

---

## Testes

```bash
# Regras puras, testes do app (Robolectric), capturas de tela e lint
./gradlew :domain:test :app:testDebugUnitTest :app:verifyRoborazziDebug :app:lintDebug

# Gravar as capturas de novo depois de uma mudança visual intencional
./gradlew :app:recordRoborazziDebug

# Testes instrumentados (celular ou emulador conectado)
./gradlew :app:connectedDebugAndroidTest

# Regras do Firestore no emulador local (Node e Java; projeto de demonstração, sem login)
cd firebase && npm install && npm test
```

Além dos testes de comportamento, há testes que verificam a própria constituição: contraste de
todas as cores (inclusive as de cada tela), alvos de toque, fonte a 200%, número de itens antes da
rolagem, ausência de pixel art fora do espaço do bichinho e de bibliotecas de rastreamento.

---

## Estrutura de pastas

```text
.
├── app/                    # aplicativo Android
│   ├── src/main/           # código, recursos, fontes e pixel art
│   ├── src/test/           # testes JVM (Robolectric) e capturas em src/test/snapshots/
│   ├── src/androidTest/    # testes instrumentados
│   └── schemas/            # esquemas do Room de cada versão do banco
├── domain/                 # regras puras em Kotlin
├── lint-rules/             # regras de lint da constituição
├── firebase/               # regras do Firestore e os testes delas
├── specs/                  # as especificações (001 a 004)
├── docs/                   # ADRs, revisão de design, validações
├── art/                    # artes de origem e licenças
├── tools/                  # scripts de arte (ícones, pixel art) e de fontes
├── prints/                 # capturas usadas nas revisões
├── .specify/               # constituição, modelos e scripts do Spec Kit
└── .claude/skills/         # comandos do Spec Kit para o Claude Code
```

---

## Arte e créditos

- Gato: Elthen's Pixel Art Shop. Os outros bichinhos da coleção vêm do pack da ToffeeCraft ou
  foram gerados por IA a pedido da autora; a lista completa está em [`art/README.md`](art/README.md).
- Quarto, móveis e brinquedos: ToffeeCraft (Pet Mobile Pixel Asset Pack), shubibubi (Cozy
  Interior) e Kelano Studio (Cozy Houseplants), nas versões grátis.
- Os quatro desenhos de referência (elfo, galhadas, cabelo coral e lua) foram gerados por IA,
  segundo a autora.
- Fontes: Cormorant Garamond, Nunito Sans e Caveat.
- Dados de obras: [TMDB](https://www.themoviedb.org/). Este produto usa a API do TMDB, mas não é
  endossado nem certificado pelo TMDB.

Os créditos também aparecem dentro do app, em Configurações → Créditos das artes.
