package com.diariojaque.core.online

import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

/** Resposta crua: código HTTP e corpo, ou `null` quando não houve conexão. */
internal class HttpReply(val code: Int, val body: String)

/** Cliente das APIs: 10 s de limite, sem cache e sem log de URLs. */
fun onlineHttpClient(): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(10, TimeUnit.SECONDS)
    .callTimeout(15, TimeUnit.SECONDS)
    .build()

/** Faz o pedido sem bloquear; cancelar a corrotina cancela o pedido (só a última busca vale). */
internal suspend fun OkHttpClient.fetch(request: Request): HttpReply? = suspendCancellableCoroutine { cont ->
    val call = newCall(request)
    cont.invokeOnCancellation { call.cancel() }
    call.enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            if (cont.isActive) cont.resume(null)
        }

        override fun onResponse(call: Call, response: Response) {
            val reply = response.use { r ->
                try {
                    HttpReply(r.code, r.body?.string().orEmpty())
                } catch (_: IOException) {
                    null
                }
            }
            if (cont.isActive) cont.resume(reply)
        }
    })
}
