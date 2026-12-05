package com.movil.app_minerva.presentation.screens.validacion

import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.domain.model.Recepcion
import com.movil.app_minerva.domain.model.Usuario

enum class ModoValidacion { ESCANEO, MANUAL }

data class ValidacionUiState(
    val asesor: Usuario? = null,
    val modo: ModoValidacion = ModoValidacion.ESCANEO,
    val codigo: String = "",
    val linterna: Boolean = false,
    val preRegistro: PreRegistro? = null,
    val pesoReal: String = "",
    val recepcion: Recepcion? = null,
    val isBuscando: Boolean = false,
    val isConfirmando: Boolean = false,
    val error: String? = null
) {
    val pesoRealKg: Double get() = pesoReal.toDoubleOrNull() ?: 0.0
    val variacionKg: Double get() = pesoRealKg - (preRegistro?.carga?.pesoKg ?: 0.0)
    val totalLiquidar: Double get() = if (pesoRealKg > 0) TARIFA_MINIMA + pesoRealKg * TARIFA_KG + RECARGO else 0.0

    companion object {
        const val TARIFA_MINIMA = 12.0
        const val TARIFA_KG = 6.0
        const val RECARGO = 3.70
        /** Código demostrativo que "lee" el escáner simulado. */
        const val CODIGO_DEMO = "MVS-7K4P2Q"
    }
}
