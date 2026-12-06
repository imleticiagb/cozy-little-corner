# ADR 0002 — Interface sem Material

- **Status**: aceita (2026-12-06)
- **Decisão**: só `compose.ui`, `compose.foundation` e `compose.animation`. Nenhuma dependência
  `material*`. Design system próprio (`SketchbookTheme`) com tokens via `CompositionLocal`,
  indicação de toque própria (halo de moonlight) e folhas/calendário próprios.
- **Motivo**: Princípios VIII e XV proíbem Roboto, pílulas e ripple do Material.
- **Verificação**: a regra de lint `MaterialImport` falha o build se algum import
  `androidx.compose.material*` aparecer.
