package com.movil.app_minerva.presentation.screens.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.model.TipoDocumento
import com.movil.app_minerva.domain.usecase.RegistrarClienteUseCase
import com.movil.app_minerva.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegistroViewModel @Inject constructor(
    private val registrarClienteUseCase: RegistrarClienteUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState = _uiState.asStateFlow()

    fun onTipoDocumentoChange(tipo: TipoDocumento) =
        _uiState.update { it.copy(tipoDocumento = tipo, numeroDocumento = it.numeroDocumento.take(tipo.longitud)) }

    fun onDocumentoChange(valor: String) = _uiState.update {
        it.copy(numeroDocumento = valor.filter(Char::isDigit).take(it.tipoDocumento.longitud))
    }

    fun onNombresChange(valor: String) = _uiState.update { it.copy(nombres = valor.take(80)) }
    fun onCorreoChange(valor: String) = _uiState.update { it.copy(correo = valor.trim()) }
    fun onTelefonoChange(valor: String) = _uiState.update { it.copy(telefono = valor.filter(Char::isDigit).take(9)) }
    fun onClaveChange(valor: String) = _uiState.update { it.copy(clave = valor) }
    fun onToggleClave() = _uiState.update { it.copy(claveVisible = !it.claveVisible) }
    fun onTerminosChange(valor: Boolean) = _uiState.update { it.copy(aceptaTerminos = valor) }

    fun registrar(onExito: () -> Unit) {
        _uiState.update { it.copy(intentoEnviar = true) }
        val estado = _uiState.value
        if (!estado.formularioValido) {
            viewModelScope.launch {
                eventBus.mostrarMensaje(
                    if (!estado.aceptaTerminos) "Debes aceptar los Términos y Condiciones"
                    else "Corrige los campos marcados en rojo"
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            registrarClienteUseCase(estado.tipoDocumento, estado.numeroDocumento, estado.nombres.trim(), estado.correo, estado.telefono, estado.clave)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.mostrarMensaje("Cuenta creada correctamente")
                    onExito()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.mostrarMensaje(e.message ?: "No se pudo crear la cuenta")
                }
        }
    }
}
