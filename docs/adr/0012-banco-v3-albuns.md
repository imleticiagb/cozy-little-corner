# ADR 0012 — Migração 2 → 3: sinopse das obras e tabela de álbuns

- **Status**: aceita (2026-12-09)
- **Decisão**: `MIGRATION_2_3` escrita à mão e só aditiva: `media_item` ganha `synopsis` e
  `tmdb_ref` (nulos nas obras existentes) e é criada a tabela `album` com índices em
  `title_normalized` e `artist_normalized`. Esquema `3.json` exportado e testado com
  `MigrationTestHelper`.
- **Motivo**: Princípio IV; spec 003 FR-213, FR-222, FR-225.
- **Alternativas rejeitadas**: `AutoMigration` (o projeto mantém migrações à mão desde a 1 → 2);
  guardar a sinopse dentro de "Observações" (o spec pede campo separado).
