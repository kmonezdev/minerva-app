package com.movil.app_minerva.domain.usecase

import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.EstadoEnvio
import com.movil.app_minerva.domain.model.EstadoEvento
import com.movil.app_minerva.domain.model.EventoSeguimiento
import com.movil.app_minerva.domain.model.PuntoControl
import com.movil.app_minerva.domain.model.Rastreo

/** Datos de la unidad (camión) a la que se sube la carga al despachar. */
data class UnidadDespacho(val unidad: String, val placa: String, val conductor: String, val telefonoConductor: String = "")

/**
 * Ciclo de vida del envío después de la recepción en agencia:
 * RECEPCIONADO → (despachar) EN_TRANSITO → (registrar llegada) LISTO_RECOJO → (entregar) ENTREGADO.
 * Son funciones puras: reciben la fecha ya formateada para poder probarlas sin reloj.
 */
object TransicionesEnvio {

    const val HITO_RECEPCION = "Recepcionado en Agencia"
    const val HITO_DESPACHO = "Despachado en Unidad Troncal"
    const val HITO_LLEGADA = "Llegada & Descarga en Agencia"
    const val HITO_DISPONIBLE = "Disponible para recojo físico"
    const val HITO_ENTREGA = "Entregado al consignatario"

    fun despachar(envio: Envio, unidad: UnidadDespacho, ahora: String): Envio {
        exigir(envio, EstadoEnvio.RECEPCIONADO, "despachar")
        require(unidad.unidad.isNotBlank() && unidad.placa.isNotBlank() && unidad.conductor.isNotBlank()) {
            "Indica la unidad, la placa y el conductor"
        }
        return envio.copy(
            estado = EstadoEnvio.EN_TRANSITO,
            fechaSalida = ahora,
            progreso = 0.4f,
            ultimoReporte = ahora,
            ubicacionActual = "En ruta hacia ${envio.destino.ciudad}",
            eventos = envio.eventos
                .conHito(HITO_RECEPCION, EstadoEvento.COMPLETADO)
                .conHito(HITO_DESPACHO, EstadoEvento.ACTUAL, fecha = ahora,
                    detalle = "${unidad.unidad} • Placa ${unidad.placa} • Conductor: ${unidad.conductor}"),
            rastreo = Rastreo(
                unidad = unidad.unidad,
                placa = unidad.placa,
                vehiculo = "",
                conductor = unidad.conductor,
                licencia = "",
                telefonoConductor = unidad.telefonoConductor,
                ubicacionActual = "Salida de ${envio.origen.ciudad}",
                velocidadKmh = 0,
                kmRestantes = 0,
                horaEstimada = envio.llegadaEstimada,
                progreso = 0.4f,
                temperatura = "",
                satelites = 0, // sin telemetría GPS integrada
                puntosControl = listOf(
                    PuntoControl("${envio.origen.nombre} (${envio.origen.ciudad})", "Salida $ahora", true),
                    PuntoControl("${envio.destino.nombre} (${envio.destino.ciudad})", "Destino", false)
                )
            )
        )
    }

    fun registrarLlegada(envio: Envio, ahora: String): Envio {
        exigir(envio, EstadoEnvio.EN_TRANSITO, "registrar la llegada de")
        return envio.copy(
            estado = EstadoEnvio.LISTO_RECOJO,
            progreso = 1f,
            llegadaEstimada = "Llegó el $ahora",
            ultimoReporte = ahora,
            ubicacionActual = "${envio.destino.nombre} - listo para recojo",
            eventos = envio.eventos
                .conHito(HITO_RECEPCION, EstadoEvento.COMPLETADO)
                .conHito(HITO_DESPACHO, EstadoEvento.COMPLETADO)
                .conHito(HITO_LLEGADA, EstadoEvento.COMPLETADO, fecha = ahora)
                .conHito(HITO_DISPONIBLE, EstadoEvento.ACTUAL, fecha = ahora,
                    detalle = "Presentar DNI original y la clave PIN de retiro en ${envio.destino.nombre}"),
            rastreo = null // la unidad ya descargó: deja de mostrarse en el mapa
        )
    }

    /** La entrega exige el DNI del consignatario y la clave PIN del envío. */
    fun entregar(envio: Envio, documentoPresentado: String, pinPresentado: String, ahora: String): Envio {
        exigir(envio, EstadoEnvio.LISTO_RECOJO, "entregar")
        require(documentoPresentado.trim() == envio.destinatario.numeroDocumento) {
            "El documento no coincide con el consignatario (${envio.destinatario.tipoDocumento.etiqueta} ${envio.destinatario.numeroDocumento.enmascarado()})"
        }
        require(pinPresentado.trim() == envio.pinRetiro) { "La clave PIN de retiro es incorrecta" }
        return envio.copy(
            estado = EstadoEnvio.ENTREGADO,
            ultimoReporte = ahora,
            ubicacionActual = "Entregado en ${envio.destino.nombre}",
            eventos = envio.eventos
                .conHito(HITO_DISPONIBLE, EstadoEvento.COMPLETADO)
                .conHito(HITO_ENTREGA, EstadoEvento.COMPLETADO, fecha = ahora,
                    detalle = "${envio.destino.nombre}, ${envio.destino.ciudad}",
                    nota = "Entregado a ${envio.destinatario.nombres} (${envio.destinatario.tipoDocumento.etiqueta} ${envio.destinatario.numeroDocumento})")
        )
    }

    /** Siguiente acción posible para el asesor según el estado, o null si no hay ninguna. */
    fun siguienteAccion(estado: EstadoEnvio): String? = when (estado) {
        EstadoEnvio.RECEPCIONADO -> "Despachar"
        EstadoEnvio.EN_TRANSITO -> "Registrar llegada"
        EstadoEnvio.LISTO_RECOJO -> "Entregar"
        else -> null
    }

    private fun exigir(envio: Envio, esperado: EstadoEnvio, accion: String) {
        require(envio.estado == esperado) {
            "No se puede $accion la guía ${envio.guia}: está en estado \"${envio.estado.etiqueta}\""
        }
    }

    /** Actualiza el hito con [titulo] (o lo agrega al final si no existe). */
    private fun List<EventoSeguimiento>.conHito(
        titulo: String,
        estado: EstadoEvento,
        fecha: String? = null,
        detalle: String? = null,
        nota: String? = null
    ): List<EventoSeguimiento> {
        val existente = firstOrNull { it.titulo == titulo }
        val nuevo = (existente ?: EventoSeguimiento(titulo, detalle.orEmpty(), fecha.orEmpty(), nota, estado)).copy(
            estado = estado,
            fecha = fecha ?: existente?.fecha.orEmpty(),
            detalle = detalle ?: existente?.detalle.orEmpty(),
            nota = nota ?: existente?.nota
        )
        return if (existente == null) this + nuevo else map { if (it.titulo == titulo) nuevo else it }
    }

    private fun String.enmascarado() = if (length > 4) take(2) + "*".repeat(length - 4) + takeLast(2) else this
}
