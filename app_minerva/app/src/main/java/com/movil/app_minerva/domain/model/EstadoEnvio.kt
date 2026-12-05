package com.movil.app_minerva.domain.model

enum class EstadoEnvio(val etiqueta: String) {
    PRE_REGISTRADO("Pre-registrado"),
    RECEPCIONADO("Recepcionado"),
    EN_TRANSITO("En tránsito"),
    LISTO_RECOJO("¡Listo para recojo!"),
    ENTREGADO("Entregado")
}
