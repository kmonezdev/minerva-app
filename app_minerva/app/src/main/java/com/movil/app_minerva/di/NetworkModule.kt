package com.movil.app_minerva.di

import com.google.gson.Gson
import android.content.Context
import com.movil.app_minerva.data.local.ArchivoRepositoryImpl
import com.movil.app_minerva.data.local.SesionLocal
import com.movil.app_minerva.data.remote.ReintentoInterceptor
import com.movil.app_minerva.data.remote.api.AgenciaApiService
import com.movil.app_minerva.data.remote.api.AuthApiService
import com.movil.app_minerva.data.remote.api.EnvioApiService
import com.movil.app_minerva.domain.repository.AgenciaRepository
import com.movil.app_minerva.domain.repository.ArchivoRepository
import com.movil.app_minerva.domain.repository.AgenciaRepositoryImpl
import com.movil.app_minerva.domain.repository.AuthRepository
import com.movil.app_minerva.domain.repository.AuthRepositoryImpl
import com.movil.app_minerva.domain.repository.EnvioRepository
import com.movil.app_minerva.domain.repository.EnvioRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // API HTTP de API Gateway (stack minerva-dev-api). Retrofit exige la "/" final.
    private const val OPERACIONES_BASE_URL = "https://vtrylpe9af.execute-api.us-east-1.amazonaws.com/"

    // El login y el registro los atiende la Lambda de usuarios de la misma API.
    private const val AUTH_BASE_URL = OPERACIONES_BASE_URL

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            // Las Lambdas pueden tardar unos segundos en su primer arranque (cold start).
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            // Las redes móviles cortan en silencio las conexiones inactivas: no reutilizarlas
            // pasados 20 s y, en HTTP/2, comprobar que sigan vivas.
            .connectionPool(ConnectionPool(5, 20, TimeUnit.SECONDS))
            .pingInterval(15, TimeUnit.SECONDS)
            .addInterceptor(ReintentoInterceptor())
            .addInterceptor(HttpLoggingInterceptor().apply {
                // BASIC: método, URL, código y tiempo. BODY expondría contraseñas en Logcat.
                level = HttpLoggingInterceptor.Level.BASIC
                // Las URLs prefirmadas de S3 llevan firma y credenciales temporales: no se escriben en Logcat.
                redactQueryParams("X-Amz-Signature", "X-Amz-Security-Token", "X-Amz-Credential")
            })
            .build()
    }

    // --- Retrofit para Cuentas ---
    @Provides
    @Singleton
    @AuthRetrofit
    fun provideAuthRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl(AUTH_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(@AuthRetrofit retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    // --- Retrofit para Operaciones ---
    @Provides
    @Singleton
    @OperacionesRetrofit
    fun provideOperacionesRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl(OPERACIONES_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideAgenciaApiService(@OperacionesRetrofit retrofit: Retrofit): AgenciaApiService {
        return retrofit.create(AgenciaApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideEnvioApiService(@OperacionesRetrofit retrofit: Retrofit): EnvioApiService {
        return retrofit.create(EnvioApiService::class.java)
    }

    // --- Repositorios ---
    @Provides
    @Singleton
    fun provideAuthRepository(api: AuthApiService, sesion: SesionLocal): AuthRepository = AuthRepositoryImpl(api, sesion)

    @Provides
    @Singleton
    fun provideAgenciaRepository(api: AgenciaApiService): AgenciaRepository = AgenciaRepositoryImpl(api)

    @Provides
    @Singleton
    fun provideEnvioRepository(api: EnvioApiService, archivos: ArchivoRepository): EnvioRepository =
        EnvioRepositoryImpl(api, archivos)

    @Provides
    @Singleton
    fun provideArchivoRepository(@ApplicationContext context: Context, client: OkHttpClient): ArchivoRepository =
        ArchivoRepositoryImpl(context, client)
}
