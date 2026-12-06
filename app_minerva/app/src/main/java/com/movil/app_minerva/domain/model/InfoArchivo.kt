package com.movil.app_minerva.domain.model

/** Datos de un archivo elegido en el dispositivo. */
data class InfoArchivo(
    val nombre: String,
    val tamanoBytes: Long,
    val contentType: String,
    /** Duración en milisegundos (solo videos). */
    val duracionMs: Long? = null
) {
    val tamanoMb: Double get() = tamanoBytes / (1024.0 * 1024.0)
    val esVideo: Boolean get() = contentType.startsWith("video/")

    /** Extensión que espera la API según el tipo (jpg, png o mp4), o null si no se admite. */
    val extensionAdmitida: String? get() = EXTENSIONES[contentType]

    /** Nombre con la extensión correcta para el tipo real del archivo. */
    val nombreNormalizado: String
        get() {
            val ext = extensionAdmitida ?: return nombre
            val base = nombre.substringBeforeLast('.', nombre).ifBlank { "evidencia" }
            return "$base.$ext"
        }

    companion object {
        val EXTENSIONES = mapOf("image/jpeg" to "jpg", "image/png" to "png", "video/mp4" to "mp4")
    }
}
