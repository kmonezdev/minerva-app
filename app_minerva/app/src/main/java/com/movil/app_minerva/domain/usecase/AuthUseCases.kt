package com.movil.app_minerva.domain.usecase

import com.movil.app_minerva.domain.model.RolUsuario
import com.movil.app_minerva.domain.model.TipoDocumento
import com.movil.app_minerva.domain.model.Usuario
import com.movil.app_minerva.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(usuario: String, clave: String, rol: RolUsuario): Result<Usuario> {
        if (usuario.isBlank()) return Result.failure(IllegalArgumentException("Ingresa tu usuario"))
        if (clave.length < 6) return Result.failure(IllegalArgumentException("La contraseña debe tener mínimo 6 caracteres"))
        return repository.login(usuario.trim(), clave, rol)
    }
}

class RegistrarClienteUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(
        tipoDocumento: TipoDocumento,
        numeroDocumento: String,
        nombres: String,
        correo: String,
        telefono: String,
        clave: String
    ): Result<Usuario> = repository.registrar(tipoDocumento, numeroDocumento, nombres, correo, telefono, clave)
}

class GetUsuarioActualUseCase @Inject constructor(private val repository: AuthRepository) {
    operator fun invoke() = repository.usuarioActual
}

class LogoutUseCase @Inject constructor(private val repository: AuthRepository) {
    operator fun invoke() = repository.logout()
}
