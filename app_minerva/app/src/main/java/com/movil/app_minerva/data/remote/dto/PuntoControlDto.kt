package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.PuntoControl

data class PuntoControlDto(val nombre: String?, val detalle: String?, val superado: Boolean?) {
    fun toDomain() = PuntoControl(nombre.orEmpty(), detalle.orEmpty(), superado ?: false)
}

fun PuntoControl.toDto() = PuntoControlDto(nombre, detalle, superado)
