package com.movil.app_minerva.domain.model

data class Recepcion(
    val guia: String,
    val codigoPreRegistro: String,
    val origen: Agencia,
    val destino: Agencia,
    val pesoVerificadoKg: Double,
    val bascula: String,
    val fleteCobrado: Double,
    val formaPago: String,
    val asesor: String,
    val fechaHora: String,
    val tiempoTransito: String
)
