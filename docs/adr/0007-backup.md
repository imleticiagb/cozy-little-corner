# ADR 0007 — Backup

- **Status**: aceita (2026-12-06)
- **Decisão**: backup na nuvem bloqueado; transferência direta entre aparelhos permitida
  (`dataExtractionRules` na API 31+, `requireFlags="deviceToDeviceTransfer"` na API 28–30).
  Na API 26–27, `android:allowBackup` vale `false` por recurso (`values/bools.xml`), pois o
  sistema não separa nuvem de transferência.
- **Motivo**: FR-000f e Princípio V.
