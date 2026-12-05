package com.movil.app_minerva.data.remote.api

import com.movil.app_minerva.data.remote.dto.ApiResponseDto
import com.movil.app_minerva.data.remote.dto.LoginRequestDto
import com.movil.app_minerva.data.remote.dto.RegistroRequestDto
import com.movil.app_minerva.data.remote.dto.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): ApiResponseDto<UsuarioDto>

    @POST("auth/registro")
    suspend fun registrar(@Body request: RegistroRequestDto): ApiResponseDto<UsuarioDto>
}
