package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.Persona

data class PersonaDto(
    val nombres: String?,
    val tipoDocumento: String?,
    val numeroDocumento: String?,
    val telefono: String?
) {
    fun toDomain() = Persona(
        nombres = nombres.orEmpty(),
        tipoDocumento = tipoDocumento.toTipoDocumento(),
        numeroDocumento = numeroDocumento.orEmpty(),
        telefono = telefono.orEmpty()
    )
}

fun Persona.toDto() = PersonaDto(nombres, tipoDocumento.name, numeroDocumento, telefono)
