package com.movil.app_minerva.presentation.screens.evidencia

import com.movil.app_minerva.domain.model.Evidencia

data class EvidenciaUiState(
    val codigo: String = "",
    val evidencias: List<Evidencia> = emptyList(),
    val isLoading: Boolean = false,
    val isGuardando: Boolean = false
) {
    val fotos: Int get() = evidencias.count { !it.esVideo }
    val videos: Int get() = evidencias.count { it.esVideo }
    val totalMb: Double get() = evidencias.sumOf { it.tamanoMb }
    val puedeAgregarFoto: Boolean get() = fotos < MAX_FOTOS
    val puedeAgregarVideo: Boolean get() = videos < MAX_VIDEOS

    companion object {
        const val MAX_FOTOS = 3
        const val MAX_VIDEOS = 1
        const val MAX_MB = 25.0
    }
}
