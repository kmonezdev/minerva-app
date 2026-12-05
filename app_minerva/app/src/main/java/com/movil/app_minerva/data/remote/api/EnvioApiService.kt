package com.movil.app_minerva.data.remote.api

import com.movil.app_minerva.data.remote.dto.ApiResponseDto
import com.movil.app_minerva.data.remote.dto.CotizacionDto
import com.movil.app_minerva.data.remote.dto.CotizacionRequestDto
import com.movil.app_minerva.data.remote.dto.EnvioDto
import com.movil.app_minerva.data.remote.dto.EvidenciaDto
import com.movil.app_minerva.data.remote.dto.PreRegistroDto
import com.movil.app_minerva.data.remote.dto.PreRegistroRequestDto
import com.movil.app_minerva.data.remote.dto.RecepcionDto
import com.movil.app_minerva.data.remote.dto.RecepcionRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface EnvioApiService {
    @GET("envios")
    suspend fun getMisEnvios(): ApiResponseDto<List<EnvioDto>>

    @GET("envios/{guia}")
    suspend fun getEnvio(@Path("guia") guia: String): ApiResponseDto<EnvioDto>

    @POST("cotizaciones")
    suspend fun cotizar(@Body request: CotizacionRequestDto): ApiResponseDto<CotizacionDto>

    @POST("preregistros")
    suspend fun crearPreRegistro(@Body request: PreRegistroRequestDto): ApiResponseDto<PreRegistroDto>

    @GET("preregistros/{codigo}")
    suspend fun getPreRegistro(@Path("codigo") codigo: String): ApiResponseDto<PreRegistroDto>

    @POST("recepciones")
    suspend fun confirmarRecepcion(@Body request: RecepcionRequestDto): ApiResponseDto<RecepcionDto>

    @GET("preregistros/{codigo}/evidencias")
    suspend fun getEvidencias(@Path("codigo") codigo: String): ApiResponseDto<List<EvidenciaDto>>

    @POST("preregistros/{codigo}/evidencias")
    suspend fun guardarEvidencias(@Path("codigo") codigo: String, @Body evidencias: List<EvidenciaDto>): ApiResponseDto<Boolean>
}
