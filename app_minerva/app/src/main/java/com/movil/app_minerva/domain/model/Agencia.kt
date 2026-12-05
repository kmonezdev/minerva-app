package com.movil.app_minerva.domain.model

data class Agencia(
    val id: String,
    val nombre: String,
    val ciudad: String,
    val departamento: String,
    val direccion: String,
    val horario: String,
    val etiqueta: String? = null,
    val region: String = ""
) {
    val nombreCorto: String get() = "$nombre - $ciudad"
}
