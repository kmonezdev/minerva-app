package com.movil.app_minerva.presentation.screens.registro

import com.movil.app_minerva.domain.model.TipoDocumento

data class RegistroUiState(
    val tipoDocumento: TipoDocumento = TipoDocumento.DNI,
    val numeroDocumento: String = "",
    val nombres: String = "",
    val correo: String = "",
    val telefono: String = "",
    val clave: String = "",
    val claveVisible: Boolean = false,
    val aceptaTerminos: Boolean = false,
    val intentoEnviar: Boolean = false,
    val isLoading: Boolean = false
) {
    val errorDocumento: String?
        get() = when {
            numeroDocumento.isEmpty() && !intentoEnviar -> null
            numeroDocumento.length != tipoDocumento.longitud ->
                "El ${tipoDocumento.etiqueta} debe tener ${tipoDocumento.longitud} dígitos"
            else -> null
        }

    val errorCorreo: String?
        get() = if ((correo.isNotEmpty() || intentoEnviar) && !Regex("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$").matches(correo))
            "Ingresa un correo válido" else null

    val errorTelefono: String?
        get() = if ((telefono.isNotEmpty() || intentoEnviar) && (telefono.length != 9 || !telefono.startsWith("9")))
            "El móvil debe tener 9 dígitos y empezar con 9" else null

    val claveLongitudOk: Boolean get() = clave.length >= 6
    val claveSimboloOk: Boolean get() = clave.any { !it.isLetter() }

    val errorNombres: String?
        get() = if ((nombres.isNotEmpty() || intentoEnviar) && nombres.trim().length < 3)
            (if (tipoDocumento == TipoDocumento.RUC) "Ingresa la razón social" else "Ingresa tus nombres y apellidos") else null

    val formularioValido: Boolean
        get() = numeroDocumento.length == tipoDocumento.longitud && errorNombres == null && nombres.isNotBlank() &&
            errorCorreo == null && correo.isNotEmpty() &&
            errorTelefono == null && telefono.isNotEmpty() &&
            claveLongitudOk && claveSimboloOk && aceptaTerminos
}
