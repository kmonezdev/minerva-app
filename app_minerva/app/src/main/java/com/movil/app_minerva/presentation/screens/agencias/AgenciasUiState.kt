package com.movil.app_minerva.presentation.screens.agencias

import com.movil.app_minerva.domain.model.Agencia

data class AgenciasUiState(
    val agencias: List<Agencia> = emptyList(),
    val departamento: String? = null,
    val seleccionada: Agencia? = null,
    val isLoading: Boolean = false
) {
    val departamentos: List<String> get() = agencias.map { it.departamento }.distinct()
    val filtradas: List<Agencia> get() = agencias.filter { departamento == null || it.departamento == departamento }
}
