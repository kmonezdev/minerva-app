package com.movil.app_minerva.presentation.screens.asesor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.usecase.GetResumenAgenciaUseCase
import com.movil.app_minerva.domain.usecase.GetUsuarioActualUseCase
import com.movil.app_minerva.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AsesorViewModel @Inject constructor(
    getUsuarioActual: GetUsuarioActualUseCase,
    private val getResumenAgencia: GetResumenAgenciaUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(AsesorUiState(usuario = getUsuarioActual().value))
    val uiState = _uiState.asStateFlow()

    fun cargarResumen() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getResumenAgencia()
                .onSuccess { resumen -> _uiState.update { it.copy(resumen = resumen, isLoading = false) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.mostrarMensaje(e.message ?: "No se pudo cargar el estado de la agencia")
                }
        }
    }

    fun onCodigoChange(valor: String) = _uiState.update { it.copy(codigo = valor.uppercase()) }

    fun buscar(onBuscar: (String) -> Unit) {
        val codigo = _uiState.value.codigo.trim()
        if (codigo.isBlank()) {
            viewModelScope.launch { eventBus.mostrarMensaje("Ingresa el código alfanumérico del pre-registro") }
        } else {
            onBuscar(codigo)
        }
    }
}
