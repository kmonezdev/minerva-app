package com.movil.app_minerva.presentation.screens.perfil

import androidx.lifecycle.ViewModel
import com.movil.app_minerva.domain.usecase.GetUsuarioActualUseCase
import com.movil.app_minerva.domain.usecase.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PerfilViewModel @Inject constructor(
    getUsuarioActual: GetUsuarioActualUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {
    val usuario = getUsuarioActual()

    fun logout() = logoutUseCase()
}
