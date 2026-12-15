package com.diariojaque.core.cloud

import com.diariojaque.domain.social.ContactQuery
import com.diariojaque.domain.social.RelationIds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Perfil que as amizades veem: só o apelido e o código (spec 004 FR-304). */
data class Profile(val uid: String, val nickname: String, val code: String)

/** Uma pessoa nas listas de amizades, pedidos e bloqueios. */
data class Person(val uid: String, val nickname: String)

sealed interface CloudResult<out T> {
    data class Ok<T>(val value: T) : CloudResult<T>
    data object Offline : CloudResult<Nothing>
    data object Failed : CloudResult<Nothing>
}

/** Resposta ao enviar um pedido de amizade (contracts/cloud.md §1). */
enum class RequestOutcome { SENT, BECAME_FRIENDS, ALREADY_FRIENDS, ALREADY_SENT, IS_SELF, NOT_FOUND, INVALID, OFFLINE }

/** Minhas relações. Quem me bloqueou nunca aparece aqui (FR-315). */
data class Relations(
    val friends: List<Person> = emptyList(),
    val received: List<Person> = emptyList(),
    val sent: List<Person> = emptyList(),
    val blocked: List<Person> = emptyList(),
) {
    val ids: RelationIds
        get() = RelationIds(
            friends = friends.map { it.uid }.toSet(),
            sent = sent.map { it.uid }.toSet(),
            received = received.map { it.uid }.toSet(),
            blocked = blocked.map { it.uid }.toSet(),
        )
}

/**
 * Tudo o que vai e vem da nuvem (spec 004 contracts/cloud.md §1). Esta versão cobre perfil e
 * amizades (MVP); as partes compartilhadas e os registros entram nas US3 e US4.
 */
interface CloudStore {
    /** Na primeira entrada reserva o código e cria o perfil; depois só lê (FR-302). */
    suspend fun ensureProfile(session: Session, suggestedNickname: String): CloudResult<Profile>
    suspend fun setNickname(uid: String, nickname: String): CloudResult<Unit>

    suspend fun sendRequest(me: Profile, query: ContactQuery): RequestOutcome
    fun relations(uid: String): Flow<Relations>
    suspend fun accept(me: Profile, otherUid: String): CloudResult<Unit>
    /** Recusar um pedido recebido ou desistir de um enviado. */
    suspend fun dropRequest(uid: String, otherUid: String): CloudResult<Unit>
    suspend fun unfriend(uid: String, otherUid: String): CloudResult<Unit>
    suspend fun block(uid: String, other: Person): CloudResult<Unit>
    suspend fun unblock(uid: String, otherUid: String): CloudResult<Unit>
}

/** Build sem conta: nenhuma chamada sai do aparelho. */
object UnavailableCloudStore : CloudStore {
    override suspend fun ensureProfile(session: Session, suggestedNickname: String) = CloudResult.Failed
    override suspend fun setNickname(uid: String, nickname: String) = CloudResult.Failed
    override suspend fun sendRequest(me: Profile, query: ContactQuery) = RequestOutcome.OFFLINE
    override fun relations(uid: String): Flow<Relations> = flowOf(Relations())
    override suspend fun accept(me: Profile, otherUid: String) = CloudResult.Failed
    override suspend fun dropRequest(uid: String, otherUid: String) = CloudResult.Failed
    override suspend fun unfriend(uid: String, otherUid: String) = CloudResult.Failed
    override suspend fun block(uid: String, other: Person) = CloudResult.Failed
    override suspend fun unblock(uid: String, otherUid: String) = CloudResult.Failed
}
