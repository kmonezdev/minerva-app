package com.movil.app_minerva.domain.repository

import com.movil.app_minerva.data.remote.api.AgenciaApiService
import com.movil.app_minerva.data.remote.dto.requireData
import com.movil.app_minerva.domain.model.Agencia
import javax.inject.Inject

class AgenciaRepositoryImpl @Inject constructor(private val api: AgenciaApiService) : AgenciaRepository {

    override suspend fun getAgencias(departamento: String?): Result<List<Agencia>> = runCatching {
        api.getAgencias(departamento).requireData().map { it.toDomain() }
    }

    override suspend fun getDepartamentos(): Result<List<String>> = runCatching {
        api.getDepartamentos().requireData()
    }
}
