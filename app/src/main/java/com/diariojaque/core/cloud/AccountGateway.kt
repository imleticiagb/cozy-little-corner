package com.diariojaque.core.cloud

import android.app.Activity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Quem está conectada (spec 004 contracts/cloud.md §1). O nome só serve para sugerir o apelido. */
data class Session(val uid: String, val email: String?, val displayName: String?)

sealed interface SignInResult {
    data class Ok(val session: Session) : SignInResult
    /** A pessoa fechou o seletor de contas: volta sem mensagem. */
    data object Cancelled : SignInResult
    data object Offline : SignInResult
    data object Unavailable : SignInResult
    data object Failed : SignInResult
}

sealed interface DeleteResult {
    data object Ok : DeleteResult
    data object Cancelled : DeleteResult
    data object Offline : DeleteResult
    data object Failed : DeleteResult
}

/**
 * Login com a conta Google (spec 004 FR-301). As telas só falam com esta interface; o Firebase fica
 * em [FirebaseAccountGateway] e os testes usam um fake.
 */
interface AccountGateway {
    /** Falso quando o build não tem o `google-services.json` (research.md §R2). */
    val available: Boolean
    val session: StateFlow<Session?>
    suspend fun signIn(activity: Activity): SignInResult
    suspend fun signOut()
    /** Exclui o usuário do Auth; pode pedir a conta de novo (research.md §R9). */
    suspend fun deleteUser(activity: Activity): DeleteResult
}

/** Build sem conta: nada acontece, nada sai do aparelho. */
object UnavailableAccountGateway : AccountGateway {
    override val available = false
    private val none = MutableStateFlow<Session?>(null)
    override val session: StateFlow<Session?> = none.asStateFlow()
    override suspend fun signIn(activity: Activity) = SignInResult.Unavailable
    override suspend fun signOut() = Unit
    override suspend fun deleteUser(activity: Activity) = DeleteResult.Failed
}
