package com.movil.app_minerva.domain.repository

import com.movil.app_minerva.domain.model.InfoArchivo

/** Acceso a archivos del dispositivo y a su almacenamiento en S3 (fotos y videos de evidencia). */
interface ArchivoRepository {
    /** Nombre, tamaño, tipo y duración del archivo local [uri] (content://). */
    suspend fun leerInfo(uri: String): Result<InfoArchivo>

    /** Sube el archivo local [uri] a S3 con la URL prefirmada [uploadUrl] (PUT). */
    suspend fun subir(uri: String, uploadUrl: String, contentType: String): Result<Unit>

    /** Miniatura JPEG (lado mayor ≈ [ladoPx]) de un archivo local (content://) o remoto (https://). */
    suspend fun miniatura(origen: String, esVideo: Boolean, ladoPx: Int = 320): Result<ByteArray>
}
