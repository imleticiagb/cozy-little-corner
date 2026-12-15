package com.diariojaque.core.cloud

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Login com Google pelo Credential Manager e Firebase Auth (spec 004 research.md §R1). Só é
 * criado quando o build tem o `google-services.json` (`BuildConfig.HAS_ACCOUNT`).
 */
class FirebaseAccountGateway(private val context: Context) : AccountGateway {
    override val available = true
    private val auth = FirebaseAuth.getInstance()
    private val current = MutableStateFlow(auth.currentUser?.toSession())
    override val session: StateFlow<Session?> = current.asStateFlow()

    init {
        auth.addAuthStateListener { current.value = it.currentUser?.toSession() }
    }

    override suspend fun signIn(activity: Activity): SignInResult {
        val token = when (val t = googleIdToken(activity)) {
            is TokenResult.Ok -> t.token
            TokenResult.Cancelled -> return SignInResult.Cancelled
            TokenResult.Failed -> return SignInResult.Failed
        }
        return try {
            val user = auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await().user
            user?.let { SignInResult.Ok(it.toSession()) } ?: SignInResult.Failed
        } catch (e: FirebaseNetworkException) {
            SignInResult.Offline
        } catch (e: Exception) {
            Log.w(TAG, "login recusado: ${e.javaClass.simpleName}")
            SignInResult.Failed
        }
    }

    override suspend fun signOut() {
        auth.signOut()
        runCatching { CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest()) }
    }

    override suspend fun deleteUser(activity: Activity): DeleteResult {
        val user = auth.currentUser ?: return DeleteResult.Ok
        return try {
            user.delete().await()
            DeleteResult.Ok
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            // O Auth pede um login recente: a pessoa escolhe a conta de novo e tentamos outra vez.
            val token = (googleIdToken(activity) as? TokenResult.Ok)?.token ?: return DeleteResult.Cancelled
            runCatching {
                user.reauthenticate(GoogleAuthProvider.getCredential(token, null)).await()
                user.delete().await()
            }.fold({ DeleteResult.Ok }, { DeleteResult.Failed })
        } catch (e: FirebaseNetworkException) {
            DeleteResult.Offline
        } catch (e: Exception) {
            DeleteResult.Failed
        }
    }

    private sealed interface TokenResult {
        data class Ok(val token: String) : TokenResult
        data object Cancelled : TokenResult
        data object Failed : TokenResult
    }

    /** Seletor de contas do próprio Android ("Sign in with Google"). */
    private suspend fun googleIdToken(activity: Activity): TokenResult {
        val clientId = webClientId() ?: return TokenResult.Failed
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
            .build()
        return try {
            val credential = CredentialManager.create(activity).getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                TokenResult.Ok(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                TokenResult.Failed
            }
        } catch (e: GetCredentialCancellationException) {
            TokenResult.Cancelled
        } catch (e: NoCredentialException) {
            // Nenhuma conta Google no aparelho: o Android não mostra o seletor.
            Log.w(TAG, "nenhuma conta Google no aparelho")
            TokenResult.Failed
        } catch (e: GetCredentialException) {
            Log.w(TAG, "seletor de contas: ${e.javaClass.simpleName}")
            TokenResult.Failed
        }
    }

    /** Gerado pelo plugin do Google Services a partir do `google-services.json`. */
    @SuppressLint("DiscouragedApi")
    private fun webClientId(): String? {
        val id = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        return if (id == 0) null else context.getString(id)
    }

    private fun FirebaseUser.toSession() = Session(uid, email, displayName)

    private companion object {
        const val TAG = "cozy-account"
    }
}
