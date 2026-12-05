package com.movil.app_minerva.presentation.screens.login

import com.movil.app_minerva.domain.model.RolUsuario
import com.movil.app_minerva.domain.model.TipoDocumento

data class LoginUiState(
    val rol: RolUsuario = RolUsuario.CLIENTE,
    val usuario: String = "",
    val clave: String = "",
    val claveVisible: Boolean = false,
    val tipoDocumento: TipoDocumento = TipoDocumento.DNI,
    val isLoading: Boolean = false,
    val error: String? = null
)
