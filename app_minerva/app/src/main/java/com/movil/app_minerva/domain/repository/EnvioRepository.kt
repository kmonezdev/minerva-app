package com.movil.app_minerva.domain.repository

import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.domain.model.Cotizacion
import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.Evidencia
import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.domain.model.Recepcion
import com.movil.app_minerva.domain.model.ResumenAgencia
import com.movil.app_minerva.domain.model.SolicitudPreRegistro

interface EnvioRepository {
    /** Envíos donde la persona con [documento] es remitente o destinataria. */
    suspend fun getEnviosDe(documento: String): Result<List<Envio>>
    suspend fun getEnvio(guia: String): Result<Envio>
    /** Todos los envíos (para la gestión de despacho y entrega del asesor). */
    suspend fun getEnvios(): Result<List<Envio>>
    suspend fun actualizarEnvio(envio: Envio): Result<Envio>
    /** Pre-registros vigentes del remitente con [documento] que aún no se entregan en agencia. */
    suspend fun getPreRegistrosPendientesDe(documento: String): Result<List<PreRegistro>>
    suspend fun cotizar(origen: Agencia, destino: Agencia, pesoKg: Double, largo: Int, ancho: Int, alto: Int): Result<Cotizacion>
    suspend fun crearPreRegistro(solicitud: SolicitudPreRegistro): Result<PreRegistro>
    suspend fun getPreRegistro(codigo: String): Result<PreRegistro>
    suspend fun confirmarRecepcion(preRegistro: PreRegistro, pesoRealKg: Double, fleteCobrado: Double, asesor: String): Result<Recepcion>
    suspend fun getEvidencias(codigo: String): Result<List<Evidencia>>
    suspend fun guardarEvidencias(codigo: String, evidencias: List<Evidencia>): Result<Unit>
    /** Sube al pre-registro [codigo] las evidencias del borrador y lo vacía. Devuelve cuántas subió. */
    suspend fun adjuntarEvidenciasBorrador(codigo: String): Result<Int>
    suspend fun getResumenAgencia(): Result<ResumenAgencia>
}
