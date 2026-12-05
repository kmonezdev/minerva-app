package com.movil.app_minerva.domain.repository

import com.movil.app_minerva.domain.model.Agencia

interface AgenciaRepository {
    suspend fun getAgencias(departamento: String? = null): Result<List<Agencia>>
    suspend fun getDepartamentos(): Result<List<String>>
}
