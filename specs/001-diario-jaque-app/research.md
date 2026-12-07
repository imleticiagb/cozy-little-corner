# Research: Diário Jaque — decisões técnicas (Fase 0)

Todas as incertezas do Technical Context estão resolvidas abaixo. Cada decisão marcada com
**ADR** deve virar um arquivo em `docs/adr/` na fatia 0 (Princípio XIII).

## R1. Versões e toolchain — ADR

- **Decision**: Kotlin 2.x com plugin `org.jetbrains.kotlin.plugin.compose`; AGP estável que
  suporte `compileSdk 35`; Gradle Wrapper fixado; JDK toolchain 17; `minSdk 26`,
  `targetSdk 35`. Todas as versões ficam em `gradle/libs.versions.toml`, fixadas na versão
  estável mais recente disponível na fatia 0 (nenhuma versão dinâmica `+`).
- **Rationale**: o pedido fixa Kotlin 2.0+ e SDKs 26/35; o ambiente local tem JDK 21 e
  `platforms/android-35`. O catálogo central evita versões divergentes.
- **Alternatives considered**: fixar números de versão neste documento (rejeitado: ficariam
  desatualizados até a implementação); `minSdk 24` (rejeitado: `java.time` nativo e
  `Modifier.blur` parcial pedem 26+).
- **Consequências**: `targetSdk 35` impõe edge-to-edge → `enableEdgeToEdge()` e `WindowInsets`
  em todas as telas. O primeiro `./gradlew` baixa o Gradle e dependências (rede só no
  ambiente de desenvolvimento).

## R2. UI sem Material — ADR

- **Decision**: usar somente `compose.ui`, `compose.foundation`, `compose.animation`. Nenhuma
  dependência `material`, `material3` ou `material-icons`. O design system próprio
  (`SketchbookTheme`) expõe tokens por `CompositionLocal` (`LocalPaperPalette`,
  `LocalSketchTypography`, `LocalSketchShapes`, `LocalSketchSpacing`, `LocalSketchMotion`,
  `LocalReducedMotion`) e componentes próprios: `PaperSurface`, `PencilStrokeCard`,
  `IrregularMossButton`, `QuietTextButton`, `SketchTextField`, `SketchTimeField`,
  `SketchDateField`, `SketchCheckbox`, `FilterTag`, `SketchBottomBar`, `SketchSheet`,
  `SketchCalendarSheet`, `VignetteImage`, `PencilCircleReveal`, `MoonRating`, `WatercolorFill`,
  `SoftMeter`, `NightEmptyState`, `UndoBar`, `SketchIcon`.
- **Rationale**: Princípios VIII e XV proíbem Roboto, pílulas e padrões do Material; sem a
  dependência, nada do Material vaza por engano.
- **Alternatives considered**: Material 3 com tema sobrescrito (rejeitado: ripple, tipografia
  padrão e formas pílula aparecem em componentes internos como `DatePicker` e `ModalBottomSheet`).
- **Consequências**: indicação de toque própria (`MoonlightHaloIndication`, 250 ms
  ease-in-out) substitui o ripple; folhas modais e calendário são construídos sobre
  `Dialog`/`Popup` + `AnchoredDraggable` do foundation.

## R3. Fontes empacotadas

- **Decision**: gerar os 5 arquivos estáticos pedidos a partir das fontes variáveis OFL do
  repositório oficial Google Fonts (`CormorantGaramond[wght]`, `CormorantGaramond-Italic[wght]`,
  `NunitoSans[YTLC,opsz,wdth,wght]`, `Caveat[wght]`) com `fonttools varLib.instancer`
  (wght 500, 500 itálico, 400, 600, 400). Arquivos + `OFL.txt` versionados em
  `app/src/main/res/font/` e `app/src/main/assets/licenses/`.
- **Rationale**: arquivos estáticos garantem o peso exato em todas as APIs ≥ 26 (fontes
  variáveis só têm eixos ajustáveis via `FontVariation` na API 26+, com suporte irregular).
- **Alternatives considered**: Downloadable Fonts (proibido: depende de rede e Play
  Services); fontes variáveis diretas (rejeitado pelo risco de peso errado em aparelhos
  antigos).

## R4. Persistência — ADR

- **Decision**: Room com KSP, `exportSchema = true`, esquema em `app/schemas/`; datas como
  `TEXT` ISO (`YYYY-MM-DD`), horas `HH:MM`, instantes como `INTEGER` epoch ms via
  `TypeConverter`s; DAOs retornam `Flow` para leitura e `suspend` para escrita; operações
  compostas em `withTransaction`. DataStore Preferences para tema, meta de água, bichinho
  ativo e marcador de seed. Proibido `fallbackToDestructiveMigration`.
- **Rationale**: Princípio IV (atomicidade, migrações) e reatividade para telas ao vivo.
- **Alternatives considered**: SQLDelight (bom, mas Room tem `MigrationTestHelper` e é o padrão
  AndroidX); tudo em DataStore (inadequado para consultas por data).
- **Detalhe**: "dia efetivo" do diário (`effective_date = date ?: created_date`) é gravado em
  coluna própria com índice, para o calendário e o filtro por dia (SC-006).

## R5. Gamificação em módulo puro — ADR

- **Decision**: `:domain` (Kotlin/JVM) contém `XpPolicy` (tabela de XP e limites do FR-063),
  `LevelCalculator` (1 + ⌊XP/100⌋), `UnlockCatalog` (bichinhos a cada 150 XP, roupas por nível,
  decoração a cada 200 XP), `PetDecay` (−5 a cada 3 h completas, piso 50, ignora relógio
  retroativo) e `CareAction` (efeitos +25/+20/+5/+30/+20, teto 100). Funções puras que recebem
  o estado e o histórico de concessões do dia e devolvem uma `RewardDecision`.
- **Rationale**: Princípio II (regras separadas da UI) e IX (testes unitários isolados).
- **Alternatives considered**: regras dentro do `SelfCareRepository` (rejeitado: mistura I/O
  com regra e dificulta testes de borda).

## R6. Concessão de XP idempotente e atômica

- **Decision**: tabela `xp_grant` com `UNIQUE(source, source_key)`. Cada ação de hábito executa,
  na mesma transação Room: (1) a escrita do hábito; (2) a consulta das concessões do dia;
  (3) `XpPolicy.decide(...)`; (4) inserção em `xp_grant` se concedido; (5) atualização de
  desbloqueios. XP total = `SUM(amount)`. Chaves: dose `dose:{medId}:{date}:{HH:MM}`; refeição
  `meal:{mealId}`; diário `diary-create:{id}` / `diary-done:{id}` / `item-done:{itemId}`; água
  `water:{date}:{n}` (n = 1..4); cuidado `care:{type}:{epochMinute}`.
- **Rationale**: FR-064 (sem XP duplicado, nunca removido) e Princípio IV (atomicidade).
- **Alternatives considered**: contador de XP em uma linha (rejeitado: não permite saber o que
  já foi recompensado nem aplicar limites por tipo).

## R7. Decaimento do bichinho sem segundo plano

- **Decision**: cada `pet_state` guarda `decay_anchor_at`. No `ON_START` do processo
  (`ProcessLifecycleOwner`) o app aplica `PetDecay.apply(state, now)` a todos os bichinhos
  desbloqueados: passos = ⌊(now − anchor) / 3 h⌋; indicadores −5 × passos com piso 50; anchor
  avança passos × 3 h (preserva o resto). Se `now < anchor`, nada muda e o anchor é reajustado
  para `now`.
- **Rationale**: atende à clarificação de 2026-12-05 sem WorkManager; não perde frações de
  tempo entre aberturas.
- **Alternatives considered**: WorkManager periódico (rejeitado pelo pedido e por bateria).

## R8. Lembretes com notificação — ADR

- **Decision**: `AlarmManager.setExactAndAllowWhileIdle` quando `canScheduleExactAlarms()`;
  caso contrário, `setWindow` com janela de 10 min. `PendingIntent` com `requestCode = entryId`.
  `BootReceiver` (`BOOT_COMPLETED`, `TIME_SET`, `TIMEZONE_CHANGED`, `MY_PACKAGE_REPLACED`)
  reagenda os lembretes futuros não concluídos. Canal "Lembretes" com importância padrão.
  `POST_NOTIFICATIONS` (API 33+) pedido ao salvar o primeiro lembrete com hora (FR-051c). Toque
  abre `diariojaque://diary/entry/{id}`.
- **Rationale**: funciona offline e com o app fechado (FR-051a) sem servidor.
- **Alternatives considered**: WorkManager (não garante horário); `USE_EXACT_ALARM` (reservado
  pela Play a apps de alarme/calendário).
- **Consequência**: em Android 14+ o alarme exato vem negado por padrão; a tela do lembrete
  oferece, sem insistir, abrir o ajuste "Alarmes e lembretes"; sem ele, a tolerância é ≤ 10 min.

## R9. Capas — ADR

- **Decision**: galeria via Photo Picker (`PickVisualMedia`, sem permissão de armazenamento;
  em aparelhos sem ele, a AndroidX cai para `ACTION_OPEN_DOCUMENT`). A imagem é reduzida para
  no máximo 1080 px no lado maior, comprimida em WebP/JPEG e copiada para
  `filesDir/covers/{uuid}.webp`; o arquivo antigo é apagado ao trocar a capa ou após a limpeza
  de uma obra excluída. Links: só `http`/`https`, carregados pelo Coil 3 com cache de disco de
  50 MB em `cacheDir/image_cache`; `placeholder`/`error`/`fallback` = ilustração em grafite.
  A vinheta radial é aplicada pelo composable `VignetteImage` (máscara `BlendMode.DstIn` em
  camada offscreen), valendo também para a ilustração substituta.
- **Rationale**: clarificação de 2026-12-05; vinheta em Compose evita duplicar a
  transformação em cache e cobre o fallback.
- **Alternatives considered**: `Transformation` do Coil (rejeitado: não se aplica ao fallback e
  multiplica variantes no cache).
- **Consequência**: `network_security_config` permite HTTP sem TLS (ver Complexity Tracking).

## R10. Backup — ADR

- **Decision**: `android:allowBackup="true"` com `dataExtractionRules` (API 31+) contendo
  `<cloud-backup>` excluindo tudo e `<device-transfer>` incluindo banco, DataStore e
  `files/covers`. Para API 28–30, `fullBackupContent` com `<include requireFlags=
  "deviceToDeviceTransfer">`. Em API 26–27 não há como separar nuvem de transferência, então o
  backup fica excluído (os dados ficam só no aparelho).
- **Rationale**: FR-000f e Princípio V.

## R11. Navegação e movimento

- **Decision**: Navigation Compose com rotas `@Serializable`; transições `fadeIn/fadeOut`
  `tween(300)` entre áreas; entrada de tela 450 ms ease-out com fade + 8 dp + `Modifier.blur`
  (só API 31+; abaixo, só fade + subida). `LocalReducedMotion` lê
  `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` e observa mudanças; quando ativo, todas as
  specs de animação viram `snap()` ou fade ≤ 150 ms sem deslocamento nem desfoque.
- **Rationale**: FR-008, Sistema de Design (Movimento), Princípio VI.

## R12. Formas irregulares determinísticas

- **Decision**: `PencilPath` gera contornos com tremor a partir de um `seed` estável (id do
  elemento) usando ruído de valor 1D; amplitude 0,6–1,0 dp. O mesmo seed produz o mesmo `Path`
  (testável em teste unitário e em captura de tela).
- **Rationale**: Sistema de Design (bordas de lápis determinísticas).

## R13. Grão de papel

- **Decision**: textura de ruído 256×256 em `res/drawable-nodpi/paper_grain.webp` (grayscale),
  desenhada em `Modifier.paperGrainTexture(alpha = 0.04f)` via `ImageShader` com
  `TileMode.Repeated`; alfa travado entre 0,03 e 0,05 por `require`.
- **Alternatives considered**: ruído gerado em runtime (custo de CPU a cada frame/alocação).

## R14. Ilustrações (bichinhos, roupas, decoração, cenas vazias, ícones)

- **Decision**: ilustrações vetoriais autorais desenhadas em SVG em `art/` (fonte versionada),
  convertidas para VectorDrawable em `res/drawable/`. Cada bichinho define âncoras normalizadas
  (`head`, `neck`, `body`) para sobrepor roupas. Ícones: traço 1,5 dp, `strokeLineCap="round"`,
  sem preenchimento (exceto estado ativo). Cada lote de arte passa por revisão visual contra o
  Sistema de Design antes de entrar no build (Princípio XII proíbe arte provisória no release).
- **Risco**: produção de 10 bichinhos + 24 itens + cenas é o maior esforço não técnico. Mitigação:
  a fatia 3 entrega o bichinho 1 com arte final; os demais entram por fatia, e o catálogo
  (`UnlockCatalog`) já existe com todos os nomes, sem arte provisória.

## R15. Injeção de dependências

- **Decision**: DI manual com `AppContainer` criado no `Application`, e `ViewModelProvider.Factory`
  por tela.
- **Rationale**: app pequeno, um processo; evita KAPT/Hilt e acelera o build.
- **Alternatives considered**: Hilt (overhead de build e configuração sem ganho aqui); Koin (DI
  por reflexão/runtime, erros só em execução).

## R16. Testes e verificação estática

- **Decision**:
  - `:domain`: JUnit 5, cobrindo XP, limites, cooldown, níveis, desbloqueios, decaimento,
    agenda de medicamentos, filtros e normalização de texto.
  - `:app` local (Robolectric): DAOs com banco em memória, repositórios (transações e
    idempotência), ViewModels, UI Compose (`createComposeRule`) com checagens de alvo ≥ 48 dp e
    semântica, Roborazzi para capturas em tema claro/escuro e fonte 2,0×, teste de contraste dos
    pares de tokens (Princípio IX).
  - `androidTest`: `MigrationTestHelper`, agendamento de alarmes, persistência após
    `ActivityScenario.recreate()` e reabertura do banco, fluxo de ponta a ponta. Rodam com o
    Test Orchestrator (`clearPackageData`), para cada teste começar com o app limpo.
  - Robolectric: `waitUntil` do Compose mede o relógio virtual; os testes usam espera em tempo
    real (`awaitCondition`) para fluxos do Room e do DataStore.
  - `:lint-rules`: detectores `DesignTokenLiteral` (`Color(0x…)`, `Color.White/Black`,
    `FontFamily.Default`, literais `.dp`/`.sp` fora de `core/theme`), `MaterialImport`
    (imports `androidx.compose.material*`), `ForbiddenFont` (Roboto/Inter/Montserrat).
    `lint { warningsAsErrors = true; abortOnError = true }` no `check`.

## R17. Release, R8 e assinatura — ADR

- **Decision**: `release` com `isMinifyEnabled = true`, `isShrinkResources = true`,
  `proguard-android-optimize.txt` + `proguard-rules.pro`. Room, Coroutines, Coil e
  kotlinx.serialization trazem regras de consumidor; `proguard-rules.pro` só acrescenta regras
  para as rotas `@Serializable` da navegação e para os `enum`s persistidos por nome. Assinatura
  via `keystore.properties` (fora do git; modelo em `keystore.properties.example`); sem ele, o
  build de release falha com mensagem clara (nunca assina release com a chave de debug).
- **Rationale**: Princípio XIV (APK instalável e reproduzível).
- **Validação**: teste de fumaça do APK minificado para pegar regras R8 faltantes. Como a
  chave de release é da pessoa dona do app, o teste usa o tipo de build `smoke` (cópia do
  release, assinada com a chave de debug e com pacote `com.diariojaque.smoke`), que nunca é
  distribuído.

## R18. Virada do dia e fuso

- **Decision**: `TodayProvider` expõe `Flow<LocalDate>` usando `java.time.Clock` injetável;
  emite de novo ao `ON_START` e em `ACTION_DATE_CHANGED`/`TIME_SET`/`TIMEZONE_CHANGED`
  (receiver registrado enquanto o app está visível). Testes usam `Clock.fixed`.
- **Rationale**: edge case "Virada do dia" e limites diários de XP.

## R19. Busca e filtros do catálogo

- **Decision**: coluna `title_normalized` (NFD sem diacríticos, minúsculas) atualizada em toda
  escrita; consulta `LIKE '%' || :q || '%'` combinada a filtros em SQL (categorias e status com
  `IN`, favorito com `=`); o texto da busca é normalizado pela mesma função de `:domain`.
- **Rationale**: SC-005 com 500 obras sem FTS; mesma normalização na escrita e na leitura.
- **Alternatives considered**: FTS4 (desnecessário para títulos curtos e 500 itens).
