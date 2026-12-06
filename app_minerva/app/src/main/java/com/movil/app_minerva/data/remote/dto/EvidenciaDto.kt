package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.Evidencia

data class EvidenciaDto(
    val id: String?,
    val nombreArchivo: String?,
    val tamanoMb: Double?,
    val descripcion: String?,
    val validacion: String?,
    val esVideo: Boolean?,
    /** Solo en la respuesta de POST: URL prefirmada para subir el archivo a S3 (PUT). */
    val uploadUrl: String? = null,
    val contentType: String? = null,
    /** Solo en GET de una evidencia: URL prefirmada para ver el archivo (15 min). */
    val downloadUrl: String? = null
) {
    fun toDomain() = Evidencia(
        id = id.orEmpty(),
        nombreArchivo = nombreArchivo.orEmpty(),
        tamanoMb = tamanoMb ?: 0.0,
        descripcion = descripcion.orEmpty(),
        validacion = validacion.orEmpty(),
        esVideo = esVideo ?: false,
        urlDescarga = downloadUrl
    )
}

/** Cuerpo de POST: el id y la ruta en S3 los asigna el servidor. */
fun Evidencia.toDto() = EvidenciaDto(null, nombreArchivo, tamanoMb, descripcion, validacion, esVideo)
