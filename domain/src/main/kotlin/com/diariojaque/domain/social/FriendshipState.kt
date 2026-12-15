package com.diariojaque.domain.social

/** Como uma conta aparece para mim (spec 004 FR-310–FR-315; data-model.md §5). */
enum class FriendshipState { NONE, REQUEST_SENT, REQUEST_RECEIVED, FRIENDS, BLOCKED_BY_ME }

/** O que eu sei das minhas relações. Bloqueios feitos pela outra pessoa nunca chegam aqui. */
data class RelationIds(
    val friends: Set<String> = emptySet(),
    val sent: Set<String> = emptySet(),
    val received: Set<String> = emptySet(),
    val blocked: Set<String> = emptySet(),
) {
    /** Bloqueio meu > amizade > pedido recebido > pedido enviado > nada. */
    fun stateOf(uid: String): FriendshipState = when (uid) {
        in blocked -> FriendshipState.BLOCKED_BY_ME
        in friends -> FriendshipState.FRIENDS
        in received -> FriendshipState.REQUEST_RECEIVED
        in sent -> FriendshipState.REQUEST_SENT
        else -> FriendshipState.NONE
    }
}
