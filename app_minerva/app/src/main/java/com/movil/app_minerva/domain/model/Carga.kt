package com.movil.app_minerva.domain.model

data class Carga(
    val tipoBulto: TipoBulto,
    val descripcion: String,
    val pesoKg: Double,
    val largoCm: Int,
    val anchoCm: Int,
    val altoCm: Int,
    val cantidad: Int = 1,
    val fragil: Boolean = false
) {
    /** (L × A × H) / 5000 = kg vol */
    val pesoVolumetrico: Double get() = (largoCm * anchoCm * altoCm) / 5000.0
}
