package com.movil.app_minerva.domain.usecase

import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.domain.model.ResumenAgencia
import com.movil.app_minerva.domain.repository.AgenciaRepository
import com.movil.app_minerva.domain.repository.EnvioRepository
import javax.inject.Inject

class GetAgenciasUseCase @Inject constructor(private val repository: AgenciaRepository) {
    suspend operator fun invoke(departamento: String? = null): Result<List<Agencia>> =
        repository.getAgencias(departamento)
}

class GetDepartamentosUseCase @Inject constructor(private val repository: AgenciaRepository) {
    suspend operator fun invoke(): Result<List<String>> = repository.getDepartamentos()
}

class GetResumenAgenciaUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(): Result<ResumenAgencia> = repository.getResumenAgencia()
}
