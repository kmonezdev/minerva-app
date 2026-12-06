package com.movil.app_minerva.domain.usecase

import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.domain.repository.AuthRepository
import com.movil.app_minerva.domain.repository.EnvioRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

private fun ahora(): String = SimpleDateFormat("dd MMM • HH:mm", Locale("es", "PE")).format(Date())

/** Envíos que el asesor puede mover de estado (recepcionados, en tránsito y listos para recojo). */
class GetEnviosEnGestionUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(): Result<List<Envio>> = repository.getEnvios().map { envios ->
        envios.filter { TransicionesEnvio.siguienteAccion(it.estado) != null }
    }
}

class DespacharEnvioUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(envio: Envio, unidad: UnidadDespacho): Result<Envio> =
        runCatching { TransicionesEnvio.despachar(envio, unidad, ahora()) }
            .fold({ repository.actualizarEnvio(it) }, { Result.failure(it) })
}

class RegistrarLlegadaUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(envio: Envio): Result<Envio> =
        runCatching { TransicionesEnvio.registrarLlegada(envio, ahora()) }
            .fold({ repository.actualizarEnvio(it) }, { Result.failure(it) })
}

class EntregarEnvioUseCase @Inject constructor(private val repository: EnvioRepository) {
    suspend operator fun invoke(envio: Envio, documento: String, pin: String): Result<Envio> =
        runCatching { TransicionesEnvio.entregar(envio, documento, pin, ahora()) }
            .fold({ repository.actualizarEnvio(it) }, { Result.failure(it) })
}

/** Pre-registros del cliente en sesión que todavía debe llevar a la agencia. */
class GetMisPreRegistrosUseCase @Inject constructor(
    private val repository: EnvioRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<List<PreRegistro>> {
        val documento = authRepository.usuarioActual.value?.numeroDocumento
            ?: return Result.failure(IllegalStateException("Inicia sesión para ver tus pre-registros"))
        return repository.getPreRegistrosPendientesDe(documento)
    }
}
