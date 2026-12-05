package com.movil.app_minerva.domain.model

data class Persona(
    val nombres: String,
    val tipoDocumento: TipoDocumento,
    val numeroDocumento: String,
    val telefono: String
)
