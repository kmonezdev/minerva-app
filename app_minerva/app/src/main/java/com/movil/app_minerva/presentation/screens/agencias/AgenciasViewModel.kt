package com.movil.app_minerva.presentation.screens.agencias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.domain.usecase.GetAgenciasUseCase
import com.movil.app_minerva.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AgenciasViewModel @Inject constructor(
    private val getAgencias: GetAgenciasUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(AgenciasUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getAgencias()
                .onSuccess { lista -> _uiState.update { it.copy(agencias = lista, isLoading = false) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.mostrarMensaje(e.message ?: "No se pudieron cargar las agencias")
                }
        }
    }

    fun onDepartamento(dep: String?) = _uiState.update { it.copy(departamento = dep) }
    fun onSeleccion(agencia: Agencia) = _uiState.update {
        it.copy(seleccionada = if (it.seleccionada?.id == agencia.id) null else agencia)
    }
}
