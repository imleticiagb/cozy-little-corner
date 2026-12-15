package com.diariojaque.testing

import android.app.Activity
import com.diariojaque.core.cloud.AccountGateway
import com.diariojaque.core.cloud.CloudResult
import com.diariojaque.core.cloud.CloudStore
import com.diariojaque.core.cloud.DeleteResult
import com.diariojaque.core.cloud.Person
import com.diariojaque.core.cloud.Profile
import com.diariojaque.core.cloud.Relations
import com.diariojaque.core.cloud.RequestOutcome
import com.diariojaque.core.cloud.Session
import com.diariojaque.core.cloud.SignInResult
import com.diariojaque.domain.social.ContactQuery
import com.diariojaque.domain.social.FriendCode
import com.diariojaque.domain.social.PairId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

/**
 * Nuvem em memória para os testes (spec 004 T022), compartilhada entre "aparelhos": cada
 * [FakeCloudStore] é uma pessoa. Segue as regras de contracts/cloud.md §2 — pedido negado por
 * bloqueio vira NOT_FOUND, só membros mexem na amizade — e conta as chamadas.
 */
class FakeCloudBackend(private val random: Random = Random(7)) {
    val profiles = mutableMapOf<String, Profile>()
    val emails = mutableMapOf<String, String>() // hash → uid
    val requests = mutableSetOf<Pair<String, String>>() // de → para
    val friendships = mutableSetOf<String>() // PairId
    val blocks = mutableSetOf<Pair<String, String>>() // quem → quem foi
    var calls = 0
    var offline = false
    private val version = MutableStateFlow(0)

    internal fun changed() { version.value++ }
    internal val changes: StateFlow<Int> = version.asStateFlow()

    internal fun newCode(): String {
        while (true) {
            val code = FriendCode.generate(random)
            if (profiles.values.none { it.code == code }) return code
        }
    }
}

class FakeCloudStore(private val backend: FakeCloudBackend) : CloudStore {
    private fun <T> guarded(block: () -> CloudResult<T>): CloudResult<T> {
        backend.calls++
        return if (backend.offline) CloudResult.Offline else block()
    }

    override suspend fun ensureProfile(session: Session, suggestedNickname: String) = guarded {
        val existing = backend.profiles[session.uid]
        val profile = existing ?: Profile(session.uid, suggestedNickname, backend.newCode()).also {
            backend.profiles[session.uid] = it
            session.email?.let { e -> backend.emails[ContactQuery.emailHash(e)] = session.uid }
            backend.changed()
        }
        CloudResult.Ok(profile)
    }

    override suspend fun setNickname(uid: String, nickname: String) = guarded {
        val p = backend.profiles[uid] ?: return@guarded CloudResult.Failed
        backend.profiles[uid] = p.copy(nickname = nickname)
        backend.changed()
        CloudResult.Ok(Unit)
    }

    override suspend fun sendRequest(me: Profile, query: ContactQuery): RequestOutcome {
        backend.calls++
        if (backend.offline) return RequestOutcome.OFFLINE
        val target = when (query) {
            is ContactQuery.Code -> backend.profiles.values.firstOrNull { it.code == query.code }?.uid
            is ContactQuery.Email -> backend.emails[query.hashHex]
            ContactQuery.Invalid -> return RequestOutcome.INVALID
        } ?: return RequestOutcome.NOT_FOUND
        val me = me.uid
        return when {
            target == me -> RequestOutcome.IS_SELF
            (target to me) in backend.blocks || (me to target) in backend.blocks -> RequestOutcome.NOT_FOUND
            PairId.of(me, target) in backend.friendships -> RequestOutcome.ALREADY_FRIENDS
            (me to target) in backend.requests -> RequestOutcome.ALREADY_SENT
            (target to me) in backend.requests -> {
                backend.requests -= target to me
                backend.friendships += PairId.of(me, target)
                backend.changed()
                RequestOutcome.BECAME_FRIENDS
            }
            else -> {
                backend.requests += me to target
                backend.changed()
                RequestOutcome.SENT
            }
        }
    }

    override fun relations(uid: String): Flow<Relations> = backend.changes.map {
        fun person(id: String) = Person(id, backend.profiles[id]?.nickname ?: "")
        Relations(
            friends = backend.friendships.filter { pair -> uid in pair.split("_") }
                .map { pair -> person(pair.split("_").first { it != uid }) },
            received = backend.requests.filter { it.second == uid }.map { person(it.first) },
            sent = backend.requests.filter { it.first == uid }.map { person(it.second) },
            blocked = backend.blocks.filter { it.first == uid }.map { person(it.second) },
        )
    }

    override suspend fun accept(me: Profile, otherUid: String) = guarded {
        if ((otherUid to me.uid) !in backend.requests) return@guarded CloudResult.Failed
        backend.requests -= otherUid to me.uid
        backend.requests -= me.uid to otherUid
        backend.friendships += PairId.of(me.uid, otherUid)
        backend.changed()
        CloudResult.Ok(Unit)
    }

    override suspend fun dropRequest(uid: String, otherUid: String) = guarded {
        backend.requests -= otherUid to uid
        backend.requests -= uid to otherUid
        backend.changed()
        CloudResult.Ok(Unit)
    }

    override suspend fun unfriend(uid: String, otherUid: String) = guarded {
        backend.friendships -= PairId.of(uid, otherUid)
        backend.changed()
        CloudResult.Ok(Unit)
    }

    override suspend fun block(uid: String, other: Person) = guarded {
        backend.blocks += uid to other.uid
        backend.friendships -= PairId.of(uid, other.uid)
        backend.requests -= uid to other.uid
        backend.requests -= other.uid to uid
        backend.changed()
        CloudResult.Ok(Unit)
    }

    override suspend fun unblock(uid: String, otherUid: String) = guarded {
        backend.blocks -= uid to otherUid
        backend.changed()
        CloudResult.Ok(Unit)
    }
}

/** Login falso: [next] decide o que o próximo "seletor de contas" devolve. */
class FakeAccountGateway(
    override val available: Boolean = true,
    var next: SignInResult = SignInResult.Ok(Session("uid-leti", "leti@example.com", "Letícia Batista")),
) : AccountGateway {
    private val current = MutableStateFlow<Session?>(null)
    override val session: StateFlow<Session?> = current.asStateFlow()
    var deleted = false

    fun signInAs(session: Session?) { current.value = session }

    override suspend fun signIn(activity: Activity): SignInResult =
        next.also { if (it is SignInResult.Ok) current.value = it.session }

    override suspend fun signOut() { current.value = null }

    override suspend fun deleteUser(activity: Activity): DeleteResult {
        deleted = true
        current.value = null
        return DeleteResult.Ok
    }
}
