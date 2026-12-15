package com.diariojaque.core.cloud

import android.util.Log
import com.diariojaque.domain.social.ContactQuery
import com.diariojaque.domain.social.FriendCode
import com.diariojaque.domain.social.PairId
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreException.Code
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.ExperimentalCoroutinesApi

/**
 * Perfil, código e amizades no Firestore (spec 004 contracts/cloud.md §2). As regras de
 * `firebase/firestore.rules` são a barreira de verdade; aqui só montamos os documentos com os ids
 * que elas esperam. Nenhum texto de música, diário ou remédio passa por esta classe.
 */
class FirestoreCloudStore(private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) : CloudStore {

    private fun users(uid: String) = db.collection("users").document(uid)
    private fun profiles(uid: String) = db.collection("profiles").document(uid)
    private fun lookup(key: String) = db.collection("lookup").document(key)
    private fun request(from: String, to: String) = db.collection("requests").document("${from}_$to")
    private fun friendship(a: String, b: String) = db.collection("friendships").document(PairId.of(a, b))
    private fun block(who: String, whom: String) = db.collection("blocks").document("${who}_$whom")

    override suspend fun ensureProfile(session: Session, suggestedNickname: String): CloudResult<Profile> = call {
        val uid = session.uid
        val existing = profiles(uid).get().await()
        if (existing.exists()) {
            return@call Profile(uid, existing.getString("nickname").orEmpty(), existing.getString("code").orEmpty())
        }
        // Reserva o código numa transação: só cria se ninguém tiver (research.md §R7).
        repeat(CODE_ATTEMPTS) {
            val code = FriendCode.generate()
            val reserved = db.runTransaction { tx ->
                val codeRef = lookup("code:$code")
                if (tx.get(codeRef).exists()) {
                    false
                } else {
                    tx.set(codeRef, mapOf("uid" to uid))
                    tx.set(profiles(uid), mapOf("nickname" to suggestedNickname, "code" to code))
                    tx.set(users(uid), mapOf("email" to session.email, "createdAt" to FieldValue.serverTimestamp(), "syncOn" to false))
                    session.email?.let { tx.set(lookup("email:${ContactQuery.emailHash(it)}"), mapOf("uid" to uid)) }
                    true
                }
            }.await()
            if (reserved) return@call Profile(uid, suggestedNickname, code)
        }
        throw IllegalStateException("código de amizade")
    }

    override suspend fun setNickname(uid: String, nickname: String): CloudResult<Unit> = call {
        profiles(uid).update("nickname", nickname).await()
        Unit
    }

    override suspend fun sendRequest(me: Profile, query: ContactQuery): RequestOutcome {
        val key = when (query) {
            is ContactQuery.Code -> "code:${query.code}"
            is ContactQuery.Email -> "email:${query.hashHex}"
            ContactQuery.Invalid -> return RequestOutcome.INVALID
        }
        return try {
            val target = lookup(key).get().await().getString("uid") ?: return RequestOutcome.NOT_FOUND
            when {
                target == me.uid -> RequestOutcome.IS_SELF
                readable(friendship(me.uid, target)) -> RequestOutcome.ALREADY_FRIENDS
                readable(request(me.uid, target)) -> RequestOutcome.ALREADY_SENT
                readable(request(target, me.uid)) -> {
                    // Pedidos cruzados: vira amizade direto (FR-313).
                    becomeFriends(me.uid, target)
                    RequestOutcome.BECAME_FRIENDS
                }
                else -> {
                    request(me.uid, target).set(
                        mapOf("from" to me.uid, "to" to target, "fromNickname" to me.nickname, "createdAt" to FieldValue.serverTimestamp()),
                    ).await()
                    RequestOutcome.SENT
                }
            }
        } catch (e: FirebaseFirestoreException) {
            when (e.code) {
                // Recusa das regras (ex.: a pessoa bloqueou quem procura) = mesma resposta de quem não existe (FR-311).
                Code.PERMISSION_DENIED, Code.NOT_FOUND -> RequestOutcome.NOT_FOUND
                Code.UNAVAILABLE -> RequestOutcome.OFFLINE
                else -> RequestOutcome.NOT_FOUND.also { Log.w(TAG, "pedido: ${e.code}") }
            }
        } catch (e: Exception) {
            RequestOutcome.OFFLINE
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun relations(uid: String): Flow<Relations> {
        val friends = listen(db.collection("friendships").whereArrayContains("members", uid)) { docs ->
            docs.mapNotNull { d -> (d["members"] as? List<*>)?.filterIsInstance<String>()?.firstOrNull { it != uid } }
        }
        val received = listen(db.collection("requests").whereEqualTo("to", uid)) { docs ->
            docs.map { d -> Person(d["from"] as String, d["fromNickname"] as? String ?: "") }
        }
        val sent = listen(db.collection("requests").whereEqualTo("from", uid)) { docs -> docs.mapNotNull { it["to"] as? String } }
        val blocked = listen(db.collection("blocks").whereEqualTo("by", uid)) { docs ->
            docs.map { d -> Person(d["blocked"] as String, d["nickname"] as? String ?: "") }
        }
        return combine(friends, received, sent, blocked) { f, r, s, b -> Quad(f, r, s, b) }
            .mapLatest { (f, r, s, b) ->
                Relations(
                    friends = f.map { Person(it, nickname(it)) },
                    received = r,
                    sent = s.map { Person(it, nickname(it)) },
                    blocked = b,
                )
            }
    }

    override suspend fun accept(me: Profile, otherUid: String): CloudResult<Unit> = call { becomeFriends(me.uid, otherUid) }

    override suspend fun dropRequest(uid: String, otherUid: String): CloudResult<Unit> = call {
        db.batch().delete(request(otherUid, uid)).delete(request(uid, otherUid)).commit().await()
        Unit
    }

    override suspend fun unfriend(uid: String, otherUid: String): CloudResult<Unit> = call {
        friendship(uid, otherUid).delete().await()
        Unit
    }

    override suspend fun block(uid: String, other: Person): CloudResult<Unit> = call {
        db.batch()
            .set(block(uid, other.uid), mapOf("by" to uid, "blocked" to other.uid, "nickname" to other.nickname, "createdAt" to FieldValue.serverTimestamp()))
            .delete(friendship(uid, other.uid))
            .delete(request(uid, other.uid))
            .delete(request(other.uid, uid))
            .commit().await()
        Unit
    }

    override suspend fun unblock(uid: String, otherUid: String): CloudResult<Unit> = call {
        block(uid, otherUid).delete().await()
        Unit
    }

    /** Cria a amizade (as regras exigem o pedido da outra pessoa) e apaga os pedidos. */
    private suspend fun becomeFriends(me: String, other: String) {
        friendship(me, other).set(mapOf("members" to listOf(me, other), "since" to FieldValue.serverTimestamp())).await()
        db.batch().delete(request(other, me)).delete(request(me, other)).commit().await()
    }

    /** O documento existe e eu posso lê-lo? Documento ausente cai na recusa das regras. */
    private suspend fun readable(ref: DocumentReference): Boolean = try {
        ref.get().await().exists()
    } catch (e: FirebaseFirestoreException) {
        if (e.code == Code.PERMISSION_DENIED) false else throw e
    }

    private suspend fun nickname(uid: String): String = try {
        profiles(uid).get().await().getString("nickname").orEmpty()
    } catch (e: Exception) {
        ""
    }

    private fun <T> listen(query: Query, map: (List<Map<String, Any?>>) -> List<T>): Flow<List<T>> = callbackFlow {
        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "ouvinte: ${error.code}")
                return@addSnapshotListener
            }
            trySend(map(snapshot?.documents.orEmpty().map { it.data.orEmpty() }))
        }
        awaitClose { registration.remove() }
    }

    private suspend fun <T> call(block: suspend () -> T): CloudResult<T> = try {
        CloudResult.Ok(block())
    } catch (e: FirebaseFirestoreException) {
        Log.w(TAG, "nuvem: ${e.code}")
        if (e.code == Code.UNAVAILABLE) CloudResult.Offline else CloudResult.Failed
    } catch (e: Exception) {
        Log.w(TAG, "nuvem: ${e.javaClass.simpleName}")
        CloudResult.Failed
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    private companion object {
        const val TAG = "cozy-cloud"
        const val CODE_ATTEMPTS = 5
    }
}
