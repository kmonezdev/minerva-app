package com.movil.app_minerva.di

import com.google.gson.Gson
import com.movil.app_minerva.data.remote.api.AgenciaApiService
import com.movil.app_minerva.data.remote.api.AuthApiService
import com.movil.app_minerva.data.remote.api.EnvioApiService
import com.movil.app_minerva.data.remote.mock.MockApiInterceptor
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
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val AUTH_BASE_URL = "https://auth.marvisur.pe/v1/"
    private const val OPERACIONES_BASE_URL = "https://api.marvisur.pe/v1/"

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideOkHttpClient(mockInterceptor: MockApiInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            // Backend simulado: quitar esta línea al conectar la API real.
            .addInterceptor(mockInterceptor)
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
    fun provideEnvioRepository(api: EnvioApiService, agenciaApi: AgenciaApiService): EnvioRepository =
        EnvioRepositoryImpl(api, agenciaApi)
}
