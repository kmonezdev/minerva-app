package com.movil.app_minerva.data.remote.dto

/** POST /cotizaciones. El servidor calcula peso facturable, flete, seguro y total. */
data class CotizacionRequestDto(
    val origen: AgenciaDto,
    val destino: AgenciaDto,
    val pesoKg: Double,
    val largoCm: Int,
    val anchoCm: Int,
    val altoCm: Int
)
