package com.movil.app_minerva.domain.repository

import com.movil.app_minerva.data.remote.api.AuthApiService
import com.movil.app_minerva.data.remote.dto.LoginRequestDto
import com.movil.app_minerva.data.remote.dto.RegistroRequestDto
import com.movil.app_minerva.data.remote.dto.requireData
import com.movil.app_minerva.domain.model.RolUsuario
import com.movil.app_minerva.domain.model.TipoDocumento
import com.movil.app_minerva.domain.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(private val api: AuthApiService) : AuthRepository {

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    override val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    override suspend fun login(usuario: String, clave: String, rol: RolUsuario): Result<Usuario> = runCatching {
        api.login(LoginRequestDto(usuario, clave, rol.name)).requireData().toDomain()
    }.onSuccess { _usuarioActual.value = it }

    override suspend fun registrar(
        tipoDocumento: TipoDocumento,
        numeroDocumento: String,
        correo: String,
        telefono: String,
        clave: String
    ): Result<Usuario> = runCatching {
        api.registrar(RegistroRequestDto(tipoDocumento.name, numeroDocumento, correo, telefono, clave))
            .requireData().toDomain()
    }.onSuccess { _usuarioActual.value = it }

    override fun logout() {
        _usuarioActual.value = null
    }
}
