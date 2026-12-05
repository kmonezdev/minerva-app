package com.movil.app_minerva.data.remote.mock

import com.movil.app_minerva.data.remote.dto.AgenciaDto
import com.movil.app_minerva.data.remote.dto.CargaDto
import com.movil.app_minerva.data.remote.dto.EnvioDto
import com.movil.app_minerva.data.remote.dto.EventoDto
import com.movil.app_minerva.data.remote.dto.EvidenciaDto
import com.movil.app_minerva.data.remote.dto.PersonaDto
import com.movil.app_minerva.data.remote.dto.PuntoControlDto
import com.movil.app_minerva.data.remote.dto.RastreoDto
import com.movil.app_minerva.data.remote.dto.UsuarioDto

/** Datos semilla del backend simulado (tomados de los diseños de Stitch). */
object MockData {

    val clienteDemo = UsuarioDto(
        id = "CLI-0001",
        nombres = "Carlos Ramos",
        tipoDocumento = "DNI",
        numeroDocumento = "45892189",
        correo = "carlos.ramos@correo.com",
        telefono = "987654321",
        rol = "CLIENTE",
        verificado = true
    )

    val asesorDemo = UsuarioDto(
        id = "ASE-4092",
        nombres = "Miguel Ángel Paredes",
        tipoDocumento = "DNI",
        numeroDocumento = "40921188",
        correo = "mparedes@marvisur.pe",
        telefono = "999111222",
        rol = "ASESOR",
        agencia = "Terminal Fiori - Lima",
        ventanilla = "Ventanilla 04",
        codigoAsesor = "#4092",
        verificado = true
    )

    val remitenteDemo = PersonaDto("Juan Carlos Ramos Pérez", "DNI", "45892147", "987654321")
    val destinatarioDemo = PersonaDto("María Elena Valdivia Quispe", "DNI", "48291035", "958123456")

    val agencias = listOf(
        AgenciaDto("LIM-FIO", "Agencia Fiori", "Lima", "Lima", "Av. Alfredo Mendiola 1380, S.M.P.", "Lun - Sáb: 06:30 - 21:00", "Embarque Express", "Lima Prov."),
        AgenciaDto("LIM-VIC", "Agencia La Victoria", "Lima", "Lima", "Av. Paseo de la República 812", "Lun - Sáb: 07:00 - 20:30", null, "Lima Prov."),
        AgenciaDto("LIM-STA", "Agencia Santa Anita", "Lima", "Lima", "Av. Nicolás Ayllón 2450", "Lun - Sáb: 07:00 - 20:00", null, "Lima Prov."),
        AgenciaDto("AQP-TER", "Agencia Terminal Terrestre", "Arequipa", "Arequipa", "Counter 24, Plataforma B, Terminal Terrestre", "Lun - Dom: 06:00 - 22:00", "Counter 24", "Sur del País"),
        AgenciaDto("AQP-CER", "Agencia Cercado", "Arequipa", "Arequipa", "Calle San Juan de Dios 514", "Lun - Sáb: 08:00 - 19:30", null, "Sur del País"),
        AgenciaDto("AQP-CCO", "Agencia Cerro Colorado", "Arequipa", "Arequipa", "Av. Aviación km 6", "Lun - Sáb: 08:00 - 18:30", null, "Sur del País"),
        AgenciaDto("TRU-CEN", "Agencia Central Trujillo", "Trujillo", "La Libertad", "Av. Nicolás de Piérola 1240", "Lun a Sáb 08:00 - 19:30", "Counter 02", "Norte del País"),
        AgenciaDto("CUS-WAN", "Agencia Wanchaq", "Cusco", "Cusco", "Av. Huáscar 128, Wanchaq", "Lun - Sáb: 08:00 - 19:00", null, "Sur Andino"),
        AgenciaDto("ICA-CEN", "Agencia Ica Centro", "Ica", "Ica", "Av. Municipalidad 330", "Lun - Sáb: 07:30 - 20:00", null, "Sur del País")
    )

    fun agencia(id: String) = agencias.first { it.id == id }

    private val eventosEnTransito = listOf(
        EventoDto("Recepcionado en Agencia", "Agencia Fiori, Lima • Ventanilla C-04", "15 Nov • 14:35", "Pesaje oficial: 4.80 kg. Validado por Asesor M. Paredes.", "COMPLETADO"),
        EventoDto("Despachado en Unidad Troncal", "Estación Central Lima Sur\nTracto T-402 Marvisur Express • Piloto: R. Gómez", "15 Nov • 19:15", null, "COMPLETADO"),
        EventoDto("Control Checkpoint Ica / Pisco", "Punto Geocerca 04 - Peaje Jahuay\nTelemetría GPS confirmada sin incidencias mecánicas.", "16 Nov • 01:20", null, "COMPLETADO"),
        EventoDto("En ruta hacia Arequipa", "Km 620 Panamericana Sur (Chala - Atico)\nVelocidad crucero: 62 km/h. Monitoreo satelital 24/7 activo desde CCO Lima.", "EN VIVO", "Unidad a 184 km del destino", "ACTUAL"),
        EventoDto("Llegada & Descarga en Agencia", "Terminal Terrestre Arequipa Counter 24", "Hoy • 08:30 hrs", null, "PENDIENTE"),
        EventoDto("Disponible para recojo físico", "Se emitirá alerta automática vía SMS y WhatsApp", "Estimado hoy", null, "PENDIENTE")
    )

    private val rastreoDemo = RastreoDto(
        unidad = "Tracto T-402",
        placa = "V7T-824",
        vehiculo = "Volvo FH 540",
        conductor = "Roberto Gómez C.",
        licencia = "CAT. A-IIIC",
        telefonoConductor = "017125555",
        ubicacionActual = "KM 620 Chala",
        velocidadKmh = 64,
        kmRestantes = 184,
        horaEstimada = "08:30",
        progreso = 0.72f,
        temperatura = "18°C",
        satelites = 12,
        puntosControl = listOf(
            PuntoControlDto("Ag. Fiori (Lima)", "Salida 15 Nov 19:15", true),
            PuntoControlDto("Peaje Jahuay (Ica)", "Superado 01:20 hrs", true),
            PuntoControlDto("Nazca Control", "Superado 05:40 hrs", true),
            PuntoControlDto("Term. Arequipa", "Destino", false)
        )
    )

    val envios: MutableList<EnvioDto> = mutableListOf(
        EnvioDto(
            guia = "GRT-001-0048291",
            codigoPreRegistro = "MVS-7K4P2Q",
            pinRetiro = "9402",
            origen = agencia("LIM-FIO"),
            destino = agencia("AQP-TER"),
            corredor = "Troncal Sur",
            estado = "EN_TRANSITO",
            remitente = remitenteDemo,
            destinatario = destinatarioDemo,
            carga = CargaDto("CAJA", "Repuestos y documentos comerciales", 4.80, 30, 20, 15, 1, true),
            monto = 38.50,
            modalidadPago = "CONTADO",
            fechaSalida = "15 Nov, 19:15",
            llegadaEstimada = "Mañana, 08:30 hrs",
            progreso = 0.68f,
            ultimoReporte = "Hoy a las 14:20 hrs",
            ubicacionActual = "En ruta - Checkpoint Ica / Pisco",
            eventos = eventosEnTransito,
            rastreo = rastreoDemo
        ),
        EnvioDto(
            guia = "GRT-001-0039120",
            codigoPreRegistro = "MVS-3H8L1Z",
            pinRetiro = "5521",
            origen = agencia("LIM-FIO"),
            destino = agencia("TRU-CEN"),
            corredor = "Troncal Norte",
            estado = "LISTO_RECOJO",
            remitente = remitenteDemo,
            destinatario = PersonaDto("Carlos Ramos", "DNI", "45892189", "987654321"),
            carga = CargaDto("PAQUETE", "Ropa y accesorios", 2.30, 25, 20, 10),
            monto = 24.00,
            modalidadPago = "CONTADO",
            fechaSalida = "13 Nov, 21:00",
            llegadaEstimada = "Entregado en agencia",
            progreso = 1f,
            ultimoReporte = "Ayer a las 10:05 hrs",
            ubicacionActual = "Agencia Central Trujillo - Counter 02",
            eventos = listOf(
                EventoDto("Recepcionado en Agencia", "Agencia Fiori, Lima", "13 Nov • 16:10", null, "COMPLETADO"),
                EventoDto("Despachado en Unidad Troncal", "Estación Central Lima Norte", "13 Nov • 21:00", null, "COMPLETADO"),
                EventoDto("Llegada & Descarga en Agencia", "Agencia Central Trujillo - Counter 02", "14 Nov • 10:05", null, "COMPLETADO"),
                EventoDto("Disponible para recojo físico", "Presentar DNI original físico para retiro.", "14 Nov • 10:30", null, "ACTUAL")
            )
        ),
        EnvioDto(
            guia = "GRT-001-0051874",
            codigoPreRegistro = "MVS-9Q2W4E",
            pinRetiro = "1187",
            origen = agencia("AQP-CER"),
            destino = agencia("CUS-WAN"),
            corredor = "Sur Andino",
            estado = "RECEPCIONADO",
            remitente = remitenteDemo,
            destinatario = PersonaDto("Rosa Huamán Ccori", "DNI", "41122334", "984556677"),
            carga = CargaDto("CAJA", "Artesanía textil", 6.10, 40, 30, 25),
            monto = 52.00,
            modalidadPago = "PAGO_DESTINO",
            fechaSalida = "Hoy, 18:00",
            llegadaEstimada = "Mañana, 12:00 hrs",
            progreso = 0.1f,
            ultimoReporte = "Hoy a las 11:40 hrs",
            ubicacionActual = "Clasificado en patio • Salida hoy 18:00 hrs",
            eventos = listOf(
                EventoDto("Recepcionado en Agencia", "Agencia Cercado, Arequipa", "Hoy • 11:40", null, "ACTUAL"),
                EventoDto("Despachado en Unidad Troncal", "Salida programada", "Hoy • 18:00", null, "PENDIENTE"),
                EventoDto("Llegada & Descarga en Agencia", "Agencia Wanchaq, Cusco", "Mañana • 12:00", null, "PENDIENTE")
            )
        )
    )

    val evidenciasIniciales = listOf(
        EvidenciaDto("EV-1", "IMG_01_frontal_sellado.jpg", 1.2, "Frente con cinta de seguridad", "Legibilidad comprobada", false),
        EvidenciaDto("EV-2", "IMG_02_dimensiones_largo.jpg", 1.4, "Cotización volumétrica", "Cinta métrica visible", false)
    )
}
