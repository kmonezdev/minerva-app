package com.movil.app_minerva.data.remote.mock

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.movil.app_minerva.data.remote.dto.ApiResponseDto
import com.movil.app_minerva.data.remote.dto.CotizacionDto
import com.movil.app_minerva.data.remote.dto.CotizacionRequestDto
import com.movil.app_minerva.data.remote.dto.EvidenciaDto
import com.movil.app_minerva.data.remote.dto.LoginRequestDto
import com.movil.app_minerva.data.remote.dto.PreRegistroDto
import com.movil.app_minerva.data.remote.dto.PreRegistroRequestDto
import com.movil.app_minerva.data.remote.dto.RecepcionDto
import com.movil.app_minerva.data.remote.dto.RecepcionRequestDto
import com.movil.app_minerva.data.remote.dto.RegistroRequestDto
import com.movil.app_minerva.data.remote.dto.ResumenAgenciaDto
import com.movil.app_minerva.data.remote.dto.UsuarioDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.round

/**
 * Backend simulado en memoria. Recibe método, ruta y cuerpo JSON y devuelve el JSON
 * con el mismo contrato (ApiResponseDto) que tendría la API real de Marvisur.
 */
@Singleton
class MockServer @Inject constructor(private val gson: Gson) {

    private val preRegistros = mutableMapOf<String, PreRegistroDto>()
    private val evidencias = mutableMapOf<String, List<EvidenciaDto>>()
    private var recepcionadosHoy = 48

    init {
        // Pre-registro de ejemplo que aparece en los diseños (MVS-7K4P2Q).
        preRegistros["MVS-7K4P2Q"] = PreRegistroDto(
            codigo = "MVS-7K4P2Q",
            origen = MockData.agencia("LIM-FIO"),
            destino = MockData.agencia("AQP-TER"),
            remitente = MockData.remitenteDemo,
            destinatario = MockData.destinatarioDemo,
            carga = MockData.envios.first().carga,
            montoEstimado = 42.00,
            modalidadPago = "PAGO_DESTINO",
            generadoEl = "Generado hoy a las 09:42 hrs vía Portal Clientes",
            validezHoras = 24,
            estado = "PRE_REGISTRADO"
        )
        evidencias["MVS-7K4P2Q"] = MockData.evidenciasIniciales
    }

    fun handle(method: String, path: String, query: Map<String, String?>, body: String?): String {
        val segmentos = path.trim('/').split('/').filter { it.isNotEmpty() }
        val respuesta: ApiResponseDto<out Any?> = try {
            route(method, segmentos, query, body)
        } catch (e: Exception) {
            error(e.message ?: "Error interno")
        }
        return gson.toJson(respuesta)
    }

    private fun route(method: String, s: List<String>, query: Map<String, String?>, body: String?): ApiResponseDto<out Any?> =
        when {
            method == "POST" && s == listOf("auth", "login") -> login(parse(body))
            method == "POST" && s == listOf("auth", "registro") -> registro(parse(body))
            method == "GET" && s == listOf("agencias") -> {
                val dep = query["departamento"]
                ok(MockData.agencias.filter { dep.isNullOrBlank() || it.departamento == dep })
            }
            method == "GET" && s == listOf("departamentos") ->
                ok(MockData.agencias.mapNotNull { it.departamento }.distinct())
            method == "GET" && s == listOf("agencia", "resumen") ->
                ok(ResumenAgenciaDto(recepcionadosHoy, "+18% hoy", 12, "Próx. camión 16:00", "Corte: Hoy 14:30"))
            method == "GET" && s == listOf("envios") -> ok(MockData.envios)
            method == "GET" && s.size == 2 && s[0] == "envios" -> {
                val envio = MockData.envios.firstOrNull { it.guia.equals(s[1], true) }
                    ?: return error("No se encontró la guía ${s[1]}")
                ok(envio)
            }
            method == "POST" && s == listOf("cotizaciones") -> cotizar(parse(body))
            method == "POST" && s == listOf("preregistros") -> crearPreRegistro(parse(body))
            method == "GET" && s.size == 2 && s[0] == "preregistros" -> {
                val pre = preRegistros[s[1].uppercase()]
                    ?: return error("Código ${s[1]} no encontrado o vencido")
                ok(pre)
            }
            method == "GET" && s.size == 3 && s[0] == "preregistros" && s[2] == "evidencias" ->
                ok(evidencias[s[1].uppercase()].orEmpty())
            method == "POST" && s.size == 3 && s[0] == "preregistros" && s[2] == "evidencias" -> {
                val lista: List<EvidenciaDto> = gson.fromJson(body, object : TypeToken<List<EvidenciaDto>>() {}.type)
                evidencias[s[1].uppercase()] = lista
                ok(true)
            }
            method == "POST" && s == listOf("recepciones") -> confirmarRecepcion(parse(body))
            else -> error("Ruta no soportada: $method /${s.joinToString("/")}")
        }

    private fun login(req: LoginRequestDto): ApiResponseDto<UsuarioDto> {
        if (req.usuario.isBlank() || req.clave.length < 6) return error("Usuario o contraseña incorrectos")
        return ok(if (req.rol == "ASESOR") MockData.asesorDemo else MockData.clienteDemo)
    }

    private fun registro(req: RegistroRequestDto): ApiResponseDto<UsuarioDto> =
        ok(
            MockData.clienteDemo.copy(
                id = "CLI-" + (1000..9999).random(),
                tipoDocumento = req.tipoDocumento,
                numeroDocumento = req.numeroDocumento,
                correo = req.correo,
                telefono = req.telefono
            )
        )

    private fun cotizar(req: CotizacionRequestDto): ApiResponseDto<CotizacionDto> {
        val volumetrico = req.largoCm * req.anchoCm * req.altoCm / 5000.0
        val facturable = max(req.pesoKg, volumetrico)
        val flete = redondear(max(12.0, 12.0 + facturable * 6.0))
        val seguro = 6.50
        return ok(
            CotizacionDto(
                codigo = "COT-" + (1000..9999).random(),
                origen = MockData.agencia(req.origenId),
                destino = MockData.agencia(req.destinoId),
                pesoFacturableKg = redondear(facturable),
                fleteBase = flete,
                seguro = seguro,
                total = redondear(flete + seguro),
                tiempoTransito = "24 - 48 hrs"
            )
        )
    }

    private fun crearPreRegistro(req: PreRegistroRequestDto): ApiResponseDto<PreRegistroDto> {
        val codigo = "MVS-" + (1..6).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".random() }.joinToString("")
        val carga = req.carga
        val facturable = max(carga.pesoKg ?: 0.0, (carga.largoCm ?: 0) * (carga.anchoCm ?: 0) * (carga.altoCm ?: 0) / 5000.0)
        val pre = PreRegistroDto(
            codigo = codigo,
            origen = MockData.agencia(req.origenId),
            destino = MockData.agencia(req.destinoId),
            remitente = MockData.remitenteDemo,
            destinatario = req.destinatario,
            carga = carga,
            montoEstimado = redondear(12.0 + facturable * 6.0 + 5.0),
            modalidadPago = req.modalidadPago,
            generadoEl = "Generado hoy a las ${hora()} hrs vía App",
            validezHoras = 24,
            estado = "PRE_REGISTRADO"
        )
        preRegistros[codigo] = pre
        return ok(pre)
    }

    private fun confirmarRecepcion(req: RecepcionRequestDto): ApiResponseDto<RecepcionDto> {
        val pre = preRegistros[req.codigoPreRegistro.uppercase()]
            ?: return error("Pre-registro ${req.codigoPreRegistro} no encontrado")
        preRegistros[pre.codigo!!] = pre.copy(estado = "RECEPCIONADO")
        recepcionadosHoy++
        val guia = "GRT-001-00" + (48000..49999).random()
        val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        return ok(
            RecepcionDto(
                guia = guia,
                codigoPreRegistro = pre.codigo,
                origen = pre.origen,
                destino = pre.destino,
                pesoVerificadoKg = req.pesoRealKg,
                bascula = "Báscula #02 calibrada",
                fleteCobrado = redondear(12.0 + req.pesoRealKg * 6.0 + 3.70),
                formaPago = "Cancelado (Efectivo)",
                asesor = "M. Paredes (Ventanilla 04)",
                fechaHora = fecha,
                tiempoTransito = "24-48 hrs"
            )
        )
    }

    private inline fun <reified T> parse(body: String?): T = gson.fromJson(body ?: "{}", T::class.java)

    private fun <T> ok(data: T) = ApiResponseDto(success = true, data = data, timestamp = Date().toString())
    private fun <T> error(msg: String) = ApiResponseDto<T>(success = false, data = null, message = msg, timestamp = Date().toString())
    private fun redondear(v: Double) = round(v * 100) / 100
    private fun hora() = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
