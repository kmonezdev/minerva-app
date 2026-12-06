package com.movil.app_minerva.presentation.screens.evidencia

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.model.Evidencia
import com.movil.app_minerva.domain.model.ReglasEvidencia
import com.movil.app_minerva.domain.usecase.GetEvidenciasUseCase
import com.movil.app_minerva.domain.usecase.GuardarEvidenciasUseCase
import com.movil.app_minerva.domain.usecase.LeerArchivoUseCase
import com.movil.app_minerva.domain.usecase.ObtenerMiniaturaUseCase
import com.movil.app_minerva.presentation.event.UiEventBus
import com.movil.app_minerva.presentation.navigation.RutasNav
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class EvidenciaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getEvidencias: GetEvidenciasUseCase,
    private val guardarEvidencias: GuardarEvidenciasUseCase,
    private val leerArchivo: LeerArchivoUseCase,
    private val obtenerMiniatura: ObtenerMiniaturaUseCase,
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

    /**
     * Agrega los archivos elegidos en la galería. Valida formato (JPG, PNG o MP4), cantidad
     * (3 fotos y 1 video), duración del video y el límite total de 25 MB.
     */
    fun agregarDesdeGaleria(uris: List<String>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLeyendoArchivos = true) }
            val rechazos = mutableListOf<String>()
            for (uri in uris) {
                val info = leerArchivo(uri).getOrElse {
                    rechazos += "No se pudo leer un archivo (${it.message})"
                    continue
                }
                val estado = _uiState.value
                val motivo = ReglasEvidencia.motivoRechazo(info, estado.fotos, estado.videos, estado.totalMb)
                if (motivo != null) {
                    rechazos += "${info.nombre}: $motivo"
                    continue
                }
                val evidencia = Evidencia(
                    id = "LOCAL-${UUID.randomUUID()}",
                    nombreArchivo = ReglasEvidencia.nombreArchivo(info, sello()),
                    tamanoMb = info.tamanoMb,
                    descripcion = if (info.esVideo) "Video de la carga (${(info.duracionMs ?: 0) / 1000} s)" else "Foto de la carga",
                    validacion = ReglasEvidencia.VALIDACION_GALERIA,
                    esVideo = info.esVideo,
                    uriLocal = uri
                )
                _uiState.update { it.copy(evidencias = it.evidencias + evidencia) }
            }
            _uiState.update { it.copy(isLeyendoArchivos = false) }
            if (rechazos.isNotEmpty()) eventBus.mostrarMensaje(rechazos.joinToString("\n"))
        }
    }

    private var correlativo = 0
    private fun sello(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + (++correlativo).let { if (it > 1) "_$it" else "" }

    /** La cámara todavía no está integrada: se orienta a usar la galería. */
    fun capturaNoDisponible() = avisar("La cámara aún no está integrada. Toma la foto con la app de cámara y elígela desde Galería.")

    /** Miniatura del archivo local (antes de subir) o del archivo ya guardado en S3. */
    suspend fun miniatura(evidencia: Evidencia): ByteArray? {
        val origen = evidencia.uriLocal ?: evidencia.urlDescarga ?: return null
        return obtenerMiniatura(origen, evidencia.esVideo).getOrNull()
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
