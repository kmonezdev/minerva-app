package com.movil.app_minerva.data.remote.api

import com.movil.app_minerva.data.remote.dto.ApiResponseDto
import com.movil.app_minerva.data.remote.dto.CotizacionDto
import com.movil.app_minerva.data.remote.dto.CotizacionRequestDto
import com.movil.app_minerva.data.remote.dto.EnvioDto
import com.movil.app_minerva.data.remote.dto.EvidenciaDto
import com.movil.app_minerva.data.remote.dto.ListaDto
import com.movil.app_minerva.data.remote.dto.PreRegistroDto
import com.movil.app_minerva.data.remote.dto.PreRegistroRequestDto
import com.movil.app_minerva.data.remote.dto.RecepcionDto
import com.movil.app_minerva.data.remote.dto.RecepcionRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface EnvioApiService {

    // --- Lambda minerva-{entorno}-envios ---
    @GET("envios")
    suspend fun getEnvios(
        @Query("remitenteDocumento") remitenteDocumento: String? = null,
        @Query("destinatarioDocumento") destinatarioDocumento: String? = null
    ): ApiResponseDto<ListaDto<EnvioDto>>

    @GET("envios/{guia}")
    suspend fun getEnvio(@Path("guia") guia: String): ApiResponseDto<EnvioDto>

    @POST("envios")
    suspend fun crearEnvio(@Body envio: EnvioDto): ApiResponseDto<EnvioDto>

    @PUT("envios/{guia}")
    suspend fun actualizarEnvio(@Path("guia") guia: String, @Body envio: EnvioDto): ApiResponseDto<EnvioDto>

    // --- Lambda minerva-{entorno}-cotizaciones ---
    @POST("cotizaciones")
    suspend fun cotizar(@Body request: CotizacionRequestDto): ApiResponseDto<CotizacionDto>

    // --- Lambda minerva-{entorno}-preregistros ---
    @POST("preregistros")
    suspend fun crearPreRegistro(@Body request: PreRegistroRequestDto): ApiResponseDto<PreRegistroDto>

    /** Pre-registros vigentes (no vencidos) del remitente. */
    @GET("preregistros")
    suspend fun getPreRegistros(@Query("remitenteDocumento") remitenteDocumento: String): ApiResponseDto<ListaDto<PreRegistroDto>>

    @GET("preregistros/{codigo}")
    suspend fun getPreRegistro(@Path("codigo") codigo: String): ApiResponseDto<PreRegistroDto>

    @PUT("preregistros/{codigo}")
    suspend fun actualizarPreRegistro(@Path("codigo") codigo: String, @Body preRegistro: PreRegistroDto): ApiResponseDto<PreRegistroDto>

    // --- Lambda minerva-{entorno}-recepciones ---
    @POST("recepciones")
    suspend fun crearRecepcion(@Body request: RecepcionRequestDto): ApiResponseDto<RecepcionDto>

    @GET("recepciones")
    suspend fun getRecepciones(): ApiResponseDto<ListaDto<RecepcionDto>>

    // --- Lambda minerva-{entorno}-evidencias ---
    @GET("preregistros/{codigo}/evidencias")
    suspend fun getEvidencias(@Path("codigo") codigo: String): ApiResponseDto<ListaDto<EvidenciaDto>>

    /** Incluye downloadUrl (URL prefirmada para ver el archivo). */
    @GET("preregistros/{codigo}/evidencias/{id}")
    suspend fun getEvidencia(@Path("codigo") codigo: String, @Path("id") id: String): ApiResponseDto<EvidenciaDto>

    @POST("preregistros/{codigo}/evidencias")
    suspend fun crearEvidencia(@Path("codigo") codigo: String, @Body evidencia: EvidenciaDto): ApiResponseDto<EvidenciaDto>

    @DELETE("preregistros/{codigo}/evidencias/{id}")
    suspend fun eliminarEvidencia(@Path("codigo") codigo: String, @Path("id") id: String): Response<Unit>
}
