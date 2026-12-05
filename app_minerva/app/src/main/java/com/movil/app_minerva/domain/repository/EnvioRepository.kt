package com.movil.app_minerva.domain.repository

import com.movil.app_minerva.domain.model.Cotizacion
import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.Evidencia
import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.domain.model.Recepcion
import com.movil.app_minerva.domain.model.ResumenAgencia
import com.movil.app_minerva.domain.model.SolicitudPreRegistro

interface EnvioRepository {
    suspend fun getMisEnvios(): Result<List<Envio>>
    suspend fun getEnvio(guia: String): Result<Envio>
    suspend fun cotizar(origenId: String, destinoId: String, pesoKg: Double, largo: Int, ancho: Int, alto: Int): Result<Cotizacion>
    suspend fun crearPreRegistro(solicitud: SolicitudPreRegistro): Result<PreRegistro>
    suspend fun getPreRegistro(codigo: String): Result<PreRegistro>
    suspend fun confirmarRecepcion(codigo: String, pesoRealKg: Double): Result<Recepcion>
    suspend fun getEvidencias(codigo: String): Result<List<Evidencia>>
    suspend fun guardarEvidencias(codigo: String, evidencias: List<Evidencia>): Result<Unit>
    suspend fun getResumenAgencia(): Result<ResumenAgencia>
}
