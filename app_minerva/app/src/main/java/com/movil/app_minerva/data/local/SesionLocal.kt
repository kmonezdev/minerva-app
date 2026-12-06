package com.movil.app_minerva.data.local

import android.content.Context
import com.google.gson.Gson
import com.movil.app_minerva.data.remote.dto.UsuarioDto
import com.movil.app_minerva.data.remote.dto.toDto
import com.movil.app_minerva.domain.model.Usuario
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Guarda el usuario en sesión en las preferencias privadas de la app para no pedir el login
 * en cada apertura. Solo el perfil (nombre, documento, rol...): nunca la contraseña.
 */
@Singleton
class SesionLocal @Inject constructor(
    @ApplicationContext context: Context,
    private val gson: Gson
) {
    private val prefs = context.getSharedPreferences("sesion_minerva", Context.MODE_PRIVATE)

    fun leer(): Usuario? = prefs.getString(CLAVE_USUARIO, null)?.let { json ->
        runCatching { gson.fromJson(json, UsuarioDto::class.java).toDomain() }.getOrNull()
    }

    fun guardar(usuario: Usuario) {
        prefs.edit().putString(CLAVE_USUARIO, gson.toJson(usuario.toDto())).apply()
    }

    fun borrar() {
        prefs.edit().remove(CLAVE_USUARIO).apply()
    }

    private companion object {
        const val CLAVE_USUARIO = "usuario"
    }
}
