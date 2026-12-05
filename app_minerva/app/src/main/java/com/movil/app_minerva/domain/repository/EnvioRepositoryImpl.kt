package com.movil.app_minerva.domain.repository

import com.movil.app_minerva.data.remote.api.AgenciaApiService
import com.movil.app_minerva.data.remote.api.EnvioApiService
import com.movil.app_minerva.data.remote.dto.CotizacionRequestDto
import com.movil.app_minerva.data.remote.dto.RecepcionRequestDto
import com.movil.app_minerva.data.remote.dto.requireData
import com.movil.app_minerva.data.remote.dto.toDto
import com.movil.app_minerva.domain.model.Cotizacion
import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.Evidencia
import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.domain.model.Recepcion
import com.movil.app_minerva.domain.model.ResumenAgencia
import com.movil.app_minerva.domain.model.SolicitudPreRegistro
import javax.inject.Inject

class EnvioRepositoryImpl @Inject constructor(
    private val api: EnvioApiService,
    private val agenciaApi: AgenciaApiService
) : EnvioRepository {

    override suspend fun getMisEnvios(): Result<List<Envio>> = runCatching {
        api.getMisEnvios().requireData().map { it.toDomain() }
    }

    override suspend fun getEnvio(guia: String): Result<Envio> = runCatching {
        api.getEnvio(guia.trim().uppercase()).requireData().toDomain()
    }

    override suspend fun cotizar(
        origenId: String, destinoId: String, pesoKg: Double, largo: Int, ancho: Int, alto: Int
    ): Result<Cotizacion> = runCatching {
        api.cotizar(CotizacionRequestDto(origenId, destinoId, pesoKg, largo, ancho, alto)).requireData().toDomain()
    }

    override suspend fun crearPreRegistro(solicitud: SolicitudPreRegistro): Result<PreRegistro> = runCatching {
        api.crearPreRegistro(solicitud.toDto()).requireData().toDomain()
    }

    override suspend fun getPreRegistro(codigo: String): Result<PreRegistro> = runCatching {
        api.getPreRegistro(codigo.trim().uppercase()).requireData().toDomain()
    }

    override suspend fun confirmarRecepcion(codigo: String, pesoRealKg: Double): Result<Recepcion> = runCatching {
        api.confirmarRecepcion(RecepcionRequestDto(codigo, pesoRealKg)).requireData().toDomain()
    }

    override suspend fun getEvidencias(codigo: String): Result<List<Evidencia>> = runCatching {
        api.getEvidencias(codigo).requireData().map { it.toDomain() }
    }

    override suspend fun guardarEvidencias(codigo: String, evidencias: List<Evidencia>): Result<Unit> = runCatching {
        api.guardarEvidencias(codigo, evidencias.map { it.toDto() }).requireData()
        Unit
    }

    override suspend fun getResumenAgencia(): Result<ResumenAgencia> = runCatching {
        agenciaApi.getResumen().requireData().toDomain()
    }
}
