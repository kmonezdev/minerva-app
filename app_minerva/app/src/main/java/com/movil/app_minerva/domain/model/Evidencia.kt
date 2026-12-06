package com.movil.app_minerva.domain.model

data class Evidencia(
    val id: String,
    val nombreArchivo: String,
    val tamanoMb: Double,
    val descripcion: String,
    val validacion: String,
    val esVideo: Boolean = false,
    /** URI local (content://) del archivo elegido en la galería, mientras no se haya subido. */
    val uriLocal: String? = null,
    /** URL prefirmada para ver el archivo ya subido a S3 (vence a los 15 min). */
    val urlDescarga: String? = null
) {
    companion object {
        /** Código de las evidencias adjuntadas antes de generar el pre-registro (solo en el dispositivo). */
        const val CODIGO_BORRADOR = "BORRADOR"
    }
}
