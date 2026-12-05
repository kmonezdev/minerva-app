package com.movil.app_minerva.data.remote.dto

data class LoginRequestDto(
    val usuario: String,
    val clave: String,
    val rol: String
)
