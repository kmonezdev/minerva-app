package com.movil.app_minerva.data.remote.dto

/** POST /usuarios (registro de cliente). La clave se guarda con hash en el servidor. */
data class RegistroRequestDto(
    val tipoDocumento: String,
    val numeroDocumento: String,
    val correo: String,
    val telefono: String,
    val clave: String,
    val nombres: String? = null,
    val rol: String = "CLIENTE"
)
