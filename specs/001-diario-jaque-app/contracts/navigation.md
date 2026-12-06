# Contrato: navegação

Rotas tipadas (`@Serializable`) do Navigation Compose. Áreas principais na barra inferior
(FR-005): **Início**, **Séries**, **Diário**, **Casinha** — cada uma com rótulo em texto e ícone,
alvo ≥ 48 × 48 dp. Transição entre áreas: crossfade 300 ms, sem deslize (FR-008); com redução de
movimento, troca instantânea.

| Rota | Argumentos | Origem | Requisitos |
|---|---|---|---|
| `Home` | — | barra | FR-001–FR-007 |
| `Settings` | — | ícone no cabeçalho da Início | FR-009 |
| `Medications` | `date: String?` (ISO; padrão hoje) | item do resumo | FR-010–FR-017 |
| `MedicationEdit` | `id: Long?` | Medications | FR-010, FR-010a |
| `Water` | `date: String?` | item do resumo | FR-020–FR-025 |
| `WaterHistory` | — | Water | FR-025 |
| `Meals` | `day: String?` | item do resumo | FR-030–FR-032 |
| `MealEdit` | `id: Long?` | Meals | FR-030, FR-031 |
| `Media` | — | barra ("Séries") | FR-033–FR-041 |
| `MediaEdit` | `id: Long?` | Media | FR-033–FR-038 |
| `Diary` | `day: String?`, `filter: String?` | barra; atalho da Início | FR-050–FR-058 |
| `DiaryEntryEdit` | `id: Long?`, `type: String` | Diary; notificação | FR-050–FR-053 |
| `House` | — | barra; atalho e cartão do bichinho | FR-060–FR-062 |
| `PetCollection` | — | House | FR-067, FR-068 |
| `Wardrobe` | — | House | FR-069, FR-070 |
| `Decorate` | — | House | FR-071, FR-072 |

Folhas (não são rotas): `SketchCalendarSheet` (Diary, FR-057/058), seletor de tipo de refeição,
confirmação de exclusão, `UndoBar`.

## Deep link

`diariojaque://diary/entry/{id}` → `DiaryEntryEdit(id)`; usado pelo `PendingIntent` da
notificação de lembrete (FR-051d). Entrada inexistente (excluída) abre `Diary` sem erro.

## Atalhos da Início (FR-006)

| Atalho | Efeito |
|---|---|
| +200 ml | `WaterRepository.add(today, 200)` sem sair da Início |
| Escrever no diário | navega para `DiaryEntryEdit(id = null, type = NOTE)` |
| Visitar a Casinha | navega para `House` |

## Regras de pilha

- Trocar de área pela barra restaura o estado salvo da área (`saveState/restoreState`) e não
  empilha destinos repetidos (`launchSingleTop`).
- Voltar de uma área diferente de Início leva à Início; voltar na Início fecha o app.
