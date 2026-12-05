package com.movil.app_minerva.data.remote.dto

data class ApiResponseDto<T>(
    val success: Boolean,
    val data: T?,
    val message: String? = null,
    val timestamp: String? = null
)

/** Devuelve la data o lanza la excepción con el mensaje del servidor. */

fun <T> ApiResponseDto<T>.requireData(): T {
    if (success && data != null) return data
    throw Exception(message ?: "Error en la respuesta del servidor")
}
