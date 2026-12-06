package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.RolUsuario
import com.movil.app_minerva.domain.model.Usuario

data class UsuarioDto(
    val id: String?,
    val nombres: String?,
    val tipoDocumento: String?,
    val numeroDocumento: String?,
    val correo: String?,
    val telefono: String?,
    val rol: String?,
    val agencia: String? = null,
    val ventanilla: String? = null,
    val codigoAsesor: String? = null,
    val verificado: Boolean? = true
) {
    fun toDomain(): Usuario = Usuario(
        id = id.orEmpty(),
        nombres = nombres.orEmpty(),
        tipoDocumento = tipoDocumento.toTipoDocumento(),
        numeroDocumento = numeroDocumento.orEmpty(),
        correo = correo.orEmpty(),
        telefono = telefono.orEmpty(),
        rol = runCatching { RolUsuario.valueOf(rol.orEmpty()) }.getOrDefault(RolUsuario.CLIENTE),
        agencia = agencia,
        ventanilla = ventanilla,
        codigoAsesor = codigoAsesor,
        verificado = verificado ?: false
    )
}

/** Para guardar la sesión en el dispositivo (sin contraseña). */
fun Usuario.toDto() = UsuarioDto(
    id = id,
    nombres = nombres,
    tipoDocumento = tipoDocumento.name,
    numeroDocumento = numeroDocumento,
    correo = correo,
    telefono = telefono,
    rol = rol.name,
    agencia = agencia,
    ventanilla = ventanilla,
    codigoAsesor = codigoAsesor,
    verificado = verificado
)
