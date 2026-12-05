package com.movil.app_minerva.domain.model

data class Cotizacion(
    val codigo: String,
    val origen: Agencia,
    val destino: Agencia,
    val pesoFacturableKg: Double,
    val fleteBase: Double,
    val seguro: Double,
    val total: Double,
    val tiempoTransito: String
)
