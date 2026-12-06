package com.movil.app_minerva.domain.model

import java.util.Locale

/** Reglas de admisión de evidencias (las mismas que valida la Lambda de evidencias). */
object ReglasEvidencia {
    const val MAX_FOTOS = 3
    const val MAX_VIDEOS = 1
    const val MAX_MB = 25.0
    const val MAX_VIDEO_SEGUNDOS = 15

    /** Texto que se guarda en el servidor para archivos elegidos en la galería. */
    const val VALIDACION_GALERIA = "Archivo de galería"

    /** Motivo por el que no se admite [info] dadas las evidencias ya adjuntadas, o null si se admite. */
    fun motivoRechazo(info: InfoArchivo, fotos: Int, videos: Int, totalMb: Double): String? = when {
        info.extensionAdmitida == null -> "formato no admitido (${info.contentType}). Usa JPG, PNG o MP4"
        info.esVideo && videos >= MAX_VIDEOS -> "solo se permite $MAX_VIDEOS video"
        !info.esVideo && fotos >= MAX_FOTOS -> "máximo $MAX_FOTOS fotografías"
        // 1 s de tolerancia: los videos de "15 s" suelen medir 15,2 s.
        info.esVideo && (info.duracionMs ?: 0) > (MAX_VIDEO_SEGUNDOS + 1) * 1000L ->
            "el video dura ${(info.duracionMs ?: 0) / 1000} s (máximo $MAX_VIDEO_SEGUNDOS s)"
        totalMb + info.tamanoMb > MAX_MB ->
            "supera el límite de ${MAX_MB.toInt()} MB (${String.format(Locale.US, "%.1f", info.tamanoMb)} MB)"
        else -> null
    }

    /**
     * El selector de fotos de Android no entrega el nombre original (privacidad): solo un número.
     * En ese caso se genera uno descriptivo con la fecha ([sello] = yyyyMMdd_HHmmss).
     */
    fun nombreArchivo(info: InfoArchivo, sello: String): String {
        val base = info.nombre.substringBeforeLast('.', info.nombre)
        val generico = base.isBlank() || base.all { it.isDigit() }
        val nombre = if (generico) "${if (info.esVideo) "VID" else "IMG"}_$sello" else info.nombre
        return info.copy(nombre = nombre).nombreNormalizado
    }
}
