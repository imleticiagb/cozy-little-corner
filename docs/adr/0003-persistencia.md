# ADR 0003 — Persistência

- **Status**: aceita (2026-12-06)
- **Decisão**: Room (KSP) com esquema exportado em `app/schemas/`, datas ISO em `TEXT`, enums
  por nome, escritas compostas em `withTransaction`; DataStore Preferences para tema, meta de
  água, bichinho ativo e marcadores. Proibido `fallbackToDestructiveMigration`.
- **Motivo**: Princípio IV (atomicidade e migrações testadas) e telas reativas com `Flow`.
