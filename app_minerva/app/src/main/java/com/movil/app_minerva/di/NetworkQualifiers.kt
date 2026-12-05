package com.movil.app_minerva.di

import javax.inject.Qualifier

/** Retrofit del servicio de cuentas (login / registro). */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthRetrofit

/** Retrofit del servicio de operaciones (agencias, envíos, pre-registros). */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OperacionesRetrofit
