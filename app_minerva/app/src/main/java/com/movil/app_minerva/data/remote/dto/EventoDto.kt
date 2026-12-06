package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.EstadoEvento
import com.movil.app_minerva.domain.model.EventoSeguimiento

data class EventoDto(
    val titulo: String?,
    val detalle: String?,
    val fecha: String?,
    val nota: String?,
    val estado: String?
) {
    fun toDomain() = EventoSeguimiento(
        titulo = titulo.orEmpty(),
        detalle = detalle.orEmpty(),
        fecha = fecha.orEmpty(),
        nota = nota,
        estado = runCatching { EstadoEvento.valueOf(estado.orEmpty()) }.getOrDefault(EstadoEvento.PENDIENTE)
    )
}

fun EventoSeguimiento.toDto() = EventoDto(titulo, detalle, fecha, nota, estado.name)
