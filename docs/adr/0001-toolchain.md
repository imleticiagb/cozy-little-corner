# ADR 0001 — Toolchain e versões

- **Status**: aceita (2026-12-06)
- **Contexto**: o plano pedia Kotlin 2.0+, `compileSdk 35`, `minSdk 26`, `targetSdk 35`.
- **Decisão**: Gradle 9.9.3, AGP 9.5.3 (Kotlin embutido no AGP), Kotlin 2.5.0, KSP 2.3.15,
  Compose BOM 2026.12.00 e demais versões fixadas em `gradle/libs.versions.toml`.
  `minSdk 26` e `targetSdk 35` mantidos. **`compileSdk` passou a 37.2**: as versões estáveis
  atuais de Core, Activity, Lifecycle e Compose recusam compilar contra a API 35. `compileSdk`
  só define quais APIs o código pode chamar; o comportamento em execução continua definido pelo
  `targetSdk 35`.
- **Alternativas**: fixar bibliotecas antigas compatíveis com a API 35 (rejeitado: versões
  defasadas de Compose e Room, sem correções recentes).
- **Consequências**: o SDK local precisa de `platforms;android-37.2`. Bytecode alvo Java 17;
  o ambiente roda JDK 21.
