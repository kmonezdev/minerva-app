package com.movil.app_minerva.presentation.screens.gestion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.usecase.DespacharEnvioUseCase
import com.movil.app_minerva.domain.usecase.EntregarEnvioUseCase
import com.movil.app_minerva.domain.usecase.GetEnviosEnGestionUseCase
import com.movil.app_minerva.domain.usecase.RegistrarLlegadaUseCase
import com.movil.app_minerva.domain.usecase.UnidadDespacho
import com.movil.app_minerva.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GestionViewModel @Inject constructor(
    private val getEnviosEnGestion: GetEnviosEnGestionUseCase,
    private val despacharEnvio: DespacharEnvioUseCase,
    private val registrarLlegada: RegistrarLlegadaUseCase,
    private val entregarEnvio: EntregarEnvioUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(GestionUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getEnviosEnGestion()
                .onSuccess { envios -> _uiState.update { it.copy(envios = envios, isLoading = false) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.mostrarMensaje(e.message ?: "No se pudieron cargar los envíos")
                }
        }
    }

    fun onTab(tab: TabGestion) = _uiState.update { it.copy(tab = tab) }
    fun onBusqueda(valor: String) = _uiState.update { it.copy(busqueda = valor) }

    /** Abre el diálogo de la acción que corresponde al estado del envío. */
    fun abrirAccion(envio: Envio) = _uiState.update {
        it.copy(
            dialogo = when (it.tab) {
                TabGestion.POR_DESPACHAR -> DialogoGestion.Despacho(envio)
                TabGestion.EN_TRANSITO -> DialogoGestion.Llegada(envio)
                TabGestion.POR_ENTREGAR -> DialogoGestion.Entrega(envio)
            }
        )
    }

    fun cerrarDialogo() = _uiState.update { it.copy(dialogo = null) }

    fun onDespacho(unidad: String? = null, placa: String? = null, conductor: String? = null) = _uiState.update { s ->
        val d = s.dialogo as? DialogoGestion.Despacho ?: return@update s
        s.copy(dialogo = d.copy(unidad = unidad ?: d.unidad, placa = placa?.uppercase() ?: d.placa, conductor = conductor ?: d.conductor))
    }

    fun onEntrega(documento: String? = null, pin: String? = null) = _uiState.update { s ->
        val d = s.dialogo as? DialogoGestion.Entrega ?: return@update s
        s.copy(dialogo = d.copy(
            documento = documento?.filter(Char::isDigit)?.take(11) ?: d.documento,
            pin = pin?.filter(Char::isDigit)?.take(4) ?: d.pin,
            error = null
        ))
    }

    fun confirmar() {
        val dialogo = _uiState.value.dialogo ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isGuardando = true) }
            val resultado = when (dialogo) {
                is DialogoGestion.Despacho -> despacharEnvio(dialogo.envio, UnidadDespacho(dialogo.unidad.trim(), dialogo.placa.trim(), dialogo.conductor.trim()))
                is DialogoGestion.Llegada -> registrarLlegada(dialogo.envio)
                is DialogoGestion.Entrega -> entregarEnvio(dialogo.envio, dialogo.documento, dialogo.pin)
            }
            resultado
                .onSuccess { actualizado ->
                    _uiState.update { s ->
                        s.copy(
                            isGuardando = false,
                            dialogo = null,
                            envios = s.envios.map { if (it.guia == actualizado.guia) actualizado else it }
                        )
                    }
                    eventBus.mostrarMensaje("${actualizado.guia}: ${actualizado.estado.etiqueta}")
                }
                .onFailure { e ->
                    if (dialogo is DialogoGestion.Entrega) {
                        // El error de verificación se muestra dentro del diálogo.
                        _uiState.update { it.copy(isGuardando = false, dialogo = dialogo.copy(error = e.message)) }
                    } else {
                        _uiState.update { it.copy(isGuardando = false) }
                        eventBus.mostrarMensaje(e.message ?: "No se pudo actualizar el envío")
                    }
                }
        }
    }
}
