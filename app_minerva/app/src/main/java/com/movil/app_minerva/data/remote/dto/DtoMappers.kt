package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.EstadoEnvio
import com.movil.app_minerva.domain.model.ModalidadPago
import com.movil.app_minerva.domain.model.TipoDocumento
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Conversión de los códigos de texto que envía la API a los enums de dominio. */
fun String?.toEstadoEnvio(): EstadoEnvio =
    runCatching { EstadoEnvio.valueOf(this.orEmpty()) }.getOrDefault(EstadoEnvio.PRE_REGISTRADO)

fun String?.toModalidadPago(): ModalidadPago =
    runCatching { ModalidadPago.valueOf(this.orEmpty()) }.getOrDefault(ModalidadPago.CONTADO)

fun String?.toTipoDocumento(): TipoDocumento =
    runCatching { TipoDocumento.valueOf(this.orEmpty()) }.getOrDefault(TipoDocumento.DNI)

/** Convierte un timestamp ISO-8601 UTC de la API (2026-12-05T07:06:14.525Z) a hora local con [patron]. */
fun String.isoAFechaLocal(patron: String): String = runCatching {
    val entrada = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
    SimpleDateFormat(patron, Locale("es", "PE")).format(requireNotNull(entrada.parse(this)))
}.getOrDefault(this)
