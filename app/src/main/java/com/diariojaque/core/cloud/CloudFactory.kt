package com.diariojaque.core.cloud

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp

/**
 * Cria a conta e a nuvem de verdade só quando o build tem o `google-services.json` e o Firebase
 * inicia; senão, as versões indisponíveis (nada sai do aparelho). Fica em `core/cloud` para o
 * resto do app nunca importar o SDK (teste de arquitetura).
 */
object CloudFactory {
    fun create(context: Context, hasConfig: Boolean): Pair<AccountGateway, CloudStore> {
        if (!hasConfig) return UnavailableAccountGateway to UnavailableCloudStore
        return runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) checkNotNull(FirebaseApp.initializeApp(context))
            FirebaseAccountGateway(context) to FirestoreCloudStore()
        }.getOrElse {
            Log.w("cozy-cloud", "Firebase não iniciou: ${it.javaClass.simpleName}")
            UnavailableAccountGateway to UnavailableCloudStore
        }
    }
}
