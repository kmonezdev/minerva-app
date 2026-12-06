package com.movil.app_minerva.data.remote

import okhttp3.Interceptor
import okhttp3.Response
import java.io.InterruptedIOException
import java.net.SocketTimeoutException

/**
 * Reintenta una vez las peticiones idempotentes (GET, PUT, DELETE) cuando la conexión se queda
 * sin respuesta. Pasa cuando la red móvil (o el NAT del emulador) corta en silencio una conexión
 * que estuvo inactiva y OkHttp la reutiliza. Los POST no se reintentan: podrían duplicar datos.
 */
class ReintentoInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.method !in IDEMPOTENTES) return chain.proceed(request)
        return try {
            chain.proceed(request)
        } catch (e: SocketTimeoutException) {
            chain.proceed(request)
        } catch (e: InterruptedIOException) {
            if (e.message == "timeout") chain.proceed(request) else throw e
        }
    }

    private companion object {
        val IDEMPOTENTES = setOf("GET", "PUT", "DELETE", "HEAD")
    }
}
