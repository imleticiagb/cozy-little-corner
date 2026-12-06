# ADR 0005 — Lembretes com AlarmManager

- **Status**: aceita (2026-12-06)
- **Decisão**: `setExactAndAllowWhileIdle` quando o sistema permite alarmes exatos; senão
  `setWindow` de 10 min. Receivers reagendam após reinício, troca de hora/fuso e atualização.
  Permissão de notificação pedida só no primeiro lembrete com hora.
- **Motivo**: funciona offline e com o app fechado, sem servidor (FR-051a).
- **Consequência**: no Android 14+ o alarme exato vem negado por padrão; a tolerância de até
  10 min está registrada na spec (FR-051a).
