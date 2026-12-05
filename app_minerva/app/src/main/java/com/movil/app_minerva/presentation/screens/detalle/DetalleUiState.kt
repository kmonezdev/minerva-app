package com.movil.app_minerva.presentation.screens.detalle

import com.movil.app_minerva.domain.model.Envio

enum class TabDetalle(val etiqueta: String) {
    LINEA_TIEMPO("Línea de tiempo"),
    REQUISITOS("Requisitos retiro"),
    GUIA_COSTO("Guía & Costo")
}

data class DetalleUiState(
    val envio: Envio? = null,
    val tab: TabDetalle = TabDetalle.LINEA_TIEMPO,
    val isLoading: Boolean = false,
    val error: String? = null
)
