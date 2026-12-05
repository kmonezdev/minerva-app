package com.movil.app_minerva.presentation.screens.cotizador

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.domain.usecase.CotizarEnvioUseCase
import com.movil.app_minerva.domain.usecase.GetAgenciasUseCase
import com.movil.app_minerva.presentation.event.UiEventBus
import com.movil.app_minerva.presentation.screens.preregistro.filtrarDecimal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CotizadorViewModel @Inject constructor(
    private val getAgencias: GetAgenciasUseCase,
    private val cotizarEnvio: CotizarEnvioUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(CotizadorUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getAgencias()
                .onSuccess { agencias ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            agencias = agencias,
                            origen = agencias.firstOrNull { a -> a.ciudad == "Lima" },
                            destino = agencias.firstOrNull { a -> a.ciudad == "Arequipa" }
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.mostrarMensaje(e.message ?: "No se pudieron cargar las agencias")
                }
        }
    }

    fun onOrigen(agencia: Agencia) = _uiState.update { it.copy(origen = agencia, cotizacion = null) }
    fun onDestino(agencia: Agencia) = _uiState.update { it.copy(destino = agencia, cotizacion = null) }
    fun intercambiar() = _uiState.update { it.copy(origen = it.destino, destino = it.origen, cotizacion = null) }
    fun onPeso(v: String) = _uiState.update { it.copy(peso = v.filtrarDecimal(), cotizacion = null) }
    fun onLargo(v: String) = _uiState.update { it.copy(largo = v.filter(Char::isDigit).take(3), cotizacion = null) }
    fun onAncho(v: String) = _uiState.update { it.copy(ancho = v.filter(Char::isDigit).take(3), cotizacion = null) }
    fun onAlto(v: String) = _uiState.update { it.copy(alto = v.filter(Char::isDigit).take(3), cotizacion = null) }

    fun calcular() {
        val estado = _uiState.value
        val origen = estado.origen
        val destino = estado.destino
        if (origen == null || destino == null) {
            viewModelScope.launch { eventBus.mostrarMensaje("Selecciona origen y destino") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isCalculando = true) }
            cotizarEnvio(
                origen.id, destino.id,
                estado.peso.toDoubleOrNull() ?: 0.0,
                estado.largo.toIntOrNull() ?: 0,
                estado.ancho.toIntOrNull() ?: 0,
                estado.alto.toIntOrNull() ?: 0
            ).onSuccess { cot ->
                _uiState.update { it.copy(isCalculando = false, cotizacion = cot) }
            }.onFailure { e ->
                _uiState.update { it.copy(isCalculando = false) }
                eventBus.mostrarMensaje(e.message ?: "No se pudo calcular la tarifa")
            }
        }
    }

    fun mostrarRestricciones() {
        viewModelScope.launch {
            eventBus.mostrarMensaje("Restringido: explosivos, inflamables, dinero en efectivo, animales vivos y perecibles sin embalaje.")
        }
    }
}
