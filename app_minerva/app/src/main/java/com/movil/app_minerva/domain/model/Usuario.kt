package com.movil.app_minerva.domain.model

enum class RolUsuario { CLIENTE, ASESOR }

enum class TipoDocumento(val etiqueta: String, val longitud: Int) {
    DNI("DNI", 8),
    RUC("RUC", 11),
    CE("CE", 9),
    EMAIL("Email", 0);
}

data class Usuario(
    val id: String,
    val nombres: String,
    val tipoDocumento: TipoDocumento,
    val numeroDocumento: String,
    val correo: String,
    val telefono: String,
    val rol: RolUsuario,
    val agencia: String? = null,
    val ventanilla: String? = null,
    val codigoAsesor: String? = null,
    val verificado: Boolean = true
) {
    val iniciales: String
        get() {
            val partes = nombres.split(" ").filter { it.isNotBlank() }
            return listOfNotNull(partes.firstOrNull(), partes.drop(1).lastOrNull())
                .joinToString("") { it.first().uppercase() }
        }

    /** DNI enmascarado: 45****89 */
    val documentoEnmascarado: String
        get() = if (numeroDocumento.length > 4)
            numeroDocumento.take(2) + "*".repeat(numeroDocumento.length - 4) + numeroDocumento.takeLast(2)
        else numeroDocumento
}
