package com.movil.app_minerva.domain.repository

import com.movil.app_minerva.domain.model.RolUsuario
import com.movil.app_minerva.domain.model.TipoDocumento
import com.movil.app_minerva.domain.model.Usuario
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val usuarioActual: StateFlow<Usuario?>
    suspend fun login(usuario: String, clave: String, rol: RolUsuario): Result<Usuario>
    suspend fun registrar(
        tipoDocumento: TipoDocumento,
        numeroDocumento: String,
        nombres: String,
        correo: String,
        telefono: String,
        clave: String
    ): Result<Usuario>
    fun logout()
}
