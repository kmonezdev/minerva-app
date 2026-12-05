package com.movil.app_minerva.presentation.screens.preregistro

import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.domain.model.Carga
import com.movil.app_minerva.domain.model.ModalidadPago
import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.domain.model.TipoBulto
import com.movil.app_minerva.domain.model.TipoDocumento
import kotlin.math.max

data class PreRegistroUiState(
    // Paso 1: ruta
    val agencias: List<Agencia> = emptyList(),
    val departamentos: List<String> = emptyList(),
    val departamentoOrigen: String? = null,
    val departamentoDestino: String? = null,
    val origen: Agencia? = null,
    val destino: Agencia? = null,
    val rutaConfirmada: Boolean = false,

    // Paso 2: destinatario y carga
    val tipoDocumento: TipoDocumento = TipoDocumento.DNI,
    val numeroDocumento: String = "",
    val nombres: String = "",
    val telefono: String = "",
    val tipoBulto: TipoBulto = TipoBulto.CAJA,
    val descripcion: String = "",
    val peso: String = "",
    val largo: String = "30",
    val ancho: String = "20",
    val alto: String = "15",
    val modalidadPago: ModalidadPago = ModalidadPago.PAGO_DESTINO,
    val intentoGenerar: Boolean = false,

    // Paso 3: resultado
    val preRegistro: PreRegistro? = null,

    val isLoading: Boolean = false
) {
    val agenciasOrigen: List<Agencia> get() = agencias.filter { it.departamento == departamentoOrigen }
    val agenciasDestino: List<Agencia> get() = agencias.filter { it.departamento == departamentoDestino }

    val pesoKg: Double get() = peso.toDoubleOrNull() ?: 0.0
    val pesoVolumetrico: Double
        get() = (largo.toIntOrNull() ?: 0) * (ancho.toIntOrNull() ?: 0) * (alto.toIntOrNull() ?: 0) / 5000.0

    val fleteEstimado: Double get() = TARIFA_MINIMA + max(pesoKg, pesoVolumetrico) * TARIFA_KG
    val seguro: Double get() = SEGURO
    val montoEstimado: Double get() = fleteEstimado + seguro

    // Validaciones del paso 2 (se muestran tras el primer intento)
    val errorDocumento: String?
        get() = if (numeroDocumento.length != tipoDocumento.longitud)
            "El ${tipoDocumento.etiqueta} debe tener ${tipoDocumento.longitud} dígitos completos" else null
    val errorNombres: String? get() = if (nombres.trim().length < 3) "Ingresa nombres y apellidos o razón social" else null
    val errorTelefono: String? get() = if (telefono.length != 9) "El teléfono debe tener 9 dígitos" else null
    val errorDescripcion: String? get() = if (descripcion.isBlank()) "Describe el contenido del bulto" else null
    val errorPeso: String? get() = if (pesoKg <= 0.0) "Ingresa el peso estimado" else null

    val paso2Valido: Boolean
        get() = listOf(errorDocumento, errorNombres, errorTelefono, errorDescripcion, errorPeso).all { it == null }

    fun carga() = Carga(
        tipoBulto = tipoBulto,
        descripcion = descripcion.trim(),
        pesoKg = pesoKg,
        largoCm = largo.toIntOrNull() ?: 0,
        anchoCm = ancho.toIntOrNull() ?: 0,
        altoCm = alto.toIntOrNull() ?: 0,
        fragil = descripcion.contains("frágil", ignoreCase = true) || descripcion.contains("fragil", ignoreCase = true)
    )

    companion object {
        const val TARIFA_MINIMA = 12.0
        const val TARIFA_KG = 6.0
        const val SEGURO = 5.0
        const val MAX_DESCRIPCION = 200
    }
}
