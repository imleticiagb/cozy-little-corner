# ADR 0008 — Release, R8 e assinatura

- **Status**: aceita (2026-12-06)
- **Decisão**: release com `isMinifyEnabled` e `isShrinkResources`; regras próprias só para
  rotas `@Serializable` e enums persistidos por nome. Assinatura lida de `keystore.properties`
  (fora do git); sem ele, `assembleRelease` falha com mensagem clara e nunca usa a chave de
  debug.
- **Motivo**: Princípio XIV (APK instalável e reproduzível).
