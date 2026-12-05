package com.movil.app_minerva.presentation.screens.mapa

import com.movil.app_minerva.domain.model.Envio

data class MapaUiState(
    val envio: Envio? = null,
    val zoom: Float = 1f,
    val isLoading: Boolean = false,
    val error: String? = null
)
