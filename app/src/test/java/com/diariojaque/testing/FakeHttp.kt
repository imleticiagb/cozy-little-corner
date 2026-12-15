package com.diariojaque.testing

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException

/** Lê uma resposta salva em `src/test/resources/online/`. */
fun fixture(name: String): String =
    requireNotNull(FakeHttp::class.java.getResource("/online/$name")) { "fixture $name ausente" }.readText()

/**
 * Rede falsa para os serviços online: conta os pedidos e responde com o que `respond` mandar,
 * sem sair do computador. `null` simula falta de internet.
 */
class FakeHttp(var respond: (Request) -> Pair<Int, String>? = { 200 to "{}" }) {
    val requests = mutableListOf<Request>()
    val count: Int get() = requests.size

    val client: OkHttpClient = OkHttpClient.Builder().addInterceptor(
        Interceptor { chain ->
            val request = chain.request()
            synchronized(requests) { requests += request }
            val (code, body) = respond(request) ?: throw IOException("sem internet (teste)")
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("teste")
                .body(body.toResponseBody("application/json".toMediaType()))
                .build()
        },
    ).build()
}

/** Rede falsa da busca de álbuns no MusicBrainz (spec 003, ADR 0013). */
fun musicFakeHttp() = FakeHttp { r ->
    if (r.url.host == "musicbrainz.org") 200 to fixture("musicbrainz_release_groups_blonde.json") else 404 to "{}"
}
