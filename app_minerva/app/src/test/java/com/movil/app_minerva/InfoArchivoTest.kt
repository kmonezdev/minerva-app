package com.movil.app_minerva

import com.movil.app_minerva.domain.model.InfoArchivo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InfoArchivoTest {

    @Test
    fun normalizaLaExtensionSegunElTipoReal() {
        assertEquals("IMG_2041.jpg", InfoArchivo("IMG_2041.JPEG", 1000, "image/jpeg").nombreNormalizado)
        assertEquals("captura.png", InfoArchivo("captura", 1000, "image/png").nombreNormalizado)
        assertEquals("video.mp4", InfoArchivo("video.MP4", 1000, "video/mp4").nombreNormalizado)
        assertEquals("evidencia.jpg", InfoArchivo(".jpg", 1000, "image/jpeg").nombreNormalizado)
    }

    @Test
    fun rechazaFormatosQueLaApiNoAdmite() {
        assertNull(InfoArchivo("foto.heic", 1000, "image/heic").extensionAdmitida)
        assertNull(InfoArchivo("foto.webp", 1000, "image/webp").extensionAdmitida)
        assertNull(InfoArchivo("video.mov", 1000, "video/quicktime").extensionAdmitida)
        assertEquals("jpg", InfoArchivo("a.jpg", 1, "image/jpeg").extensionAdmitida)
    }

    @Test
    fun calculaTamanoYTipo() {
        val video = InfoArchivo("v.mp4", 5L * 1024 * 1024, "video/mp4", duracionMs = 14_000)
        assertEquals(5.0, video.tamanoMb, 0.0001)
        assertTrue(video.esVideo)
        assertFalse(InfoArchivo("a.jpg", 1, "image/jpeg").esVideo)
    }
}
