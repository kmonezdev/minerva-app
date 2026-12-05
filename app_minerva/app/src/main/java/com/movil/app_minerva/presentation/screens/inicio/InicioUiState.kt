package com.movil.app_minerva.presentation.screens.inicio

import com.movil.app_minerva.domain.model.Usuario

data class InicioUiState(
    val usuario: Usuario? = null,
    val guiaRastreo: String = ""
)
