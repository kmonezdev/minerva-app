package com.movil.app_minerva.domain.usecase

import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.domain.model.Cotizacion
import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.EstadoEnvio
import com.movil.app_minerva.domain.model.Evidencia
import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.domain.model.Recepcion
import com.movil.app_minerva.domain.model.SolicitudPreRegistro
import com.movil.app_minerva.domain.repository.AuthRepository
import com.movil.app_minerva.domain.repository.EnvioRepository
import javax.inject.Inject

class GetMisEnviosUseCase @Inject constructor(
    private val repository: EnvioRepository,
    private val authRepository: AuthRepository
) {
    /** Envíos del usuario en sesión, como remitente o como destinatario. */
    suspend operator fun invoke(): Result<List<Envio>> {
        val documento = authRepository.usuarioActual.value?.numeroDocumento
            ?: return Result.failure(IllegalStateException("Inicia sesión para ver tus envíos"))
        return repository.getEnviosDe(documento)
    }
}

class GetEnvioUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(guia: String): Result<Envio> {
        if (guia.isBlank()) return Result.failure(IllegalArgumentException("Ingresa un número de guía"))
        return repository.getEnvio(guia)
    }
}

class CotizarEnvioUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(
        origen: Agencia, destino: Agencia, pesoKg: Double, largo: Int, ancho: Int, alto: Int
    ): Result<Cotizacion> {
        if (origen.id == destino.id) return Result.failure(IllegalArgumentException("El origen y destino deben ser distintos"))
        if (pesoKg <= 0) return Result.failure(IllegalArgumentException("Ingresa un peso válido"))
        return repository.cotizar(origen, destino, pesoKg, largo, ancho, alto)
    }
}

class CrearPreRegistroUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(solicitud: SolicitudPreRegistro): Result<PreRegistro> =
        repository.crearPreRegistro(solicitud)
}

class GetPreRegistroUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(codigo: String): Result<PreRegistro> {
        if (codigo.isBlank()) return Result.failure(IllegalArgumentException("Ingresa el código de pre-registro"))
        return repository.getPreRegistro(codigo)
    }
}

class ConfirmarRecepcionUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(
        preRegistro: PreRegistro, pesoRealKg: Double, fleteCobrado: Double, asesor: String
    ): Result<Recepcion> {
        if (pesoRealKg <= 0) return Result.failure(IllegalArgumentException("Captura el peso real del bulto"))
        if (preRegistro.estado != EstadoEnvio.PRE_REGISTRADO) {
            return Result.failure(IllegalStateException("El pre-registro ${preRegistro.codigo} ya fue recepcionado"))
        }
        return repository.confirmarRecepcion(preRegistro, pesoRealKg, fleteCobrado, asesor)
    }
}

class GetEvidenciasUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(codigo: String): Result<List<Evidencia>> = repository.getEvidencias(codigo)
}

class AdjuntarEvidenciasBorradorUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(codigoPreRegistro: String): Result<Int> = repository.adjuntarEvidenciasBorrador(codigoPreRegistro)
}

class GuardarEvidenciasUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(codigo: String, evidencias: List<Evidencia>): Result<Unit> {
        if (evidencias.isEmpty()) return Result.failure(IllegalArgumentException("Adjunta al menos una fotografía"))
        return repository.guardarEvidencias(codigo, evidencias)
    }
}
