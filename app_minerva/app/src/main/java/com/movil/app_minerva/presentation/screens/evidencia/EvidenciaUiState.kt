package com.movil.app_minerva.presentation.screens.evidencia

import com.movil.app_minerva.domain.model.Evidencia
import com.movil.app_minerva.domain.model.ReglasEvidencia

data class EvidenciaUiState(
    val codigo: String = "",
    val evidencias: List<Evidencia> = emptyList(),
    val isLoading: Boolean = false,
    val isGuardando: Boolean = false,
    val isLeyendoArchivos: Boolean = false
) {
    val fotos: Int get() = evidencias.count { !it.esVideo }
    val videos: Int get() = evidencias.count { it.esVideo }
    val totalMb: Double get() = evidencias.sumOf { it.tamanoMb }
    val puedeAgregarFoto: Boolean get() = fotos < MAX_FOTOS
    val puedeAgregarVideo: Boolean get() = videos < MAX_VIDEOS

    companion object {
        const val MAX_FOTOS = ReglasEvidencia.MAX_FOTOS
        const val MAX_VIDEOS = ReglasEvidencia.MAX_VIDEOS
        const val MAX_MB = ReglasEvidencia.MAX_MB
        /** Cuántos archivos se pueden elegir de una vez en el selector de la galería. */
        const val MAX_SELECCION = MAX_FOTOS + MAX_VIDEOS
    }
}
