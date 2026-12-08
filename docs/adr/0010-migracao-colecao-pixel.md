# ADR 0010 — Migração 1 → 2: coleção em pixel art e quarto

- **Status**: aceita (2026-12-08)
- **Decisão**: `MIGRATION_1_2` escrita à mão. `pet_state` é recriada sem as colunas de roupa
  (o SQLite do API 26 não tem `DROP COLUMN`), copiando todos os demais campos; as linhas
  11–13 entram bloqueadas. `pet_id` continua sendo a posição na coleção, então o bichinho
  ativo e os nomes passam para o bichinho da mesma posição. Em `unlocked_item`, os ids antigos
  de decoração e de roupa são trocados pelos 24 itens do quarto (`RoomCatalog.legacyIds`),
  `kind` vira `ROOM`, a posição da decoração colocada é convertida da cena quadrada antiga
  para o quarto (`RoomBounds.fromLegacySquare`, e `clamp(WALL)` para itens de parede) e os
  itens vindos de roupas ficam guardados. `xp_grant` não é tocada.
- **Motivo**: Princípio IV (nenhum dado perdido) e spec 002 (FR-119a, FR-123, FR-124a).
- **Alternativas rejeitadas**: manter as colunas de roupa sem uso (deixa lixo no esquema);
  migração destrutiva (proibida); ids novos para os bichinhos (quebraria `active_pet_id`).
