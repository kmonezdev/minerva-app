package com.movil.app_minerva.data.remote

import com.google.gson.Gson
import com.movil.app_minerva.data.remote.dto.ApiResponseDto
import com.movil.app_minerva.data.remote.dto.requireData
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Ejecuta una llamada a la API y devuelve su `data`. Las Lambdas responden 400/404/409
 * con {"success": false, "message": "..."}; ese mensaje se propaga como excepción
 * para mostrarlo en la UI.
 */
suspend fun <T> apiCall(llamada: suspend () -> ApiResponseDto<T>): T = try {
    llamada().requireData()
} catch (e: HttpException) {
    throw Exception(mensajeDeError(e.response()))
} catch (e: IOException) {
    throw Exception("Sin conexión con el servidor. Revisa tu internet e inténtalo de nuevo.")
}

/** Para endpoints sin cuerpo de respuesta (DELETE → 204). */
suspend fun apiCallSinCuerpo(llamada: suspend () -> Response<Unit>) {
    val respuesta = try {
        llamada()
    } catch (e: IOException) {
        throw Exception("Sin conexión con el servidor. Revisa tu internet e inténtalo de nuevo.")
    }
    if (!respuesta.isSuccessful) throw Exception(mensajeDeError(respuesta))
}

private fun mensajeDeError(respuesta: Response<*>?): String {
    val cuerpo = respuesta?.errorBody()?.string()
    val mensaje = runCatching { Gson().fromJson(cuerpo, ApiResponseDto::class.java)?.message }.getOrNull()
    return mensaje ?: when (respuesta?.code()) {
        404 -> "Recurso no encontrado"
        in 500..599 -> "El servidor no está disponible. Inténtalo más tarde."
        else -> "Error de comunicación (HTTP ${respuesta?.code()})"
    }
}
