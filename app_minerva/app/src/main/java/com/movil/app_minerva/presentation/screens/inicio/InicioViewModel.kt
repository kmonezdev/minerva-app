package com.movil.app_minerva.presentation.screens.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.usecase.GetUsuarioActualUseCase
import com.movil.app_minerva.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InicioViewModel @Inject constructor(
    getUsuarioActual: GetUsuarioActualUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val guia = MutableStateFlow("")

    val uiState = combine(getUsuarioActual(), guia) { usuario, guia ->
        InicioUiState(usuario = usuario, guiaRastreo = guia)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InicioUiState())

    fun onGuiaChange(valor: String) {
        guia.value = valor.uppercase()
    }

    fun rastrear(onRastrear: (String) -> Unit) {
        val codigo = guia.value.trim()
        if (codigo.isBlank()) {
            viewModelScope.launch { eventBus.mostrarMensaje("Ingresa tu número de guía") }
            return
        }
        onRastrear(codigo)
    }
}
