package com.movil.app_minerva.domain.model

enum class TipoDocumento(val etiqueta: String, val longitud: Int) {
    DNI("DNI", 8),
    RUC("RUC", 11),
    CE("CE", 9),
    EMAIL("Email", 0);
}
