package com.movil.app_minerva.data.remote.api

import com.movil.app_minerva.data.remote.dto.AgenciaDto
import com.movil.app_minerva.data.remote.dto.ApiResponseDto
import com.movil.app_minerva.data.remote.dto.ResumenAgenciaDto
import retrofit2.http.GET
import retrofit2.http.Query

interface AgenciaApiService {
    @GET("agencias")
    suspend fun getAgencias(@Query("departamento") departamento: String? = null): ApiResponseDto<List<AgenciaDto>>

    @GET("departamentos")
    suspend fun getDepartamentos(): ApiResponseDto<List<String>>

    @GET("agencia/resumen")
    suspend fun getResumen(): ApiResponseDto<ResumenAgenciaDto>
}
