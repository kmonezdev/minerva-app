package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.Agencia

data class AgenciaDto(
    val id: String?,
    val nombre: String?,
    val ciudad: String?,
    val departamento: String?,
    val direccion: String?,
    val horario: String?,
    val etiqueta: String? = null,
    val region: String? = null
) {
    fun toDomain(): Agencia = Agencia(
        id = id.orEmpty(),
        nombre = nombre.orEmpty(),
        ciudad = ciudad.orEmpty(),
        departamento = departamento.orEmpty(),
        direccion = direccion.orEmpty(),
        horario = horario.orEmpty(),
        etiqueta = etiqueta,
        region = region.orEmpty()
    )
}

fun Agencia.toDto() = AgenciaDto(id, nombre, ciudad, departamento, direccion, horario, etiqueta, region.ifBlank { null })
