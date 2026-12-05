package com.movil.app_minerva.presentation.screens.cotizador

import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.domain.model.Cotizacion

data class CotizadorUiState(
    val agencias: List<Agencia> = emptyList(),
    val origen: Agencia? = null,
    val destino: Agencia? = null,
    val peso: String = "5.0",
    val largo: String = "35",
    val ancho: String = "25",
    val alto: String = "20",
    val cotizacion: Cotizacion? = null,
    val isLoading: Boolean = false,
    val isCalculando: Boolean = false
) {
    val pesoVolumetrico: Double
        get() = (largo.toIntOrNull() ?: 0) * (ancho.toIntOrNull() ?: 0) * (alto.toIntOrNull() ?: 0) / 5000.0
}
