# Quickstart: validar a feature 002

Pré-requisitos e comandos de build iguais aos de `specs/001-diario-jaque-app/quickstart.md`.

## 1. Artes

```bash
python3 tools/art/sync_pixel_art.py --check
```

Esperado: nenhuma diferença entre `art/` e `app/src/main/res/drawable-nodpi/px_*`/`ref_*`, e
toda arte com entrada em `art/README.md` (Princípio XIII).

## 2. Testes automáticos

```bash
./gradlew :domain:test
```

Cobre `DayPhases` (05:59/06:00/17:59/18:00), `SceneScale`, `PetCatalog`/`RoomCatalog`
(limiares e `legacyIds`), `ClipResolver` e `PetChoreographer` (13 bichinhos × 5 gatilhos, sem
animação triste — SC-108), `RoomBounds` ([contracts/domain-rules.md](contracts/domain-rules.md)).

```bash
./gradlew :app:testDebugUnitTest :app:verifyRoborazziDebug :lint-rules:test lintDebug
```

Cobre: `DayPhaseProvider` com `MutableClock` (troca em até 1 min com a tela aberta — SC-100);
capturas da Casinha em 2× e 3× (pixel igual no quarto, bichinho e itens — SC-102), com e sem
redução de movimento (SC-105); Casinha, Coleção, Decorar, Créditos e Boas-vindas com fonte
200% (SC-107); regra de lint contra `FontStyle.Italic` (SC-104).

```bash
./gradlew :app:connectedDebugAndroidTest
```

Cobre `Migration1To2Test`: banco v1 com roupas vestidas, decoração colocada e nome
personalizado → v2 com os mesmos XP e nível, itens equivalentes liberados, posições no chão,
roupas guardadas como itens do quarto (SC-103).

## 3. Roteiro manual (aparelho)

1. Instalação nova: a tela de boas-vindas aparece com o desenho do elfo e um botão; depois de
   "Começar" ela não volta (FR-131).
2. Atualização sobre a versão 1 (instalar o APK antigo, criar dados, instalar o novo): sem
   boas-vindas; XP, nível, bichinhos e itens preservados (SC-103).
3. Casinha: tocar as 4 ações e conferir animação + indicador em < 1 s (SC-101).
4. Relógio em 17:59 com a Casinha aberta → em até 1 min vira noite, com esmaecimento
   (SC-100); repetir em 05:59.
5. Ativar "Remover animações": a cena fica parada; ações continuam mudando os indicadores.
6. TalkBack na Casinha: anuncia "<nome> está <atividade>" e cada indicador com valor.
7. Decorar: colocar um item em até 3 toques a partir da Casinha (SC-106), arrastar para fora
   do quarto (volta ao chão), reabrir o app.
8. Percorrer todas as telas procurando itálico e os sinais de FR-133 (SC-104).
9. Configurações → Créditos das artes, com o aparelho em modo avião.
