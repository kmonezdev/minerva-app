package com.movil.app_minerva.presentation.screens.preregistro

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.domain.usecase.GetPreRegistroUseCase
import com.movil.app_minerva.presentation.event.UiEventBus
import com.movil.app_minerva.presentation.navigation.RutasNav
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MiPreRegistroUiState(
    val preRegistro: PreRegistro? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/** Consulta de un pre-registro ya generado (desde "Mis pre-registros"). */
@HiltViewModel
class MiPreRegistroViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPreRegistro: GetPreRegistroUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val codigo: String = savedStateHandle[RutasNav.ARG_CODIGO] ?: ""

    private val _uiState = MutableStateFlow(MiPreRegistroUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getPreRegistro(codigo)
                .onSuccess { pre -> _uiState.update { it.copy(preRegistro = pre, isLoading = false) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    fun avisar(mensaje: String) {
        viewModelScope.launch { eventBus.mostrarMensaje(mensaje) }
    }
}
