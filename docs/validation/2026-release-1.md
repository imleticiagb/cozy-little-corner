# Validação — release 1 (2026-12-06)

Roteiro de `specs/001-diario-jaque-app/quickstart.md` §5 e portões da constituição. Cada linha
diz como foi verificada: **automático** (teste no `check` ou no emulador), **manual pendente**
(exige aparelho, conta ou rede que o ambiente de desenvolvimento não cobre).

## Portões automáticos

| Verificação | Resultado |
|---|---|
| `./gradlew check` (domínio, Robolectric, Compose UI, lint próprio, 50+ capturas de referência) | passou |
| `./gradlew connectedDebugAndroidTest` no emulador API 37 (esquema, alarmes, ponta a ponta, persistência) | 4/4 passaram |
| Auditoria de acessibilidade em 11 telas, claro e escuro (alvos ≥ 48 dp, nomes, estados, ≤ 7 itens) | passou |
| Fonte 2,0× em 11 telas (capturas `font2x_*`) | nada cortado; ver observação 1 |
| 500 obras: busca reflete cada caractere em < 0,5 s (SC-005) | passou |
| 2 anos de diário: calendário e filtro por dia em < 1 s (SC-006) | passou |
| APK minificado (`assembleSmoke`, R8 + recursos encolhidos): 3.000 eventos aleatórios + link do lembrete | sem falhas; 2,6 MB; abertura a frio 1,5 s (emulador com GPU por software) |

## Roteiro manual (quickstart §5)

| # | Passo | Como foi verificado | Situação |
|---|---|---|---|
| 1 | Primeira abertura | `HomeScreenTest`, `EndToEndTest` | automático |
| 2 | Atalho +200 ml | `HomeScreenTest.waterShortcutIsOneTapAndDoseIsTwoTaps` | automático |
| 3 | Troca entre áreas | `NavigationTest` | automático |
| 4 | Remover animações do sistema | `ReducedMotionTest`; emulador rodou com escala de animação 0 | automático |
| 5 | Medicamento seg/qui + XP | `WellnessRepositoriesTest`, `WellnessScreensTest` | automático |
| 6 | Dia fora da frequência | `WellnessRepositoriesTest.weekdayFrequency` | automático |
| 7 | Sequência de água | `WellnessScreensTest.waterScenarios` | automático |
| 8 | Notificação com o app fechado e offline | agendamento real: `ReminderSchedulerTest` (emulador) | **manual pendente**: ver a notificação chegar e abrir o lembrete |
| 9 | Calendário com ponto e filtro | `MediaAndDiaryScreensTest` | automático |
| 10 | Alimentar 2× em 5 min | `SelfCareRepositoryTest`, `HouseScreensTest` | automático |
| 11 | Capa da galeria e original apagado | cópia privada: `MediaAndDiaryRepositoriesTest` | **manual pendente**: escolher a foto pelo seletor do Android |
| 12 | Capa por link online e offline | — | **manual pendente** (rede) |
| 13 | Busca e filtros combinados | `MediaAndDiaryScreensTest` | automático |
| 14 | Tema escuro persiste | `NavigationTest`, `PersistenceTest` | automático |
| 15 | Fonte do sistema no máximo | `FontScaleScreenshotTest` | automático (observação 1) |
| 16 | Forçar parada e reiniciar o aparelho | reabrir banco: `PersistenceTest`; reagendar: `RescheduleReceiver` | **manual pendente**: reinício real do aparelho |
| 17 | Excluir refeição e desfazer | `WellnessRepositoriesTest.mealXpLimitAndUndo` | automático |
| 18 | `bmgr backupnow` sem envio à nuvem | regras em `data_extraction_rules.xml` | **manual pendente** (exige conta Google no aparelho) |

## Pendências para fechar a entrega

1. **Emulador API 26** (minSdk): a imagem de sistema não está instalada; `connectedDebugAndroidTest`
   rodou só na API 37.
2. **APK de release assinado**: exige um keystore criado por você (a senha é sua). Depois:
   `./gradlew assembleRelease`.
3. **Passos 8, 11, 12, 16 e 18** acima, num aparelho ou emulador com interação humana.

## Observações

1. Com fonte 2,0×, o aviso fixo de Medicamentos (FR-016, sempre visível) ocupa mais da metade da
   tela; a lista continua rolável. Se incomodar, a spec pode permitir um aviso resumido fixo
   com o texto completo logo abaixo.
2. A arte foi desenhada em vetor seguindo `art/README.md`; uma revisão por ilustradora pode
   refinar o traço sem mudar nomes de arquivo nem âncoras.
