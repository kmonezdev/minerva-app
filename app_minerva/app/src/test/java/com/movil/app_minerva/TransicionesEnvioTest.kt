package com.movil.app_minerva

import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.domain.model.Carga
import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.EstadoEnvio
import com.movil.app_minerva.domain.model.EstadoEvento
import com.movil.app_minerva.domain.model.EventoSeguimiento
import com.movil.app_minerva.domain.model.ModalidadPago
import com.movil.app_minerva.domain.model.Persona
import com.movil.app_minerva.domain.model.TipoBulto
import com.movil.app_minerva.domain.model.TipoDocumento
import com.movil.app_minerva.domain.usecase.TransicionesEnvio
import com.movil.app_minerva.domain.usecase.UnidadDespacho
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TransicionesEnvioTest {

    private val lima = Agencia("LIM-FIO", "Agencia Fiori", "Lima", "Lima", "x", "x")
    private val aqp = Agencia("AQP-TER", "Agencia Terminal Terrestre", "Arequipa", "Arequipa", "x", "x")
    private val unidad = UnidadDespacho("Tracto T-402", "V7T-824", "Roberto Gómez")

    /** Envío tal como lo crea la recepción en agencia. */
    private val recepcionado = Envio(
        guia = "GRT-001-0000001", codigoPreRegistro = "MVS-ABCD23", pinRetiro = "4321",
        origen = lima, destino = aqp, corredor = "Lima - Arequipa", estado = EstadoEnvio.RECEPCIONADO,
        remitente = Persona("Juan Ramos", TipoDocumento.DNI, "45892147", "987654321"),
        destinatario = Persona("María Valdivia", TipoDocumento.DNI, "48291035", "958123456"),
        carga = Carga(TipoBulto.CAJA, "Repuestos", 4.8, 30, 20, 15), monto = 44.5,
        modalidadPago = ModalidadPago.PAGO_DESTINO, fechaSalida = "Por programar", llegadaEstimada = "24-48 hrs",
        progreso = 0.1f, ultimoReporte = "05 dic • 03:31", ubicacionActual = "En Agencia Fiori (Lima)",
        eventos = listOf(
            EventoSeguimiento(TransicionesEnvio.HITO_RECEPCION, "Agencia Fiori, Lima", "05 dic • 03:31", "Pesaje oficial", EstadoEvento.ACTUAL),
            EventoSeguimiento(TransicionesEnvio.HITO_DESPACHO, "Salida programada", "Por programar", null, EstadoEvento.PENDIENTE),
            EventoSeguimiento(TransicionesEnvio.HITO_LLEGADA, "Agencia Terminal Terrestre, Arequipa", "Estimado", null, EstadoEvento.PENDIENTE),
            EventoSeguimiento(TransicionesEnvio.HITO_DISPONIBLE, "SMS y WhatsApp", "Pendiente", null, EstadoEvento.PENDIENTE)
        )
    )

    private fun estados(envio: Envio) = envio.eventos.associate { it.titulo to it.estado }

    @Test
    fun cicloCompleto_recepcionHastaEntrega() {
        val enTransito = TransicionesEnvio.despachar(recepcionado, unidad, "05 dic • 10:00")
        assertEquals(EstadoEnvio.EN_TRANSITO, enTransito.estado)
        assertEquals(EstadoEvento.COMPLETADO, estados(enTransito)[TransicionesEnvio.HITO_RECEPCION])
        assertEquals(EstadoEvento.ACTUAL, estados(enTransito)[TransicionesEnvio.HITO_DESPACHO])
        assertTrue(enTransito.eventos.first { it.titulo == TransicionesEnvio.HITO_DESPACHO }.detalle.contains("V7T-824"))
        assertEquals("Pesaje oficial", enTransito.eventos.first().nota) // conserva la nota de pesaje
        assertNotNull(enTransito.rastreo)
        assertEquals("Tracto T-402", enTransito.rastreo!!.unidad)
        assertEquals(0, enTransito.rastreo!!.satelites) // sin GPS integrado

        val listo = TransicionesEnvio.registrarLlegada(enTransito, "06 dic • 08:30")
        assertEquals(EstadoEnvio.LISTO_RECOJO, listo.estado)
        assertEquals(1f, listo.progreso)
        assertNull(listo.rastreo)
        assertEquals(EstadoEvento.COMPLETADO, estados(listo)[TransicionesEnvio.HITO_LLEGADA])
        assertEquals(EstadoEvento.ACTUAL, estados(listo)[TransicionesEnvio.HITO_DISPONIBLE])

        val entregado = TransicionesEnvio.entregar(listo, "48291035", "4321", "06 dic • 15:00")
        assertEquals(EstadoEnvio.ENTREGADO, entregado.estado)
        assertEquals(TransicionesEnvio.HITO_ENTREGA, entregado.eventos.last().titulo)
        assertTrue(entregado.eventos.all { it.estado == EstadoEvento.COMPLETADO })
        assertEquals(5, entregado.eventos.size)
        assertNull(TransicionesEnvio.siguienteAccion(entregado.estado))
    }

    @Test
    fun noSePuedeSaltarEtapas() {
        assertThrows(IllegalArgumentException::class.java) { TransicionesEnvio.registrarLlegada(recepcionado, "x") }
        assertThrows(IllegalArgumentException::class.java) { TransicionesEnvio.entregar(recepcionado, "48291035", "4321", "x") }
        val enTransito = TransicionesEnvio.despachar(recepcionado, unidad, "x")
        assertThrows(IllegalArgumentException::class.java) { TransicionesEnvio.despachar(enTransito, unidad, "x") }
    }

    @Test
    fun despachoExigeDatosDeLaUnidad() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            TransicionesEnvio.despachar(recepcionado, UnidadDespacho("Tracto", "", "Piloto"), "x")
        }
        assertEquals("Indica la unidad, la placa y el conductor", error.message)
    }

    @Test
    fun entregaVerificaDocumentoYPin() {
        val listo = TransicionesEnvio.registrarLlegada(TransicionesEnvio.despachar(recepcionado, unidad, "x"), "y")
        val docMalo = assertThrows(IllegalArgumentException::class.java) { TransicionesEnvio.entregar(listo, "11111111", "4321", "z") }
        assertTrue(docMalo.message!!.contains("48****35")) // no revela el DNI completo
        val pinMalo = assertThrows(IllegalArgumentException::class.java) { TransicionesEnvio.entregar(listo, "48291035", "0000", "z") }
        assertEquals("La clave PIN de retiro es incorrecta", pinMalo.message)
        assertEquals(EstadoEnvio.ENTREGADO, TransicionesEnvio.entregar(listo, " 48291035 ", "4321", "z").estado)
    }
}
