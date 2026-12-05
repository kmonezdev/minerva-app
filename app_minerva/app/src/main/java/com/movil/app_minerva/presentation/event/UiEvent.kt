package com.movil.app_minerva.presentation.event

sealed interface UiEvent {
    data class MostrarMensaje(val mensaje: String) : UiEvent
}
