package com.movil.app_minerva.presentation.screens.asesor

import com.movil.app_minerva.domain.model.ResumenAgencia
import com.movil.app_minerva.domain.model.Usuario

data class AsesorUiState(
    val usuario: Usuario? = null,
    val resumen: ResumenAgencia? = null,
    val codigo: String = "",
    val isLoading: Boolean = false
)
