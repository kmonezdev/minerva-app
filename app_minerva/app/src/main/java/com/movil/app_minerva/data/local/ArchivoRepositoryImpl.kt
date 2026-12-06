package com.movil.app_minerva.data.local

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.movil.app_minerva.domain.model.InfoArchivo
import com.movil.app_minerva.domain.repository.ArchivoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source
import java.io.ByteArrayOutputStream
import java.io.File
import javax.inject.Inject

class ArchivoRepositoryImpl @Inject constructor(
    private val context: Context,
    private val client: OkHttpClient
) : ArchivoRepository {

    private val resolver get() = context.contentResolver

    override suspend fun leerInfo(uri: String): Result<InfoArchivo> = withContext(Dispatchers.IO) {
        runCatching {
            val u = Uri.parse(uri)
            // El selector de fotos permite conservar el acceso: así el archivo del borrador
            // se puede subir más tarde, al generar el pre-registro.
            runCatching { resolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION) }

            var nombre = "evidencia"
            var tamano = -1L
            resolver.query(u, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    c.getString(0)?.let { nombre = it }
                    if (!c.isNull(1)) tamano = c.getLong(1)
                }
            }
            if (tamano < 0) tamano = resolver.openAssetFileDescriptor(u, "r")?.use { it.length } ?: 0L
            val tipo = resolver.getType(u) ?: "application/octet-stream"
            val duracion = if (tipo.startsWith("video/")) {
                MediaMetadataRetriever().run {
                    try {
                        setDataSource(context, u)
                        extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                    } finally {
                        release()
                    }
                }
            } else null
            InfoArchivo(nombre, tamano, tipo, duracion)
        }
    }

    override suspend fun subir(uri: String, uploadUrl: String, contentType: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val u = Uri.parse(uri)
            val tamano = resolver.openAssetFileDescriptor(u, "r")?.use { it.length } ?: -1L
            // El cuerpo se lee directamente del archivo (sin cargarlo en memoria) y se puede
            // repetir si el interceptor de reintento vuelve a enviar la petición.
            val cuerpo = object : RequestBody() {
                override fun contentType(): MediaType = contentType.toMediaType()
                override fun contentLength(): Long = tamano
                override fun writeTo(sink: BufferedSink) {
                    val entrada = resolver.openInputStream(u) ?: error("No se pudo leer el archivo")
                    entrada.source().use { sink.writeAll(it) }
                }
            }
            // La firma de la URL incluye el Content-Type: debe coincidir exactamente.
            val request = Request.Builder().url(uploadUrl).put(cuerpo).build()
            client.newCall(request).execute().use { respuesta ->
                if (!respuesta.isSuccessful) error("S3 rechazó el archivo (HTTP ${respuesta.code})")
            }
        }
    }

    override suspend fun miniatura(origen: String, esVideo: Boolean, ladoPx: Int): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = if (origen.startsWith("http")) miniaturaRemota(origen, esVideo, ladoPx) else miniaturaLocal(Uri.parse(origen), esVideo, ladoPx)
            requireNotNull(bitmap) { "No se pudo generar la miniatura" }
            ByteArrayOutputStream().use { salida ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, salida)
                salida.toByteArray()
            }
        }
    }

    private fun miniaturaLocal(uri: Uri, esVideo: Boolean, ladoPx: Int): Bitmap? =
        if (esVideo) {
            MediaMetadataRetriever().run {
                try {
                    setDataSource(context, uri)
                    getScaledFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, ladoPx, ladoPx)
                } finally {
                    release()
                }
            }
        } else {
            decodificarReducida(ladoPx) { resolver.openInputStream(uri)?.use { s -> BitmapFactory.decodeStream(s, null, it) } }
        }

    private fun miniaturaRemota(url: String, esVideo: Boolean, ladoPx: Int): Bitmap? {
        client.newCall(Request.Builder().url(url).build()).execute().use { respuesta ->
            if (!respuesta.isSuccessful) return null
            if (esVideo) {
                // MediaMetadataRetriever necesita un archivo: se usa uno temporal en caché.
                val temporal = File.createTempFile("evidencia", ".mp4", context.cacheDir)
                try {
                    temporal.outputStream().use { salida -> respuesta.body.byteStream().copyTo(salida) }
                    return MediaMetadataRetriever().run {
                        try {
                            setDataSource(temporal.absolutePath)
                            getScaledFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, ladoPx, ladoPx)
                        } finally {
                            release()
                        }
                    }
                } finally {
                    temporal.delete()
                }
            }
            val bytes = respuesta.body.bytes()
            return decodificarReducida(ladoPx) { BitmapFactory.decodeByteArray(bytes, 0, bytes.size, it) }
        }
    }

    /** Decodifica en dos pasadas: primero solo dimensiones, luego reducida (no carga la foto completa). */
    private fun decodificarReducida(ladoPx: Int, decodificar: (BitmapFactory.Options) -> Bitmap?): Bitmap? {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        decodificar(limites)
        var muestra = 1
        while (maxOf(limites.outWidth, limites.outHeight) / (muestra * 2) >= ladoPx) muestra *= 2
        return decodificar(BitmapFactory.Options().apply { inSampleSize = muestra })
    }
}
