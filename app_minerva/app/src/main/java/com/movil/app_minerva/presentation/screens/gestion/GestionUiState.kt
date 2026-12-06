package com.movil.app_minerva.presentation.screens.gestion

import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.EstadoEnvio

enum class TabGestion(val etiqueta: String, val estado: EstadoEnvio) {
    POR_DESPACHAR("Por despachar", EstadoEnvio.RECEPCIONADO),
    EN_TRANSITO("En tránsito", EstadoEnvio.EN_TRANSITO),
    POR_ENTREGAR("Por entregar", EstadoEnvio.LISTO_RECOJO)
}

/** Diálogo abierto sobre un envío. */
sealed interface DialogoGestion {
    val envio: Envio
    data class Despacho(override val envio: Envio, val unidad: String = "", val placa: String = "", val conductor: String = "") : DialogoGestion
    data class Llegada(override val envio: Envio) : DialogoGestion
    data class Entrega(override val envio: Envio, val documento: String = "", val pin: String = "", val error: String? = null) : DialogoGestion
}

data class GestionUiState(
    val envios: List<Envio> = emptyList(),
    val tab: TabGestion = TabGestion.POR_DESPACHAR,
    val busqueda: String = "",
    val dialogo: DialogoGestion? = null,
    val isLoading: Boolean = false,
    val isGuardando: Boolean = false
) {
    fun conteo(tab: TabGestion) = envios.count { it.estado == tab.estado }

    val visibles: List<Envio>
        get() = envios.filter { it.estado == tab.estado }
            .filter { busqueda.isBlank() || it.guia.contains(busqueda.trim(), true) || it.destinatario.nombres.contains(busqueda.trim(), true) }
}
