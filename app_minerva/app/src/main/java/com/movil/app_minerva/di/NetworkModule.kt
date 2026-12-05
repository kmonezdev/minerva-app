package com.movil.app_minerva.di

import com.google.gson.Gson
import com.movil.app_minerva.data.remote.api.AgenciaApiService
import com.movil.app_minerva.data.remote.api.AuthApiService
import com.movil.app_minerva.data.remote.api.EnvioApiService
import com.movil.app_minerva.domain.repository.AgenciaRepository
import com.movil.app_minerva.domain.repository.AgenciaRepositoryImpl
import com.movil.app_minerva.domain.repository.AuthRepository
import com.movil.app_minerva.domain.repository.AuthRepositoryImpl
import com.movil.app_minerva.domain.repository.EnvioRepository
import com.movil.app_minerva.domain.repository.EnvioRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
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
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                // BASIC: método, URL, código y tiempo. BODY expondría contraseñas en Logcat.
                level = HttpLoggingInterceptor.Level.BASIC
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
    fun provideAuthRepository(api: AuthApiService): AuthRepository = AuthRepositoryImpl(api)

    @Provides
    @Singleton
    fun provideAgenciaRepository(api: AgenciaApiService): AgenciaRepository = AgenciaRepositoryImpl(api)

    @Provides
    @Singleton
    fun provideEnvioRepository(api: EnvioApiService): EnvioRepository = EnvioRepositoryImpl(api)
}
