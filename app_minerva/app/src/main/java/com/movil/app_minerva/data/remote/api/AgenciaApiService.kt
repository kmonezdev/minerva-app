package com.movil.app_minerva.data.remote.api

import com.movil.app_minerva.data.remote.dto.AgenciaDto
import com.movil.app_minerva.data.remote.dto.ApiResponseDto
import com.movil.app_minerva.data.remote.dto.ListaDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Lambda minerva-{entorno}-agencias */
interface AgenciaApiService {
    @GET("agencias")
    suspend fun getAgencias(@Query("departamento") departamento: String? = null): ApiResponseDto<ListaDto<AgenciaDto>>

    @GET("agencias/{id}")
    suspend fun getAgencia(@Path("id") id: String): ApiResponseDto<AgenciaDto>
}
