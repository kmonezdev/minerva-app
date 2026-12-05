package com.movil.app_minerva.domain.repository

import com.movil.app_minerva.data.remote.api.EnvioApiService
import com.movil.app_minerva.data.remote.apiCall
import com.movil.app_minerva.data.remote.apiCallSinCuerpo
import com.movil.app_minerva.data.remote.dto.CotizacionRequestDto
import com.movil.app_minerva.data.remote.dto.EnvioDto
import com.movil.app_minerva.data.remote.dto.EventoDto
import com.movil.app_minerva.data.remote.dto.RecepcionRequestDto
import com.movil.app_minerva.data.remote.dto.isoAFechaLocal
import com.movil.app_minerva.data.remote.dto.toDto
import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.domain.model.Cotizacion
import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.EstadoEnvio
import com.movil.app_minerva.domain.model.Evidencia
import com.movil.app_minerva.domain.model.ModalidadPago
import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.domain.model.Recepcion
import com.movil.app_minerva.domain.model.ResumenAgencia
import com.movil.app_minerva.domain.model.SolicitudPreRegistro
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

class EnvioRepositoryImpl @Inject constructor(private val api: EnvioApiService) : EnvioRepository {

    override suspend fun getEnviosDe(documento: String): Result<List<Envio>> = runCatching {
        val comoRemitente = apiCall { api.getEnvios(remitenteDocumento = documento) }.items.orEmpty()
        val comoDestinatario = apiCall { api.getEnvios(destinatarioDocumento = documento) }.items.orEmpty()
        (comoRemitente + comoDestinatario).distinctBy { it.guia }.map { it.toDomain() }
    }

    override suspend fun getEnvio(guia: String): Result<Envio> = runCatching {
        apiCall { api.getEnvio(guia.trim().uppercase()) }.toDomain()
    }

    override suspend fun cotizar(
        origen: Agencia, destino: Agencia, pesoKg: Double, largo: Int, ancho: Int, alto: Int
    ): Result<Cotizacion> = runCatching {
        apiCall { api.cotizar(CotizacionRequestDto(origen.toDto(), destino.toDto(), pesoKg, largo, ancho, alto)) }.toDomain()
    }

    override suspend fun crearPreRegistro(solicitud: SolicitudPreRegistro): Result<PreRegistro> = runCatching {
        apiCall { api.crearPreRegistro(solicitud.toDto()) }.toDomain()
    }

    override suspend fun getPreRegistro(codigo: String): Result<PreRegistro> = runCatching {
        apiCall { api.getPreRegistro(codigo.trim().uppercase()) }.toDomain()
    }

    /**
     * Recepción en ventanilla: 1) registra la recepción (el servidor emite la guía),
     * 2) crea el envío para que el cliente lo vea en Seguimiento y 3) marca el
     * pre-registro como RECEPCIONADO para que no se pueda recepcionar dos veces.
     */
    override suspend fun confirmarRecepcion(
        preRegistro: PreRegistro, pesoRealKg: Double, fleteCobrado: Double, asesor: String
    ): Result<Recepcion> = runCatching {
        val pagoDestino = preRegistro.modalidadPago == ModalidadPago.PAGO_DESTINO
        val recepcion = apiCall {
            api.crearRecepcion(
                RecepcionRequestDto(
                    codigoPreRegistro = preRegistro.codigo,
                    origen = preRegistro.origen.toDto(),
                    destino = preRegistro.destino.toDto(),
                    pesoVerificadoKg = pesoRealKg,
                    bascula = "Báscula #02 calibrada",
                    fleteCobrado = fleteCobrado,
                    formaPago = if (pagoDestino) "Pago en destino" else "Cancelado (Efectivo)",
                    asesor = asesor,
                    tiempoTransito = TIEMPO_TRANSITO
                )
            )
        }.toDomain()

        try {
            apiCall { api.crearEnvio(envioRecepcionado(preRegistro, recepcion)) }
            apiCall { api.actualizarPreRegistro(preRegistro.codigo, preRegistro.copy(estado = EstadoEnvio.RECEPCIONADO).toDto()) }
        } catch (e: Exception) {
            throw Exception("Recepción registrada con la guía ${recepcion.guia}, pero no se pudo activar su seguimiento: ${e.message}")
        }
        recepcion
    }

    private fun envioRecepcionado(pre: PreRegistro, recepcion: Recepcion): EnvioDto {
        val ahora = SimpleDateFormat("dd MMM • HH:mm", Locale("es", "PE")).format(Date())
        return EnvioDto(
            guia = recepcion.guia,
            codigoPreRegistro = pre.codigo,
            pinRetiro = null, // lo genera el servidor
            origen = pre.origen.toDto(),
            destino = pre.destino.toDto(),
            corredor = "${pre.origen.ciudad} - ${pre.destino.ciudad}",
            estado = EstadoEnvio.RECEPCIONADO.name,
            remitente = pre.remitente.toDto(),
            destinatario = pre.destinatario.toDto(),
            carga = pre.carga.copy(pesoKg = recepcion.pesoVerificadoKg).toDto(),
            monto = recepcion.fleteCobrado,
            modalidadPago = pre.modalidadPago.name,
            fechaSalida = "Por programar",
            llegadaEstimada = TIEMPO_TRANSITO,
            progreso = 0.1f,
            ultimoReporte = ahora,
            ubicacionActual = "En ${pre.origen.nombre} (${pre.origen.ciudad})",
            eventos = listOf(
                EventoDto("Recepcionado en Agencia", "${pre.origen.nombre}, ${pre.origen.ciudad}", ahora,
                    "Pesaje oficial: ${recepcion.pesoVerificadoKg} kg. Validado por ${recepcion.asesor}.", "ACTUAL"),
                EventoDto("Despachado en Unidad Troncal", "Salida programada", "Por programar", null, "PENDIENTE"),
                EventoDto("Llegada & Descarga en Agencia", "${pre.destino.nombre}, ${pre.destino.ciudad}", "Estimado $TIEMPO_TRANSITO", null, "PENDIENTE"),
                EventoDto("Disponible para recojo físico", "Se emitirá alerta automática vía SMS y WhatsApp", "Pendiente", null, "PENDIENTE")
            ),
            rastreo = null
        )
    }

    override suspend fun getEvidencias(codigo: String): Result<List<Evidencia>> = runCatching {
        apiCall { api.getEvidencias(codigo) }.items.orEmpty().map { it.toDomain() }
    }

    /** Sincroniza la lista local con el servidor: elimina las quitadas y crea las nuevas. */
    override suspend fun guardarEvidencias(codigo: String, evidencias: List<Evidencia>): Result<Unit> = runCatching {
        val enServidor = apiCall { api.getEvidencias(codigo) }.items.orEmpty().mapNotNull { it.id }.toSet()
        val idsLocales = evidencias.map { it.id }.toSet()
        (enServidor - idsLocales).forEach { id -> apiCallSinCuerpo { api.eliminarEvidencia(codigo, id) } }
        for (evidencia in evidencias.filter { it.id !in enServidor }) {
            // La respuesta trae uploadUrl para subir el archivo a S3 con un PUT cuando haya captura real de cámara.
            apiCall { api.crearEvidencia(codigo, evidencia.toDto()) }
        }
    }

    /** Se calcula con las recepciones de hoy/ayer y los envíos aún no despachados. */
    override suspend fun getResumenAgencia(): Result<ResumenAgencia> = runCatching {
        val fechas = apiCall { api.getRecepciones() }.items.orEmpty().mapNotNull { it.fechaHora?.isoAFechaLocal(DIA) }
        val formato = SimpleDateFormat(DIA, Locale.US)
        val hoy = formato.format(Date())
        val ayer = formato.format(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }.time)
        val recepcionadosHoy = fechas.count { it == hoy }
        val recepcionadosAyer = fechas.count { it == ayer }
        val pendientes = apiCall { api.getEnvios() }.items.orEmpty().count { it.estado == EstadoEnvio.RECEPCIONADO.name }

        ResumenAgencia(
            enviosRecepcionados = recepcionadosHoy,
            variacionHoy = when {
                recepcionadosAyer == 0 -> "Hoy"
                else -> {
                    val variacion = ((recepcionadosHoy - recepcionadosAyer) * 100.0 / recepcionadosAyer).roundToInt()
                    "${if (variacion >= 0) "+" else ""}$variacion% vs ayer"
                }
            },
            pendientesDespacho = pendientes,
            proximoCamion = "Próx. camión 16:00",
            corte = "Corte: Hoy " + SimpleDateFormat("HH:mm", Locale.US).format(Date())
        )
    }

    private companion object {
        const val TIEMPO_TRANSITO = "24-48 hrs"
        const val DIA = "yyyy-MM-dd"
    }
}
