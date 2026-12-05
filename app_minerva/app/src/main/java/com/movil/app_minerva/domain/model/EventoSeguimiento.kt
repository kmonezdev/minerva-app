package com.movil.app_minerva.domain.model

data class EventoSeguimiento(
    val titulo: String,
    val detalle: String,
    val fecha: String,
    val nota: String? = null,
    val estado: EstadoEvento
)
