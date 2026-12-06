# ADR 0004 — Regras em módulo Kotlin puro

- **Status**: aceita (2026-12-06)
- **Decisão**: `:domain` (Kotlin/JVM, sem Android) contém XP, níveis, desbloqueios, decaimento,
  agenda de medicamentos, regras de água, filtros e normalização de texto. O
  `SelfCareRepository` só coordena a escrita de XP e desbloqueios.
- **Motivo**: Princípio II (regras separadas da UI e da persistência) e IX (testes rápidos e
  isolados). Um repositório único para todos os dados foi rejeitado por concentrar
  responsabilidades demais.
