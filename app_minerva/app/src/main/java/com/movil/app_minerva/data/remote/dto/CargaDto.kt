package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.Carga
import com.movil.app_minerva.domain.model.TipoBulto

data class CargaDto(
    val tipoBulto: String?,
    val descripcion: String?,
    val pesoKg: Double?,
    val largoCm: Int?,
    val anchoCm: Int?,
    val altoCm: Int?,
    val cantidad: Int? = 1,
    val fragil: Boolean? = false
) {
    fun toDomain() = Carga(
        tipoBulto = runCatching { TipoBulto.valueOf(tipoBulto.orEmpty()) }.getOrDefault(TipoBulto.CAJA),
        descripcion = descripcion.orEmpty(),
        pesoKg = pesoKg ?: 0.0,
        largoCm = largoCm ?: 0,
        anchoCm = anchoCm ?: 0,
        altoCm = altoCm ?: 0,
        cantidad = cantidad ?: 1,
        fragil = fragil ?: false
    )
}

fun Carga.toDto() = CargaDto(tipoBulto.name, descripcion, pesoKg, largoCm, anchoCm, altoCm, cantidad, fragil)
