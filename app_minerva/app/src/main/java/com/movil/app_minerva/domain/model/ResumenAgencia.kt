package com.movil.app_minerva.domain.model

data class ResumenAgencia(
    val enviosRecepcionados: Int,
    val variacionHoy: String,
    val pendientesDespacho: Int,
    val proximoCamion: String,
    val corte: String
)
