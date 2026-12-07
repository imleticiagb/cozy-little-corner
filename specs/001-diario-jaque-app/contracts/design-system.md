# Contrato: design system (`app/core/theme`)

Os valores vêm da seção "Sistema de Design (Normativo)" da constituição v1.1.0 e **não** são
repetidos aqui. Este contrato fixa os nomes públicos e o comportamento verificável.

## Tokens

```kotlin
@Immutable data class PaperPalette(
    val background: Color, val surface: Color, val surfaceMuted: Color, val divider: Color,
    val borderDecorative: Color, val textPrimary: Color, val textSecondary: Color,
    val accent: Color, val accentText: Color, val selected: Color, val info: Color,
    val glow: Color, val primaryButton: Color, val onPrimaryButton: Color,
    val boundaryIndicator: Color, val grainAlpha: Float, val isDark: Boolean)

val LightPaperPalette: PaperPalette   // background = paper, textPrimary = charcoal, …
val DarkPaperPalette: PaperPalette    // background = charcoal, surface = moss, text = moonlight
```

- `accentText` no tema escuro **não existe como cor de texto**: o lint e o teste de contraste
  rejeitam seu uso em `Text` quando `isDark` (FR-009a).
- `SketchTypography`: `display39`, `display31`, `title25`, `body16`, `label13`, `note20`
  (Cormorant 500 / Nunito 400 / Nunito 600 +0,02em / Caveat 400).
- `SketchShapes`: `card16`, `field12`, `button10Irregular(seed)`.
- `SketchSpacing`: base 8 dp; `screenHorizontal = 24.dp`; `sectionMin = 32.dp`,
  `sectionMax = 48.dp`.
- `SketchMotion`: `screenEnter (450 ms ease-out)`, `press (250 ms)`, `reveal (600 ms)`,
  `loadingCycle (1600 ms)`, `tabCrossfade (300 ms)`; todos devolvem `snap()` quando
  `LocalReducedMotion.current`.

## Componentes públicos

| Componente | Contrato verificável |
|---|---|
| `SketchbookTheme(themeMode)` | provê tokens; fundo com grão 3–5% |
| `PaperSurface` | fundo do tema + `paperGrainTexture`; nunca `#FFF`/`#000` |
| `PencilStrokeCard(seed)` | raio 16 dp, sombra 0/8/24 dp charcoal 10%, borda 1 dp; destaque = traço irregular determinístico |
| `IrregularMossButton(seed)` | raio 10 dp irregular, fundo moss, texto paper (8,49:1), alvo ≥ 48 dp, halo moonlight 250 ms |
| `QuietTextButton` | ação secundária, texto moss-2/moonlight, alvo ≥ 48 dp |
| `SketchTextField` | raio 12 dp, fundo paper-3, linha inferior moss-2 (≥ 3:1), erro com texto + ícone |
| `SketchTimeField` / `SketchDateField` | seletores próprios, sem Material; anunciam valor ao TalkBack |
| `SketchCheckbox` | estado por forma (traço de lápis) + texto para leitor de tela |
| `FilterTag(selected)` | fundo blush quando selecionado + marca de forma; nunca pílula |
| `SketchBottomBar` | 4 destinos com ícone + rótulo; selecionado por traço + peso, não só cor |
| `SketchCalendarSheet(month, markedDays)` | grade mensal, navegação de mês, ponto blush + descrição "tem registros" |
| `VignetteImage(model, fallback)` | máscara radial em imagem e fallback |
| `PencilCircleReveal(active)` | 600 ms, uma vez, traço circular + preenchimento coral; em repouso não guarda coral (estado pela forma do conteúdo) |
| `SketchScreen(title, …)` | cabeçalho, margens de 24 dp, entrada com fade/subida/desfoque; expõe `VisibleListItems` para a auditoria do SC-009 |
| `MoonRating(value)` | 5 luas; vazada/preenchida; "avaliação N de 5" |
| `WatercolorFill(fraction)` | mancha de aquarela que se preenche suavemente; cheia acima de 100% |
| `SoftMeter(label, value)` | indicador 0–100 com número em texto |
| `NightEmptyState(phrase)` | fundo charcoal, ilustração moonlight, frase Caveat |
| `UndoBar` | "Desfazer" por ≥ 5 s, alvo ≥ 48 dp |

## Testes obrigatórios do design system

1. Cada token de cor tem o hex exato da constituição.
2. Todo par texto/fundo declarado nos dois temas tem contraste ≥ 4,5:1 (cálculo WCAG).
3. Nenhum token é `#000000` ou `#FFFFFF`.
4. `PencilPath(seed)` é determinístico.
5. Capturas Roborazzi de cada componente em claro, escuro e fonte 2,0×.
