package com.movil.app_minerva.domain.model

enum class TipoBulto(val etiqueta: String) { SOBRE("Sobre"), CAJA("Caja"), PAQUETE("Paquete") }

enum class EstadoEnvio(val etiqueta: String) {
    PRE_REGISTRADO("Pre-registrado"),
    RECEPCIONADO("Recepcionado"),
    EN_TRANSITO("En tránsito"),
    LISTO_RECOJO("¡Listo para recojo!"),
    ENTREGADO("Entregado")
}

enum class ModalidadPago(val etiqueta: String) { CONTADO("Contado"), PAGO_DESTINO("Pago en Destino") }

data class Persona(
    val nombres: String,
    val tipoDocumento: TipoDocumento,
    val numeroDocumento: String,
    val telefono: String
)

data class Carga(
    val tipoBulto: TipoBulto,
    val descripcion: String,
    val pesoKg: Double,
    val largoCm: Int,
    val anchoCm: Int,
    val altoCm: Int,
    val cantidad: Int = 1,
    val fragil: Boolean = false
) {
    /** (L × A × H) / 5000 = kg vol */
    val pesoVolumetrico: Double get() = (largoCm * anchoCm * altoCm) / 5000.0
}

data class EventoSeguimiento(
    val titulo: String,
    val detalle: String,
    val fecha: String,
    val nota: String? = null,
    val estado: EstadoEvento
)

enum class EstadoEvento { COMPLETADO, ACTUAL, PENDIENTE }

data class Rastreo(
    val unidad: String,
    val placa: String,
    val vehiculo: String,
    val conductor: String,
    val licencia: String,
    val telefonoConductor: String,
    val ubicacionActual: String,
    val velocidadKmh: Int,
    val kmRestantes: Int,
    val horaEstimada: String,
    val progreso: Float,
    val temperatura: String,
    val satelites: Int,
    val puntosControl: List<PuntoControl>
)

data class PuntoControl(val nombre: String, val detalle: String, val superado: Boolean)

data class Envio(
    val guia: String,
    val codigoPreRegistro: String,
    val pinRetiro: String,
    val origen: Agencia,
    val destino: Agencia,
    val corredor: String,
    val estado: EstadoEnvio,
    val remitente: Persona,
    val destinatario: Persona,
    val carga: Carga,
    val monto: Double,
    val modalidadPago: ModalidadPago,
    val fechaSalida: String,
    val llegadaEstimada: String,
    val progreso: Float,
    val ultimoReporte: String,
    val ubicacionActual: String,
    val eventos: List<EventoSeguimiento> = emptyList(),
    val rastreo: Rastreo? = null
)
