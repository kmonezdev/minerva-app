package com.movil.app_minerva

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.movil.app_minerva.data.remote.api.EnvioApiService
import com.movil.app_minerva.data.remote.dto.AgenciaDto
import com.movil.app_minerva.data.remote.dto.ApiResponseDto
import com.movil.app_minerva.data.remote.dto.CotizacionDto
import com.movil.app_minerva.data.remote.dto.CotizacionRequestDto
import com.movil.app_minerva.data.remote.dto.EnvioDto
import com.movil.app_minerva.data.remote.dto.EvidenciaDto
import com.movil.app_minerva.data.remote.dto.ListaDto
import com.movil.app_minerva.data.remote.dto.LoginRequestDto
import com.movil.app_minerva.data.remote.dto.PreRegistroDto
import com.movil.app_minerva.data.remote.dto.PreRegistroRequestDto
import com.movil.app_minerva.data.remote.dto.RecepcionDto
import com.movil.app_minerva.data.remote.dto.RecepcionRequestDto
import com.movil.app_minerva.data.remote.dto.RegistroRequestDto
import com.movil.app_minerva.data.remote.dto.UsuarioDto
import com.movil.app_minerva.data.remote.dto.toDto
import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.domain.model.Carga
import com.movil.app_minerva.domain.model.EstadoEnvio
import com.movil.app_minerva.domain.model.Evidencia
import com.movil.app_minerva.domain.model.ModalidadPago
import com.movil.app_minerva.domain.model.Persona
import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.domain.model.SolicitudPreRegistro
import com.movil.app_minerva.domain.model.TipoBulto
import com.movil.app_minerva.domain.model.TipoDocumento
import com.movil.app_minerva.domain.model.InfoArchivo
import com.movil.app_minerva.domain.repository.ArchivoRepository
import com.movil.app_minerva.domain.repository.EnvioRepositoryImpl
import com.movil.app_minerva.domain.usecase.TransicionesEnvio
import com.movil.app_minerva.domain.usecase.UnidadDespacho
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import retrofit2.Response
import java.io.File

/**
 * Prueba de contrato app <-> Lambdas (infra/lambdas), sin AWS:
 *  1. [generarSolicitudes] escribe build/contrato/solicitudes.json con el JSON que envía la app
 *     (usando los repositorios reales con una API falsa que captura los cuerpos).
 *  2. infra/lambdas/pruebas/contrato.py ejecuta las Lambdas con esas solicitudes y guarda
 *     build/contrato/respuestas.json.
 *  3. [leerRespuestas] comprueba que la app convierte esas respuestas a DTO y dominio.
 */
class ContratoApiTest {

    private val gson: Gson = GsonBuilder().serializeNulls().create()
    private val dir = File("build/contrato").apply { mkdirs() }

    private val lima = Agencia("LIM-FIO", "Agencia Fiori", "Lima", "Lima", "Av. Alfredo Mendiola 1380", "Lun - Sáb", "Embarque Express", "Lima Prov.")
    private val aqp = Agencia("AQP-TER", "Agencia Terminal Terrestre", "Arequipa", "Arequipa", "Counter 24", "Lun - Dom", null, "")
    private val remitente = Persona("Juan Ramos", TipoDocumento.DNI, "45892147", "987654321")
    private val destinatario = Persona("María Valdivia", TipoDocumento.DNI, "48291035", "958123456")
    private val carga = Carga(TipoBulto.CAJA, "Repuestos frágiles", 4.5, 30, 20, 15, fragil = true)

    @Test
    fun generarSolicitudes() = runBlocking {
        val capturas = mutableMapOf<String, Any>()
        val preRegistro = PreRegistro("MVS-ABCD23", lima, aqp, remitente, destinatario, carga, 44.0,
            ModalidadPago.PAGO_DESTINO, "", 24, EstadoEnvio.PRE_REGISTRADO)

        // Repositorio real con una API falsa: captura exactamente lo que se enviaría por Retrofit.
        val repo = EnvioRepositoryImpl(ApiQueCaptura(capturas, preRegistro), ArchivosEnMemoria())
        repo.cotizar(lima, aqp, 5.0, 35, 25, 20).getOrThrow()
        repo.crearPreRegistro(
            SolicitudPreRegistro(lima, aqp, remitente, destinatario, carga, 44.0, ModalidadPago.PAGO_DESTINO)
        ).getOrThrow()
        repo.confirmarRecepcion(preRegistro, 4.8, 46.5, "Miguel Paredes (Ventanilla 04)").getOrThrow()
        // Despacho: PUT /envios/{guia} con el envío en tránsito.
        val envioCreado = (capturas["envio"] as EnvioDto).copy(pinRetiro = "1234").toDomain()
        repo.actualizarEnvio(TransicionesEnvio.despachar(envioCreado, UnidadDespacho("Tracto T-402", "V7T-824", "Roberto Gómez"), "05 dic • 10:00")).getOrThrow()
        repo.guardarEvidencias("MVS-ABCD23", listOf(Evidencia("EV-local-1", "IMG_01_captura.jpg", 1.2, "Frente", "Legible"))).getOrThrow()

        capturas["registro"] = RegistroRequestDto("DNI", "45892189", "carlos@correo.com", "987654321", "clave123")
        capturas["login"] = LoginRequestDto("45892189", "clave123", "CLIENTE")

        File(dir, "solicitudes.json").writeText(gson.toJson(capturas))
        assertEquals(setOf("cotizacion", "preregistro", "recepcion", "envio", "envioActualizado", "preregistroActualizado", "evidencia", "registro", "login"), capturas.keys)
    }

    @Test
    fun siFallaLaSubidaAS3SeEliminaLaEvidencia() = runBlocking {
        val capturas = mutableMapOf<String, Any>()
        val pre = PreRegistro("MVS-ABCD23", lima, aqp, remitente, destinatario, carga, 44.0,
            ModalidadPago.PAGO_DESTINO, "", 24, EstadoEnvio.PRE_REGISTRADO)
        val subidas = mutableListOf<Triple<String, String, String>>()
        val archivos = object : ArchivoRepository {
            override suspend fun leerInfo(uri: String) = Result.failure<InfoArchivo>(UnsupportedOperationException())
            override suspend fun subir(uri: String, uploadUrl: String, contentType: String): Result<Unit> {
                subidas += Triple(uri, uploadUrl, contentType)
                return Result.failure(IllegalStateException("S3 rechazó el archivo (HTTP 403)"))
            }
            override suspend fun miniatura(origen: String, esVideo: Boolean, ladoPx: Int) = Result.failure<ByteArray>(UnsupportedOperationException())
        }
        val repo = EnvioRepositoryImpl(ApiQueCaptura(capturas, pre), archivos)
        val evidencia = Evidencia("LOCAL-1", "foto.jpg", 1.2, "Foto", "Pendiente", uriLocal = "content://media/picker/1")

        val resultado = repo.guardarEvidencias("MVS-ABCD23", listOf(evidencia))

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull()!!.message!!.contains("No se pudo subir foto.jpg"))
        // Se intentó subir con la URL y el tipo que devolvió la API...
        assertEquals(listOf(Triple("content://media/picker/1", "https://s3/subida", "image/jpeg")), subidas)
        // ...y al fallar se eliminó el registro creado para no dejarlo sin archivo.
        assertEquals("EV-SERVIDOR", capturas["eliminada"])
    }

    @Test
    fun leerRespuestas() {
        val archivo = File(dir, "respuestas.json")
        assumeTrue("Ejecuta antes infra/lambdas/pruebas/contrato.py", archivo.exists())
        val r: Map<String, Any> = gson.fromJson(archivo.readText(), object : TypeToken<Map<String, Any>>() {}.type)
        fun <T> leer(clave: String, tipo: TypeToken<ApiResponseDto<T>>): ApiResponseDto<T> {
            val respuesta = gson.fromJson<ApiResponseDto<T>>(gson.toJson(r[clave]), tipo.type)
            assertTrue("$clave: success=false (${respuesta.message})", respuesta.success)
            return respuesta
        }

        val usuario = leer("registro", object : TypeToken<ApiResponseDto<UsuarioDto>>() {}).data!!.toDomain()
        assertEquals("45892189", usuario.numeroDocumento)
        leer("login", object : TypeToken<ApiResponseDto<UsuarioDto>>() {}).data!!.toDomain()

        val agencias = leer("agencias", object : TypeToken<ApiResponseDto<ListaDto<AgenciaDto>>>() {}).data!!.items!!.map { it.toDomain() }
        assertTrue(agencias.isNotEmpty())

        val cot = leer("cotizacion", object : TypeToken<ApiResponseDto<CotizacionDto>>() {}).data!!.toDomain()
        assertEquals(48.5, cot.total, 0.001)

        val pre = leer("preregistro", object : TypeToken<ApiResponseDto<PreRegistroDto>>() {}).data!!.toDomain()
        assertTrue(pre.codigo.startsWith("MVS-"))
        assertTrue("generadoEl formateado: ${pre.generadoEl}", pre.generadoEl.startsWith("Generado el "))
        assertEquals(EstadoEnvio.PRE_REGISTRADO, pre.estado)

        val rec = leer("recepcion", object : TypeToken<ApiResponseDto<RecepcionDto>>() {}).data!!.toDomain()
        assertTrue(rec.guia.startsWith("GRT-001-"))
        assertTrue("fecha local: ${rec.fechaHora}", Regex("""\d{2}/\d{2}/\d{4} \d{2}:\d{2}""").matches(rec.fechaHora))

        val envio = leer("envio", object : TypeToken<ApiResponseDto<EnvioDto>>() {}).data!!.toDomain()
        assertEquals(EstadoEnvio.RECEPCIONADO, envio.estado)
        assertEquals(4, envio.eventos.size)
        assertEquals(4, envio.pinRetiro.length)

        val misEnvios = leer("misEnvios", object : TypeToken<ApiResponseDto<ListaDto<EnvioDto>>>() {}).data!!.items!!
        assertEquals(1, misEnvios.size)

        val despachado = leer("envioDespachado", object : TypeToken<ApiResponseDto<EnvioDto>>() {}).data!!.toDomain()
        assertEquals(EstadoEnvio.EN_TRANSITO, despachado.estado)
        assertEquals("Tracto T-402", despachado.rastreo!!.unidad)
        assertEquals(envio.pinRetiro, despachado.pinRetiro) // el servidor conserva el PIN

        val preAct = leer("preregistroActualizado", object : TypeToken<ApiResponseDto<PreRegistroDto>>() {}).data!!.toDomain()
        assertEquals(EstadoEnvio.RECEPCIONADO, preAct.estado)

        val ev = leer("evidencia", object : TypeToken<ApiResponseDto<EvidenciaDto>>() {}).data!!
        assertTrue(ev.uploadUrl!!.startsWith("https://"))
        assertEquals(1, leer("evidencias", object : TypeToken<ApiResponseDto<ListaDto<EvidenciaDto>>>() {}).data!!.items!!.size)
    }

    /** EnvioApiService falso: guarda los cuerpos y devuelve respuestas mínimas válidas. */
    private class ApiQueCaptura(val capturas: MutableMap<String, Any>, val pre: PreRegistro) : EnvioApiService {
        private fun <T> ok(data: T) = ApiResponseDto(true, data)
        private val agencia = AgenciaDto("LIM-FIO", "Agencia Fiori", "Lima", "Lima", "x", "x")

        override suspend fun cotizar(request: CotizacionRequestDto) = ok(
            CotizacionDto("COT-1", request.origen, request.destino, 5.0, 42.0, 6.5, 48.5, "24 - 48 hrs")
        ).also { capturas["cotizacion"] = request }

        override suspend fun crearPreRegistro(request: PreRegistroRequestDto) = ok(
            PreRegistroDto("MVS-ABCD23", request.origen, request.destino, request.remitente, request.destinatario,
                request.carga, request.montoEstimado, request.modalidadPago)
        ).also { capturas["preregistro"] = request }

        override suspend fun crearRecepcion(request: RecepcionRequestDto) = ok(
            RecepcionDto("GRT-001-0000001", request.codigoPreRegistro, request.origen, request.destino, request.pesoVerificadoKg,
                request.bascula, request.fleteCobrado, request.formaPago, request.asesor, "2026-12-05T15:30:00.000Z", request.tiempoTransito)
        ).also { capturas["recepcion"] = request }

        override suspend fun crearEnvio(envio: EnvioDto) = ok(envio).also { capturas["envio"] = envio }

        override suspend fun actualizarPreRegistro(codigo: String, preRegistro: PreRegistroDto) =
            ok(preRegistro).also { capturas["preregistroActualizado"] = preRegistro }

        override suspend fun getEvidencias(codigo: String) = ok(ListaDto<EvidenciaDto>(emptyList()))
        override suspend fun crearEvidencia(codigo: String, evidencia: EvidenciaDto) =
            ok(evidencia.copy(id = "EV-SERVIDOR", uploadUrl = "https://s3/subida", contentType = "image/jpeg"))
                .also { capturas["evidencia"] = evidencia.copy(uploadUrl = null, contentType = null) }

        override suspend fun eliminarEvidencia(codigo: String, id: String): Response<Unit> =
            Response.success(Unit).also { capturas["eliminada"] = id }
        override suspend fun getEnvios(remitenteDocumento: String?, destinatarioDocumento: String?) = ok(ListaDto<EnvioDto>(emptyList()))
        override suspend fun getEnvio(guia: String) = ok(EnvioDto(guia, null, null, agencia, agencia, null, null, null, null, null, null, null, null, null, null, null, null))
        override suspend fun getPreRegistro(codigo: String) = ok(pre.toDto())
        override suspend fun getRecepciones() = ok(ListaDto<RecepcionDto>(emptyList()))
        override suspend fun actualizarEnvio(guia: String, envio: EnvioDto) = ok(envio).also { capturas["envioActualizado"] = envio }
        override suspend fun getPreRegistros(remitenteDocumento: String) = ok(ListaDto<PreRegistroDto>(emptyList()))
        override suspend fun getEvidencia(codigo: String, id: String) = ok(EvidenciaDto(id, "a.jpg", 1.0, "", "", false))
    }

    /** Sin archivos reales en esta prueba: la evidencia de contrato no tiene uriLocal. */
    private class ArchivosEnMemoria : ArchivoRepository {
        override suspend fun leerInfo(uri: String) = Result.failure<InfoArchivo>(UnsupportedOperationException())
        override suspend fun subir(uri: String, uploadUrl: String, contentType: String) = Result.success(Unit)
        override suspend fun miniatura(origen: String, esVideo: Boolean, ladoPx: Int) = Result.failure<ByteArray>(UnsupportedOperationException())
    }
}
