package com.movil.app_minerva

import com.movil.app_minerva.domain.model.InfoArchivo
import com.movil.app_minerva.domain.model.ReglasEvidencia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglasEvidenciaTest {

    private val foto = InfoArchivo("caja.jpg", 1_200_000, "image/jpeg")
    private fun video(seg: Int, bytes: Long = 5_000_000) = InfoArchivo("v.mp4", bytes, "video/mp4", duracionMs = seg * 1000L)

    @Test
    fun admiteFotosYVideoDentroDeLosLimites() {
        assertNull(ReglasEvidencia.motivoRechazo(foto, fotos = 2, videos = 1, totalMb = 10.0))
        assertNull(ReglasEvidencia.motivoRechazo(video(15), fotos = 3, videos = 0, totalMb = 3.0))
        assertNull(ReglasEvidencia.motivoRechazo(video(16), fotos = 0, videos = 0, totalMb = 0.0)) // tolerancia de 1 s
    }

    @Test
    fun rechazaVideoDeMasDe15Segundos() {
        assertEquals("el video dura 18 s (máximo 15 s)", ReglasEvidencia.motivoRechazo(video(18), 0, 0, 0.0))
    }

    @Test
    fun rechazaPorCantidadFormatoYTamano() {
        assertEquals("máximo 3 fotografías", ReglasEvidencia.motivoRechazo(foto, fotos = 3, videos = 0, totalMb = 1.0))
        assertEquals("solo se permite 1 video", ReglasEvidencia.motivoRechazo(video(5), fotos = 0, videos = 1, totalMb = 1.0))
        assertTrue(ReglasEvidencia.motivoRechazo(InfoArchivo("a.heic", 10, "image/heic"), 0, 0, 0.0)!!.startsWith("formato no admitido"))
        val grande = video(10, bytes = 20L * 1024 * 1024)
        assertEquals("supera el límite de 25 MB (20.0 MB)", ReglasEvidencia.motivoRechazo(grande, 1, 0, totalMb = 6.0))
    }

    @Test
    fun generaNombreSiElSelectorSoloEntregaUnNumero() {
        assertEquals("IMG_20261205_043712.jpg", ReglasEvidencia.nombreArchivo(InfoArchivo("35", 1, "image/jpeg"), "20261205_043712"))
        assertEquals("VID_20261205_043712.mp4", ReglasEvidencia.nombreArchivo(InfoArchivo("37.mp4", 1, "video/mp4"), "20261205_043712"))
        assertEquals("caja_frontal.jpg", ReglasEvidencia.nombreArchivo(InfoArchivo("caja_frontal.jpeg", 1, "image/jpeg"), "x"))
    }
}
