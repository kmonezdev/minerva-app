package com.movil.app_minerva.presentation.screens.mapa

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.usecase.GetEnvioUseCase
import com.movil.app_minerva.presentation.event.UiEventBus
import com.movil.app_minerva.presentation.navigation.RutasNav
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getEnvio: GetEnvioUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val guia: String = savedStateHandle[RutasNav.ARG_GUIA] ?: ""

    private val _uiState = MutableStateFlow(MapaUiState())
    val uiState = _uiState.asStateFlow()

    init {
        actualizar()
    }

    fun actualizar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.envio == null, error = null) }
            getEnvio(guia)
                .onSuccess { envio ->
                    _uiState.update { it.copy(envio = envio, isLoading = false) }
                    if (envio.rastreo == null) eventBus.mostrarMensaje("Este envío no tiene unidad en ruta")
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    fun zoomIn() = _uiState.update { it.copy(zoom = (it.zoom + 0.25f).coerceAtMost(2f)) }
    fun zoomOut() = _uiState.update { it.copy(zoom = (it.zoom - 0.25f).coerceAtLeast(0.75f)) }
    fun centrar() = _uiState.update { it.copy(zoom = 1f) }

    fun avisar(mensaje: String) {
        viewModelScope.launch { eventBus.mostrarMensaje(mensaje) }
    }
}
