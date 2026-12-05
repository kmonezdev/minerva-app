package com.movil.app_minerva.domain.model

data class Evidencia(
    val id: String,
    val nombreArchivo: String,
    val tamanoMb: Double,
    val descripcion: String,
    val validacion: String,
    val esVideo: Boolean = false
)
