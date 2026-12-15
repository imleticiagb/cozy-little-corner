# Quickstart: validar conta, amizades e sincronização

**Feature**: 004-conta-amizades · Contratos em [contracts/](contracts/)

## 1. Preparação (feita pela autora, uma vez)

Nada disto é feito pelo Claude: são contas e chaves da autora (constituição, Princípio XIV).

1. No console do Firebase, projeto `cozy-little-corner`:
   - **Authentication → Sign-in method**: ligar só "Google".
   - **Firestore Database**: criar em modo produção, região `southamerica-east1`.
   - **Configurações do projeto → App Android** `com.diariojaque`: adicionar a impressão SHA-1 da
     chave de depuração deste PC (comando abaixo) e baixar o `google-services.json` para
     `app/google-services.json` (fica fora do git).
2. Ver a SHA-1 da chave de depuração (não é segredo):

   ```bash
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android | grep SHA1
   ```

3. Guardar uma cópia de `~/.android/debug.keystore` fora do PC: sem ela, as próximas versões não
   instalam por cima (research.md §R11).
4. Publicar as regras (precisa do Node; o login no `firebase-tools` é feito pela autora):

   ```bash
   cd firebase && npx firebase login && npx firebase deploy --only firestore:rules --project cozy-little-corner
   ```

## 2. Testes automáticos

```bash
./gradlew :domain:test :app:testDebugUnitTest :app:verifyRoborazziDebug :app:lintDebug
```

Esperado: tudo verde, sem rede (fakes de `AccountGateway` e `CloudStore`).

Regras do Firestore no emulador (precisa de Node e Java; usa o projeto de demonstração
`demo-cozy`, sem login e sem tocar o projeto real):

```bash
cd firebase && npm install && npm test
```

Esperado: os casos de [contracts/cloud.md](contracts/cloud.md) §2 passam, inclusive "amiga não lê
diário" (não existe), "estranha não lê shares", "bloqueada não cria pedido".

## 3. Build sem `google-services.json`

```bash
mv app/google-services.json /tmp/ 2>/dev/null; ./gradlew :app:assembleDebug
```

Esperado: compila; em Configurações, "Indisponível nesta versão do app."; o resto igual. Devolver o
arquivo depois.

## 4. Roteiro no celular (dois aparelhos: autora e amiga)

Instalar o APK pelo Firebase App Distribution nos dois.

| # | Passo | Esperado | Requisitos |
|---|---|---|---|
| 1 | Sem entrar, usar água, diário, Séries, Música em modo avião | tudo funciona | FR-300, SC-300 |
| 2 | Configurações → Entrar com Google → apelido | apelido e código `XXXX-XXXX` | FR-301–304, SC-301 |
| 3 | Na amiga: Amizades → código da autora → Enviar | "Pedido enviado." | FR-310 |
| 4 | Na autora: marquinha em Configurações e no Início → Aceitar | as duas na lista; cartão no Início | FR-312–317, SC-302 |
| 5 | Código inventado | "Não achamos ninguém com esse código ou e-mail." | FR-311 |
| 6 | Abrir a tela da autora na amiga | "{apelido} ainda não compartilhou nada." | FR-325, SC-304 |
| 7 | Autora liga só "Bichinho" | a amiga vê só o bichinho | FR-320, FR-323 |
| 8 | Autora liga "Música" e toca uma música | "tocando agora" na amiga em ≤ 1 min | FR-321, FR-326, SC-305 |
| 9 | Autora desliga "Música" | some da amiga | FR-324 |
| 10 | Amiga em modo avião abre a tela da autora | último conteúdo + "Atualizado em …" | FR-327 |
| 11 | Autora liga "Guardar meus dados" (lê a lista) e registra água offline; volta a internet | sobe em ≤ 1 min | FR-330–332, SC-307 |
| 12 | Conferir no console que não há diário nem medicamentos | nenhum documento desses | FR-331, SC-303 |
| 13 | Entrar com a mesma conta num terceiro aparelho e ligar "Guardar" | dados voltam (sem diário/remédios) | US4, SC-306 |
| 14 | Amiga bloqueia a autora; autora procura o código dela | resposta de "não achamos"; amizade sumiu | FR-315 |
| 15 | "Apagar meus dados da nuvem" | records e shares somem; conta e amizades ficam | FR-334, SC-308 |
| 16 | "Excluir minha conta" | tudo some; app sem conta; dados do aparelho ficam | FR-305 |

## 5. Entrega

Upload manual do APK no console → App Distribution → convidar os dois e-mails. Sem link público
(FR-342).
