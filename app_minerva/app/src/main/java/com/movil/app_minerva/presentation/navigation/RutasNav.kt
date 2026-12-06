package com.movil.app_minerva.presentation.navigation

import com.movil.app_minerva.domain.model.Evidencia

object RutasNav {
    // Autenticación
    const val LOGIN = "login"
    const val REGISTRO = "registro"

    // Cliente (pestañas)
    const val INICIO = "inicio"
    const val SEGUIMIENTO = "seguimiento?guia={guia}"
    const val COTIZADOR = "cotizador"
    const val AGENCIAS = "agencias"
    const val PERFIL = "perfil"

    // Asesor
    const val ASESOR = "asesor"

    // Flujo de pre-registro (grafo anidado con ViewModel compartido)
    const val PRE_REGISTRO_FLOW = "preregistro?origen={origen}&destino={destino}&peso={peso}&largo={largo}&ancho={ancho}&alto={alto}"
    const val PRE_RUTA = "preregistro/ruta"
    const val PRE_CARGA = "preregistro/carga"
    const val PRE_GENERADO = "preregistro/generado"

    // Flujo de validación del asesor (grafo anidado con ViewModel compartido)
    const val VALIDACION_FLOW = "validacion?codigo={codigo}"
    const val VALIDAR = "validacion/validar"
    const val RECEPCION = "validacion/recepcion"
    const val GESTION = "gestion"
    const val MI_PRE_REGISTRO = "mipreregistro/{codigo}"

    // Detalle
    const val EVIDENCIA = "evidencia/{codigo}"
    const val DETALLE = "detalle/{guia}"
    const val MAPA = "mapa/{guia}"

    const val ARG_GUIA = "guia"
    const val ARG_CODIGO = "codigo"
    const val ARG_ORIGEN = "origen"
    const val ARG_DESTINO = "destino"
    const val ARG_PESO = "peso"
    const val ARG_LARGO = "largo"
    const val ARG_ANCHO = "ancho"
    const val ARG_ALTO = "alto"

    /** Código usado cuando la evidencia se adjunta antes de generar el pre-registro. */
    const val CODIGO_BORRADOR = Evidencia.CODIGO_BORRADOR

    fun seguimiento(guia: String? = null) = if (guia.isNullOrBlank()) "seguimiento" else "seguimiento?guia=$guia"
    fun preRegistro(origen: String? = null, destino: String? = null) =
        if (origen == null || destino == null) "preregistro" else "preregistro?origen=$origen&destino=$destino"

    /** Desde el cotizador: lleva también el peso y las medidas cotizadas. */
    fun preRegistroDesdeCotizacion(origen: String, destino: String, peso: String, largo: String, ancho: String, alto: String) =
        "preregistro?origen=$origen&destino=$destino&peso=$peso&largo=$largo&ancho=$ancho&alto=$alto"
    fun validacion(codigo: String? = null) = if (codigo.isNullOrBlank()) "validacion" else "validacion?codigo=$codigo"
    fun evidencia(codigo: String) = "evidencia/$codigo"
    fun miPreRegistro(codigo: String) = "mipreregistro/$codigo"
    fun detalle(guia: String) = "detalle/$guia"
    fun mapa(guia: String) = "mapa/$guia"

    /** Rutas sin top bar ni bottom bar. */
    val pantallaCompleta = setOf(LOGIN, REGISTRO)

    /** Rutas raíz: top bar de marca (sin flecha atrás). */
    val raiz = setOf(INICIO, SEGUIMIENTO, COTIZADOR, AGENCIAS, PERFIL, ASESOR)

    fun getTitulo(ruta: String?): String = when (ruta) {
        INICIO -> "Inicio"
        SEGUIMIENTO -> "Seguimiento"
        COTIZADOR -> "Cotizador"
        AGENCIAS -> "Agencias"
        PERFIL -> "Mi Perfil"
        ASESOR -> "Recepción de Envíos"
        PRE_RUTA, PRE_CARGA, PRE_GENERADO -> "Nuevo Envío"
        VALIDAR, RECEPCION -> "Recepción de Envíos"
        GESTION -> "Despacho y Entrega"
        MI_PRE_REGISTRO -> "Mi Pre-registro"
        EVIDENCIA -> "Evidencia de Carga"
        DETALLE -> "Detalle del Envío"
        MAPA -> "Rastreo Satelital en Vivo"
        else -> "Expreso Marvisur"
    }
}
