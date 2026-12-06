package com.movil.app_minerva.presentation.screens.seguimiento

import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.EstadoEnvio
import com.movil.app_minerva.domain.model.PreRegistro

enum class FiltroEnvio(val etiqueta: String, val estado: EstadoEnvio?) {
    TODOS("Todos", null),
    EN_TRANSITO("En tránsito", EstadoEnvio.EN_TRANSITO),
    POR_RETIRAR("Por retirar", EstadoEnvio.LISTO_RECOJO),
    RECEPCIONADOS("Recepcionados", EstadoEnvio.RECEPCIONADO),
    ENTREGADOS("Entregados", EstadoEnvio.ENTREGADO)
}

data class SeguimientoUiState(
    val envios: List<Envio> = emptyList(),
    /** Pre-registros vigentes que el cliente aún debe llevar a la agencia. */
    val preRegistros: List<PreRegistro> = emptyList(),
    val filtro: FiltroEnvio = FiltroEnvio.TODOS,
    val busqueda: String = "",
    val isLoading: Boolean = false,
    val isBuscando: Boolean = false
) {
    fun conteo(filtro: FiltroEnvio): Int = envios.count { filtro.estado == null || it.estado == filtro.estado }

    val enviosFiltrados: List<Envio>
        get() = envios.filter { filtro.estado == null || it.estado == filtro.estado }
            .filter { busqueda.isBlank() || it.guia.contains(busqueda.trim(), ignoreCase = true) }
}
