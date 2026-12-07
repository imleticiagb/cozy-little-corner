# Quickstart: compilar, testar e validar o Diário Jaque

Guia de validação ponta a ponta. Detalhes de dados em [data-model.md](data-model.md) e regras
em [contracts/](contracts/).

## 1. Pré-requisitos

- JDK 17+ (ambiente atual: OpenJDK 21) e Android SDK com `platforms;android-37.2` (exigido
  pelo `compileSdk`, ADR 0001) e build-tools 35+.
- `local.properties` com `sdk.dir=/home/<usuário>/Android/Sdk` (gerado pelo Android Studio ou à
  mão; fora do git).
- Emulador ou aparelho físico com depuração USB. Para cobrir o `minSdk`, crie também um AVD
  API 26 além do API 37 já instalado.
- Para o release: `keystore.properties` (modelo em `keystore.properties.example`) apontando
  para um keystore local gerado com `keytool`.

## 2. Compilar

```bash
./gradlew assembleDebug
```

```bash
./gradlew assembleRelease
```

Saídas: `app/build/outputs/apk/debug/app-debug.apk` e
`app/build/outputs/apk/release/app-release.apk`.

Teste de fumaça do R8 sem a chave de release (APK `com.diariojaque.smoke`, só local):

```bash
./gradlew assembleSmoke
```

## 3. Testes e verificação (portões da constituição)

```bash
./gradlew check
```

Executa: testes JUnit 5 de `:domain`, testes locais de `:app` (Robolectric, Compose UI,
contraste de tokens, Roborazzi em modo verificação) e lint com as regras de `:lint-rules`
(falha com cores/fontes/dimensões literais fora de `core/theme` ou imports de Material).

```bash
./gradlew connectedDebugAndroidTest
```

Executa migrações (`MigrationTestHelper`), alarmes de lembrete, persistência após recriar e
matar o processo, e o fluxo ponta a ponta, em emulador ou aparelho conectado.

Atualizar capturas de referência após mudança visual aprovada:

```bash
./gradlew recordRoborazziDebug
```

## 4. Instalar

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

## 5. Validação manual (modo avião ligado, salvo indicação)

| # | Passo | Resultado esperado | Ref. |
|---|---|---|---|
| 1 | Abrir o app pela primeira vez | Data por extenso em pt-BR; tema claro; resumo vazio com estados noturnos; bichinho Musgo nível 1 | US1, FR-001, FR-009 |
| 2 | Tocar no atalho +200 ml | Resumo mostra 200 ml de 2000 ml (10%) sem sair da Início | FR-006 |
| 3 | Trocar Início → Séries → Diário → Casinha | Crossfade sem deslize; rótulos visíveis | FR-005, FR-008 |
| 4 | Ativar "Remover animações" no sistema e repetir 3 | Troca instantânea, sem desfoque | FR-008, Princ. VI |
| 5 | Cadastrar "Vitamina D" seg/qui 08:00 e marcar a dose de hoje (se for seg/qui) | Dose "tomada" com ícone + texto; +15 XP | US2, FR-063 |
| 6 | Navegar para um dia sem a frequência | Medicamento não aparece | FR-010b |
| 7 | Água: +400, +200, −200, −200, −200, −200 | 600 → … → 0 ml, nunca negativo; XP só nas 2 adições | US3, FR-023 |
| 8 | Lembrete para daqui a 2 min, fechar o app | Notificação chega offline; tocar abre o lembrete | US4, FR-051a |
| 9 | Criar nota em data passada e abrir o calendário | Ponto blush no dia; tocar filtra a lista | FR-057, FR-058 |
| 10 | Alimentar o bichinho 2× em 5 min | Fome sobe nas 2; XP só na 1ª, com aviso gentil | FR-063, edge case |
| 11 | Cadastrar anime com capa da galeria; apagar a imagem original | Capa continua visível com vinheta | FR-035 |
| 12 | Desligar modo avião; cadastrar obra com link de capa; religar modo avião e limpar o cache do app | Capa aparece online; depois, a substituta em grafite | FR-035a |
| 13 | Buscar "mus" e filtrar Anime + Assistindo + Favoritos | Resultado por "e" entre grupos; luas e favorito corretos | FR-037–FR-040 |
| 14 | Configurações → Escuro | Fundo charcoal, superfícies moss, texto moonlight; persiste ao reabrir | FR-009, FR-009a |
| 15 | Fonte do sistema no máximo | Nada cortado; ações alcançáveis por rolagem | Princ. VI |
| 16 | Forçar parada do app e reabrir; reiniciar o aparelho | Todos os dados e o lembrete agendado permanecem | SC-002, FR-051a |
| 17 | Excluir uma refeição e tocar "Desfazer" | Refeição volta idêntica | FR-000c |
| 18 | `adb shell bmgr backupnow com.diariojaque` (com conta Google) | Nenhum dado do app enviado à nuvem | FR-000f |

## 6. Critérios de pronto da entrega

Todos os itens da seção "Fluxo de Desenvolvimento e Portões de Qualidade" da constituição,
mais: `./gradlew check` e `connectedDebugAndroidTest` verdes, roteiro da §5 sem falhas e
`app-release.apk` instalado e aberto em API 26 e API 35+.
