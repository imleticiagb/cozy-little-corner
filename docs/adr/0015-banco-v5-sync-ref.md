# ADR 0015 — Banco v5: `sync_ref` e sincronização com o Room como fonte da verdade

- **Status**: aceita (2026-12-10), spec 004.
- **Contexto**: a sincronização opcional precisa dar a mesma identidade a um registro em dois
  aparelhos e não pode trazer de volta o que foi apagado; as telas não podem passar a depender
  da rede.
- **Decisão**:
  - O Room continua sendo a fonte da verdade. Uma tabela nova, `sync_ref` (`MIGRATION_4_5`), liga
    cada registro sincronizável (`kind`, `local_id`) a um `sync_id` (UUID ou chave natural), com
    `updated_at` e `deleted` (tombstone).
  - Triggers do SQLite (`SyncTriggers`) mantêm `sync_ref` a cada escrita, com ou sem conta, venha
    ela de onde vier (repositórios, decaimento, limpeza). Quando a sincronização aplica uma mudança
    vinda da nuvem, ela regrava o `updated_at` da referência com o valor remoto.
  - Diário e medicamentos não têm `kind`; não há caminho de código que os leve à nuvem.
  - Ao ligar a sincronização, a primeira junção usa `MergeRule` (vence o `updatedAt` maior); depois,
    cada mudança vai para a nuvem e a fila offline fica com o SDK do Firestore.
- **Motivo**: nenhuma tabela antiga muda; exclusões feitas antes de ligar a sincronização ficam
  registradas.
- **Alternativas rejeitadas**: coluna `sync_id` em cada tabela (migração ampla); Firestore como
  fonte da verdade (quebraria o offline sem conta); outbox próprio (mesmo efeito da fila do SDK).
