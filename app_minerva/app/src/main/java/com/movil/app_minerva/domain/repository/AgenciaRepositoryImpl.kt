package com.movil.app_minerva.domain.repository

import com.movil.app_minerva.data.remote.api.AgenciaApiService
import com.movil.app_minerva.data.remote.apiCall
import com.movil.app_minerva.domain.model.Agencia
import javax.inject.Inject

class AgenciaRepositoryImpl @Inject constructor(private val api: AgenciaApiService) : AgenciaRepository {

    override suspend fun getAgencias(departamento: String?): Result<List<Agencia>> = runCatching {
        apiCall { api.getAgencias(departamento) }.items.orEmpty().map { it.toDomain() }.sortedBy { it.nombre }
    }

    /** La API no tiene endpoint de departamentos: se obtienen de las agencias. */
    override suspend fun getDepartamentos(): Result<List<String>> =
        getAgencias().map { agencias -> agencias.map { it.departamento }.distinct().sorted() }
}
