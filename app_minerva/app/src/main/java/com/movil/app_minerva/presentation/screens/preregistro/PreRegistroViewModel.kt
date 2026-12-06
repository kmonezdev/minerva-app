package com.movil.app_minerva.presentation.screens.preregistro

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.domain.model.ModalidadPago
import com.movil.app_minerva.domain.model.Persona
import com.movil.app_minerva.domain.model.SolicitudPreRegistro
import com.movil.app_minerva.domain.model.TipoBulto
import com.movil.app_minerva.domain.model.TipoDocumento
import com.movil.app_minerva.domain.usecase.AdjuntarEvidenciasBorradorUseCase
import com.movil.app_minerva.domain.usecase.CrearPreRegistroUseCase
import com.movil.app_minerva.domain.usecase.GetAgenciasUseCase
import com.movil.app_minerva.domain.usecase.GetUsuarioActualUseCase
import com.movil.app_minerva.presentation.event.UiEventBus
import com.movil.app_minerva.presentation.navigation.RutasNav
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel compartido por los 3 pasos del pre-registro (está asociado al grafo anidado
 * [RutasNav.PRE_REGISTRO_FLOW]). Puede recibir origen/destino desde el cotizador.
 */
@HiltViewModel
class PreRegistroViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAgencias: GetAgenciasUseCase,
    private val crearPreRegistro: CrearPreRegistroUseCase,
    private val adjuntarEvidenciasBorrador: AdjuntarEvidenciasBorradorUseCase,
    private val getUsuarioActual: GetUsuarioActualUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val origenInicial: String? = savedStateHandle[RutasNav.ARG_ORIGEN]
    private val destinoInicial: String? = savedStateHandle[RutasNav.ARG_DESTINO]

    // Peso y medidas que vienen del cotizador (si se entra desde ahí).
    private val _uiState = MutableStateFlow(
        PreRegistroUiState().let { base ->
            base.copy(
                peso = savedStateHandle.get<String>(RutasNav.ARG_PESO) ?: base.peso,
                largo = savedStateHandle.get<String>(RutasNav.ARG_LARGO) ?: base.largo,
                ancho = savedStateHandle.get<String>(RutasNav.ARG_ANCHO) ?: base.ancho,
                alto = savedStateHandle.get<String>(RutasNav.ARG_ALTO) ?: base.alto
            )
        }
    )
    val uiState = _uiState.asStateFlow()

    init {
        cargarAgencias()
    }

    private fun cargarAgencias() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getAgencias()
                .onSuccess { agencias ->
                    val origen = agencias.firstOrNull { it.id == origenInicial } ?: agencias.firstOrNull()
                    val destino = agencias.firstOrNull { it.id == destinoInicial }
                        ?: agencias.firstOrNull { it.departamento != origen?.departamento }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            agencias = agencias,
                            departamentos = agencias.map(Agencia::departamento).distinct(),
                            departamentoOrigen = origen?.departamento,
                            departamentoDestino = destino?.departamento,
                            origen = origen,
                            destino = destino,
                            rutaConfirmada = origenInicial != null && destinoInicial != null
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.mostrarMensaje(e.message ?: "No se pudieron cargar las agencias")
                }
        }
    }

    // --- Paso 1 ---
    fun onDepartamentoOrigen(dep: String) = _uiState.update {
        it.copy(departamentoOrigen = dep, origen = it.agencias.firstOrNull { a -> a.departamento == dep }, rutaConfirmada = false)
    }

    fun onDepartamentoDestino(dep: String) = _uiState.update {
        it.copy(departamentoDestino = dep, destino = it.agencias.firstOrNull { a -> a.departamento == dep }, rutaConfirmada = false)
    }

    fun onOrigen(agencia: Agencia) = _uiState.update { it.copy(origen = agencia, rutaConfirmada = false) }
    fun onDestino(agencia: Agencia) = _uiState.update { it.copy(destino = agencia, rutaConfirmada = false) }

    fun confirmarRuta() {
        val estado = _uiState.value
        val mensaje = when {
            estado.origen == null || estado.destino == null -> "Selecciona la agencia de origen y de destino"
            estado.origen.id == estado.destino.id -> "El origen y el destino deben ser distintos"
            else -> null
        }
        if (mensaje != null) {
            viewModelScope.launch { eventBus.mostrarMensaje(mensaje) }
        } else {
            _uiState.update { it.copy(rutaConfirmada = true) }
        }
    }

    // --- Paso 2 ---
    fun onTipoDocumento(tipo: TipoDocumento) =
        _uiState.update { it.copy(tipoDocumento = tipo, numeroDocumento = it.numeroDocumento.take(tipo.longitud)) }

    fun onNumeroDocumento(valor: String) =
        _uiState.update { it.copy(numeroDocumento = valor.filter(Char::isDigit).take(it.tipoDocumento.longitud)) }

    fun onNombres(valor: String) = _uiState.update { it.copy(nombres = valor) }
    fun onTelefono(valor: String) = _uiState.update { it.copy(telefono = valor.filter(Char::isDigit).take(9)) }
    fun onTipoBulto(tipo: TipoBulto) = _uiState.update { it.copy(tipoBulto = tipo) }
    fun onDescripcion(valor: String) = _uiState.update { it.copy(descripcion = valor.take(PreRegistroUiState.MAX_DESCRIPCION)) }
    fun onPeso(valor: String) = _uiState.update { it.copy(peso = valor.filtrarDecimal()) }
    fun onLargo(valor: String) = _uiState.update { it.copy(largo = valor.filter(Char::isDigit).take(3)) }
    fun onAncho(valor: String) = _uiState.update { it.copy(ancho = valor.filter(Char::isDigit).take(3)) }
    fun onAlto(valor: String) = _uiState.update { it.copy(alto = valor.filter(Char::isDigit).take(3)) }
    fun onModalidadPago(modalidad: ModalidadPago) = _uiState.update { it.copy(modalidadPago = modalidad) }

    fun generarPreRegistro(onGenerado: () -> Unit) {
        _uiState.update { it.copy(intentoGenerar = true) }
        val estado = _uiState.value
        val origen = estado.origen
        val destino = estado.destino
        if (!estado.paso2Valido || origen == null || destino == null) return
        val usuario = getUsuarioActual().value ?: run {
            avisar("Inicia sesión para generar el pre-registro")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            crearPreRegistro(
                SolicitudPreRegistro(
                    origen = origen,
                    destino = destino,
                    remitente = Persona(
                        usuario.nombres.ifBlank { "Cliente ${usuario.numeroDocumento}" },
                        usuario.tipoDocumento, usuario.numeroDocumento, usuario.telefono
                    ),
                    destinatario = Persona(estado.nombres.trim(), estado.tipoDocumento, estado.numeroDocumento, estado.telefono),
                    carga = estado.carga(),
                    montoEstimado = estado.montoEstimado,
                    modalidadPago = estado.modalidadPago
                )
            ).onSuccess { pre ->
                // Las evidencias adjuntadas en el paso 2 se vinculan ahora al código real.
                adjuntarEvidenciasBorrador(pre.codigo)
                    .onSuccess { n -> if (n > 0) eventBus.mostrarMensaje("$n evidencia(s) vinculadas a ${pre.codigo}") }
                    .onFailure { e -> eventBus.mostrarMensaje("Pre-registro generado, pero no se adjuntaron las evidencias: ${e.message}") }
                _uiState.update { it.copy(isLoading = false, preRegistro = pre) }
                onGenerado()
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false) }
                eventBus.mostrarMensaje(e.message ?: "No se pudo generar el pre-registro")
            }
        }
    }

    fun avisar(mensaje: String) {
        viewModelScope.launch { eventBus.mostrarMensaje(mensaje) }
    }
}

internal fun String.filtrarDecimal(): String {
    val limpio = replace(',', '.').filter { it.isDigit() || it == '.' }
    val partes = limpio.split('.')
    return if (partes.size > 1) partes[0].take(4) + "." + partes[1].take(2) else limpio.take(4)
}
