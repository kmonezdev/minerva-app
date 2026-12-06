package com.movil.app_minerva.presentation.screens.seguimiento

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.usecase.GetEnvioUseCase
import com.movil.app_minerva.domain.usecase.GetMisEnviosUseCase
import com.movil.app_minerva.domain.usecase.GetMisPreRegistrosUseCase
import com.movil.app_minerva.presentation.event.UiEventBus
import com.movil.app_minerva.presentation.navigation.RutasNav
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeguimientoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMisEnvios: GetMisEnviosUseCase,
    private val getMisPreRegistros: GetMisPreRegistrosUseCase,
    private val getEnvio: GetEnvioUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SeguimientoUiState(busqueda = savedStateHandle.get<String>(RutasNav.ARG_GUIA).orEmpty())
    )
    val uiState = _uiState.asStateFlow()

    fun cargarEnvios() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.envios.isEmpty()) }
            getMisPreRegistros().onSuccess { pre -> _uiState.update { it.copy(preRegistros = pre) } }
            getMisEnvios()
                .onSuccess { envios -> _uiState.update { it.copy(envios = envios, isLoading = false) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.mostrarMensaje(e.message ?: "No se pudieron cargar tus envíos")
                }
        }
    }

    fun onFiltro(filtro: FiltroEnvio) = _uiState.update { it.copy(filtro = filtro) }
    fun onBusqueda(valor: String) = _uiState.update { it.copy(busqueda = valor.uppercase()) }

    fun buscar(onEncontrado: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBuscando = true) }
            getEnvio(_uiState.value.busqueda)
                .onSuccess { envio ->
                    _uiState.update { it.copy(isBuscando = false) }
                    onEncontrado(envio.guia)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isBuscando = false) }
                    eventBus.mostrarMensaje(e.message ?: "Guía no encontrada")
                }
        }
    }

    fun avisar(mensaje: String) {
        viewModelScope.launch { eventBus.mostrarMensaje(mensaje) }
    }
}
