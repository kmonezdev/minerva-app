package com.movil.app_minerva.presentation.navigation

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
    const val PRE_REGISTRO_FLOW = "preregistro?origen={origen}&destino={destino}"
    const val PRE_RUTA = "preregistro/ruta"
    const val PRE_CARGA = "preregistro/carga"
    const val PRE_GENERADO = "preregistro/generado"

    // Flujo de validación del asesor (grafo anidado con ViewModel compartido)
    const val VALIDACION_FLOW = "validacion?codigo={codigo}"
    const val VALIDAR = "validacion/validar"
    const val RECEPCION = "validacion/recepcion"

    // Detalle
    const val EVIDENCIA = "evidencia/{codigo}"
    const val DETALLE = "detalle/{guia}"
    const val MAPA = "mapa/{guia}"

    const val ARG_GUIA = "guia"
    const val ARG_CODIGO = "codigo"
    const val ARG_ORIGEN = "origen"
    const val ARG_DESTINO = "destino"

    /** Código usado cuando la evidencia se adjunta antes de generar el pre-registro. */
    const val CODIGO_BORRADOR = "BORRADOR"

    fun seguimiento(guia: String? = null) = if (guia.isNullOrBlank()) "seguimiento" else "seguimiento?guia=$guia"
    fun preRegistro(origen: String? = null, destino: String? = null) =
        if (origen == null || destino == null) "preregistro" else "preregistro?origen=$origen&destino=$destino"
    fun validacion(codigo: String? = null) = if (codigo.isNullOrBlank()) "validacion" else "validacion?codigo=$codigo"
    fun evidencia(codigo: String) = "evidencia/$codigo"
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
        EVIDENCIA -> "Evidencia de Carga"
        DETALLE -> "Detalle del Envío"
        MAPA -> "Rastreo Satelital en Vivo"
        else -> "Expreso Marvisur"
    }
}
