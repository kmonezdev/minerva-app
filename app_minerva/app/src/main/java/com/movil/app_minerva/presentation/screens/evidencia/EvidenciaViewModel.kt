package com.movil.app_minerva.presentation.screens.evidencia

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.model.Evidencia
import com.movil.app_minerva.domain.usecase.GetEvidenciasUseCase
import com.movil.app_minerva.domain.usecase.GuardarEvidenciasUseCase
import com.movil.app_minerva.presentation.event.UiEventBus
import com.movil.app_minerva.presentation.navigation.RutasNav
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EvidenciaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getEvidencias: GetEvidenciasUseCase,
    private val guardarEvidencias: GuardarEvidenciasUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val codigo: String = savedStateHandle[RutasNav.ARG_CODIGO] ?: RutasNav.CODIGO_BORRADOR

    private val _uiState = MutableStateFlow(EvidenciaUiState(codigo = codigo))
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getEvidencias(codigo)
                .onSuccess { lista -> _uiState.update { it.copy(evidencias = lista, isLoading = false) } }
                .onFailure { _uiState.update { it.copy(isLoading = false) } }
        }
    }

    /** Simula una captura de cámara (en producción se integraría CameraX / ActivityResult). */
    fun tomarFoto(origen: String = "cámara") {
        val estado = _uiState.value
        if (!estado.puedeAgregarFoto) {
            avisar("Máximo ${EvidenciaUiState.MAX_FOTOS} fotografías por bulto")
            return
        }
        val n = estado.fotos + 1
        val sugerencias = listOf(
            "Frente con cinta de seguridad" to "Legibilidad comprobada",
            "Cotización volumétrica" to "Cinta métrica visible",
            "Etiqueta de remitente/destino" to "Rotulado legible"
        )
        val (descripcion, validacion) = sugerencias[(n - 1) % sugerencias.size]
        agregar(
            Evidencia(
                id = "EV-${System.currentTimeMillis()}",
                nombreArchivo = "IMG_0${n}_${if (origen == "galería") "galeria" else "captura"}.jpg",
                tamanoMb = 1.1 + n * 0.1,
                descripcion = descripcion,
                validacion = validacion
            )
        )
    }

    fun grabarVideo() {
        if (!_uiState.value.puedeAgregarVideo) {
            avisar("Solo se permite 1 video de máx. 15 s")
            return
        }
        agregar(
            Evidencia(
                id = "EV-${System.currentTimeMillis()}",
                nombreArchivo = "VID_01_embalaje.mp4",
                tamanoMb = 6.4,
                descripcion = "Recorrido 360° del embalaje (14 s)",
                validacion = "Duración válida",
                esVideo = true
            )
        )
    }

    private fun agregar(evidencia: Evidencia) {
        if (_uiState.value.totalMb + evidencia.tamanoMb > EvidenciaUiState.MAX_MB) {
            avisar("Se superó el límite de ${EvidenciaUiState.MAX_MB.toInt()} MB")
            return
        }
        _uiState.update { it.copy(evidencias = it.evidencias + evidencia) }
    }

    fun eliminar(evidencia: Evidencia) = _uiState.update { it.copy(evidencias = it.evidencias - evidencia) }

    fun guardar(onGuardado: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGuardando = true) }
            guardarEvidencias(codigo, _uiState.value.evidencias)
                .onSuccess {
                    _uiState.update { it.copy(isGuardando = false) }
                    eventBus.mostrarMensaje("Evidencia guardada y vinculada")
                    onGuardado()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isGuardando = false) }
                    eventBus.mostrarMensaje(e.message ?: "No se pudo guardar la evidencia")
                }
        }
    }

    private fun avisar(mensaje: String) {
        viewModelScope.launch { eventBus.mostrarMensaje(mensaje) }
    }
}
