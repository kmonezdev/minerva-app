package com.movil.app_minerva.presentation.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.model.RolUsuario
import com.movil.app_minerva.domain.model.TipoDocumento
import com.movil.app_minerva.domain.model.Usuario
import com.movil.app_minerva.domain.usecase.LoginUseCase
import com.movil.app_minerva.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun onRolChange(rol: RolUsuario) = _uiState.update { it.copy(rol = rol, error = null) }
    fun onUsuarioChange(valor: String) = _uiState.update { it.copy(usuario = valor, error = null) }
    fun onClaveChange(valor: String) = _uiState.update { it.copy(clave = valor, error = null) }
    fun onToggleClave() = _uiState.update { it.copy(claveVisible = !it.claveVisible) }
    fun onTipoDocumentoChange(tipo: TipoDocumento) = _uiState.update { it.copy(tipoDocumento = tipo, error = null) }

    fun login(onExito: (Usuario) -> Unit) {
        val estado = _uiState.value
        val errorDocumento = validarUsuario(estado.usuario, estado.tipoDocumento)
        if (errorDocumento != null) {
            _uiState.update { it.copy(error = errorDocumento) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            loginUseCase(estado.usuario, estado.clave, estado.rol)
                .onSuccess { usuario ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.mostrarMensaje("Bienvenido, ${usuario.nombres}")
                    onExito(usuario)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    private fun validarUsuario(usuario: String, tipo: TipoDocumento): String? = when {
        usuario.isBlank() -> "Ingresa tu número de documento o correo"
        tipo == TipoDocumento.EMAIL && !usuario.contains("@") -> "Ingresa un correo válido"
        tipo != TipoDocumento.EMAIL && (usuario.length != tipo.longitud || !usuario.all(Char::isDigit)) ->
            "El ${tipo.etiqueta} debe tener ${tipo.longitud} dígitos"
        else -> null
    }
}
