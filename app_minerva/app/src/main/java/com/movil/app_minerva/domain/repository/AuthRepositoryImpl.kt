package com.movil.app_minerva.domain.repository

import com.movil.app_minerva.data.local.SesionLocal
import com.movil.app_minerva.data.remote.api.AuthApiService
import com.movil.app_minerva.data.remote.dto.LoginRequestDto
import com.movil.app_minerva.data.remote.dto.RegistroRequestDto
import com.movil.app_minerva.data.remote.apiCall
import com.movil.app_minerva.domain.model.RolUsuario
import com.movil.app_minerva.domain.model.TipoDocumento
import com.movil.app_minerva.domain.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApiService,
    private val sesion: SesionLocal
) : AuthRepository {

    // Se restaura la sesión guardada en el dispositivo (si existe).
    private val _usuarioActual = MutableStateFlow(sesion.leer())
    override val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    override suspend fun login(usuario: String, clave: String, rol: RolUsuario): Result<Usuario> = runCatching {
        apiCall { api.login(LoginRequestDto(usuario, clave, rol.name)) }.toDomain()
    }.onSuccess(::iniciarSesion)

    override suspend fun registrar(
        tipoDocumento: TipoDocumento,
        numeroDocumento: String,
        nombres: String,
        correo: String,
        telefono: String,
        clave: String
    ): Result<Usuario> = runCatching {
        apiCall { api.registrar(RegistroRequestDto(tipoDocumento.name, numeroDocumento, correo, telefono, clave, nombres = nombres)) }.toDomain()
    }.onSuccess(::iniciarSesion)

    override fun logout() {
        sesion.borrar()
        _usuarioActual.value = null
    }

    private fun iniciarSesion(usuario: Usuario) {
        sesion.guardar(usuario)
        _usuarioActual.value = usuario
    }
}
