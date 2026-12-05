package com.movil.app_minerva.data.remote.mock

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import javax.inject.Inject

/**
 * Interceptor que responde las peticiones de Retrofit con el [MockServer] en lugar de
 * salir a la red. Para conectar con la API real basta con quitarlo de NetworkModule.
 */
class MockApiInterceptor @Inject constructor(private val server: MockServer) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val body = request.body?.let { b -> Buffer().also { b.writeTo(it) }.readUtf8() }
        val query = request.url.queryParameterNames.associateWith { request.url.queryParameter(it) }
        val basePath = request.url.encodedPath.removePrefix("/v1")

        Thread.sleep(LATENCIA_MS)
        val json = server.handle(request.method, basePath, query, body)

        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(json.toResponseBody("application/json".toMediaType()))
            .build()
    }

    private companion object {
        const val LATENCIA_MS = 450L
    }
}
