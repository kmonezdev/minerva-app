package com.movil.app_minerva.presentation.screens.validacion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.usecase.ConfirmarRecepcionUseCase
import com.movil.app_minerva.domain.usecase.GetPreRegistroUseCase
import com.movil.app_minerva.domain.usecase.GetUsuarioActualUseCase
import com.movil.app_minerva.presentation.common.formato
import com.movil.app_minerva.presentation.event.UiEventBus
import com.movil.app_minerva.presentation.navigation.RutasNav
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Compartido por "Validar pre-registro" y "Recepción confirmada" (grafo [RutasNav.VALIDACION_FLOW]). */
@HiltViewModel
class ValidacionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getUsuarioActual: GetUsuarioActualUseCase,
    private val getPreRegistro: GetPreRegistroUseCase,
    private val confirmarRecepcion: ConfirmarRecepcionUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(ValidacionUiState(asesor = getUsuarioActual().value))
    val uiState = _uiState.asStateFlow()

    init {
        val codigoInicial: String? = savedStateHandle[RutasNav.ARG_CODIGO]
        if (!codigoInicial.isNullOrBlank()) {
            _uiState.update { it.copy(codigo = codigoInicial, modo = ModoValidacion.MANUAL) }
            consultar()
        }
    }

    fun onModo(modo: ModoValidacion) = _uiState.update { it.copy(modo = modo) }
    fun onCodigo(valor: String) = _uiState.update { it.copy(codigo = valor.uppercase().trim(), error = null) }
    fun onToggleLinterna() = _uiState.update { it.copy(linterna = !it.linterna) }
    fun onPesoReal(valor: String) = _uiState.update {
        it.copy(pesoReal = valor.replace(',', '.').filter { c -> c.isDigit() || c == '.' }.take(6))
    }

    /** La lectura de QR por cámara aún no está integrada: se pasa al ingreso manual. */
    fun simularEscaneo() {
        _uiState.update { it.copy(modo = ModoValidacion.MANUAL) }
        avisar("La cámara aún no está integrada. Ingresa el código del pre-registro (MVS-XXXXXX).")
    }

    /** Simula la lectura de la balanza USB (peso declarado + variación). */
    fun capturarBascula() {
        val estimado = _uiState.value.preRegistro?.carga?.pesoKg ?: return
        _uiState.update { it.copy(pesoReal = (estimado + 0.30).formato(2)) }
    }

    fun consultar() {
        val codigo = _uiState.value.codigo
        viewModelScope.launch {
            _uiState.update { it.copy(isBuscando = true, error = null) }
            getPreRegistro(codigo)
                .onSuccess { pre -> _uiState.update { it.copy(isBuscando = false, preRegistro = pre, pesoReal = "") } }
                .onFailure { e -> _uiState.update { it.copy(isBuscando = false, preRegistro = null, error = e.message) } }
        }
    }

    fun confirmar(onConfirmado: () -> Unit) {
        val estado = _uiState.value
        val pre = estado.preRegistro ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isConfirmando = true) }
            val asesor = estado.asesor?.let { a ->
                listOfNotNull(a.nombres, a.ventanilla?.let { "($it)" }).joinToString(" ")
            } ?: "Asesor de ventanilla"
            confirmarRecepcion(pre, estado.pesoRealKg, estado.totalLiquidar, asesor)
                .onSuccess { recepcion ->
                    _uiState.update { it.copy(isConfirmando = false, recepcion = recepcion) }
                    onConfirmado()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isConfirmando = false) }
                    eventBus.mostrarMensaje(e.message ?: "No se pudo confirmar la recepción")
                }
        }
    }

    fun nuevaValidacion() {
        _uiState.update { ValidacionUiState(asesor = it.asesor) }
    }

    fun avisar(mensaje: String) {
        viewModelScope.launch { eventBus.mostrarMensaje(mensaje) }
    }
}
