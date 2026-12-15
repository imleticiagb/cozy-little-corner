# Contrato: nuvem (Firestore) e portão de conta

**Feature**: 004-conta-amizades · Modelo em [../data-model.md](../data-model.md) · Decisões em
[../research.md](../research.md) §R3–R9

## 1. Interfaces no app (`core/cloud`)

As telas e os ViewModels nunca falam com o Firebase; falam com estas interfaces. Nos testes, as
duas têm fakes em memória.

```kotlin
interface AccountGateway {
    val available: Boolean                       // BuildConfig.HAS_ACCOUNT (research §R2)
    val session: StateFlow<Session?>             // uid, e-mail; nulo = sem conta
    suspend fun signIn(activity: Activity): SignInResult   // Ok, Cancelled, Offline, Failed
    suspend fun signOut()
    suspend fun deleteAccount(activity: Activity): DeleteResult  // pede login de novo se preciso
}

interface CloudStore {
    // Perfil e código
    suspend fun ensureProfile(uid: String, email: String, suggestedNickname: String): Profile
    suspend fun setNickname(uid: String, nickname: String): CloudResult<Unit>

    // Amizades
    suspend fun sendRequest(fromUid: String, codeOrEmail: String): RequestOutcome
    fun relations(uid: String): Flow<Relations>  // pedidos recebidos/enviados, amizades, bloqueios
    suspend fun accept(uid: String, otherUid: String): CloudResult<Unit>
    suspend fun decline(uid: String, otherUid: String): CloudResult<Unit>
    suspend fun unfriend(uid: String, otherUid: String): CloudResult<Unit>
    suspend fun block(uid: String, otherUid: String): CloudResult<Unit>
    suspend fun unblock(uid: String, otherUid: String): CloudResult<Unit>

    // O que as amizades veem
    suspend fun writePart(uid: String, part: SharedPart): CloudResult<Unit>
    suspend fun deletePart(uid: String, kind: PartKind): CloudResult<Unit>
    fun friendParts(friendUid: String): Flow<FriendView>  // do cache quando offline

    // Registros sincronizados
    suspend fun putRecord(uid: String, record: CloudRecord)   // enfileira se offline
    fun records(uid: String, since: Instant?): Flow<List<CloudRecord>>
    suspend fun deleteAllData(uid: String): CloudResult<Unit>  // records + shares (FR-334)
    suspend fun deleteEverything(uid: String): CloudResult<Unit> // FR-305, antes do Auth
}
```

- `RequestOutcome`: `Sent`, `BecameFriends` (pedido cruzado), `AlreadyFriends`, `AlreadySent`,
  `IsSelf`, `NotFound` (inclui "bloqueado por ela" e recusa das regras), `Offline`.
- `CloudResult`: `Ok`, `Offline`, `Failed`; mensagens gentis em `OnlineMessages` (FR-346).

## 2. Operações e regras que elas exigem

| Operação | Escritas | Regra (resumo) |
|---|---|---|
| Entrar 1ª vez | `users/{uid}`, `profiles/{uid}`, `lookup/code:{C}` (transação: só se não existir), `lookup/email:{h}` | dona = `request.auth.uid`; `lookup` só cria se o `uid` gravado for o seu |
| Trocar apelido | `profiles/{uid}.nickname` | dona; 1–30 caracteres |
| Buscar | `get lookup/code:{C}` ou `lookup/email:{h}` | qualquer conta conectada; `list` negado |
| Pedir | `requests/{eu}_{ela}` | `from == eu`; `!exists(blocks/{ela}_{eu})`; `!exists(blocks/{eu}_{ela})` |
| Aceitar | `friendships/{par}` + apaga os dois pedidos | cria se `exists(requests/{ela}_{eu})` e eu sou membro |
| Recusar / desistir | apaga `requests/…` | `from` ou `to` |
| Desfazer | apaga `friendships/{par}` | membro |
| Bloquear | cria `blocks/{eu}_{ela}`, apaga amizade e pedidos | só quem bloqueia cria/lê/apaga o próprio bloqueio |
| Escrever parte | `shares/{eu}/parts/{tipo}` | dona |
| Ler parte | `get shares/{ela}/parts/{tipo}` | `exists(friendships/{par(eu, ela)})` |
| Ler perfil | `get profiles/{ela}` | dona, amiga, ou existe pedido entre as duas |
| Registros | `users/{eu}/records/{id}` | só a dona; `kind` nunca `DIARY*`/`MEDICATION*` (lista fechada) |

As regras ficam em `firebase/firestore.rules`, com testes em `firebase/test/rules.test.mjs`
(emulador). Nada de `allow read, write: if true` em lugar nenhum.

## 3. Sincronização (`SyncEngine`)

1. **Ligar pela primeira vez** (`sync_merged_once = false`): baixa todos os `records`; para cada
   par local/remoto aplica `MergeRule` (vence `updatedAt` maior, apagado conta como mudança); sobe
   o que só existe ou é mais novo no aparelho; marca `sync_merged_once`.
2. **Ligada**: cada mudança em `sync_ref` (triggers) gera um `putRecord`; o SDK guarda
   na fila se estiver offline. Um ouvinte em `records` aplica no Room o que vier de outro aparelho
   (por `updatedAt` maior que o local).
3. **Desligar**: para de ouvir e de enviar; nada é apagado.
4. **Apagar da nuvem**: `deleteAllData`, `sync_on = false`, `sync_merged_once = false`.
5. Diário e medicamentos não têm `kind`; não existe caminho de código que os leve ao `CloudStore`
   (teste de arquitetura, como o `AppearanceAuditTest`).

## 4. Partes compartilhadas (`ShareEngine`)

- Interruptor ligado → monta a parte com os tipos de `:domain` e chama `writePart`; desligado →
  `deletePart` (FR-324).
- Música: reescreve `nowPlaying` quando a faixa muda; limpa depois de 5 min parada; `recent` e
  `tops` no máximo a cada 2 min ou quando a tela de compartilhamento abre.
- Séries e filmes: reescreve quando uma obra muda (no máximo a cada 30 s).
- Bichinho: reescreve quando nome, nível, humor ou bichinho ativo mudam.
- Sem conta ou sem internet: o interruptor fica ligado no aparelho e a parte sobe depois.

## 5. O que nunca acontece

- Nenhuma chamada sem `session` (sem conta = zero tráfego da spec 004).
- Nenhuma escrita de `DIARY*`, `MEDICATION*`, observações de obras em `shares`, e-mail em texto em
  documentos legíveis por outra pessoa, ou miniatura de capa.
- Nenhum SDK de analytics, Crashlytics, mensagens ou anúncios no build (teste confere as
  dependências).
