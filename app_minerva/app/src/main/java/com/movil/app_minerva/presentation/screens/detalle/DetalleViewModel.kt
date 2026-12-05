package com.movil.app_minerva.presentation.screens.detalle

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
class DetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getEnvio: GetEnvioUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val guia: String = savedStateHandle[RutasNav.ARG_GUIA] ?: ""

    private val _uiState = MutableStateFlow(DetalleUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getEnvio(guia)
                .onSuccess { envio -> _uiState.update { it.copy(envio = envio, isLoading = false) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message ?: "No se encontró el envío") } }
        }
    }

    fun onTab(tab: TabDetalle) = _uiState.update { it.copy(tab = tab) }

    fun avisar(mensaje: String) {
        viewModelScope.launch { eventBus.mostrarMensaje(mensaje) }
    }
}
