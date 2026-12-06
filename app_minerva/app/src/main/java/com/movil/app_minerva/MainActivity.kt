package com.movil.app_minerva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.movil.app_minerva.domain.model.RolUsuario
import com.movil.app_minerva.domain.usecase.GetUsuarioActualUseCase
import com.movil.app_minerva.presentation.common.AppScaffold
import com.movil.app_minerva.presentation.event.UiEventBus
import com.movil.app_minerva.presentation.navigation.AppNavigation
import com.movil.app_minerva.presentation.navigation.RutasNav
import com.movil.app_minerva.ui.theme.App_minervaTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var eventBus: UiEventBus

    @Inject
    lateinit var getUsuarioActual: GetUsuarioActualUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            App_minervaTheme {
                val navController = rememberNavController()
                val usuario by getUsuarioActual().collectAsStateWithLifecycle()
                // Con sesión guardada se abre directo en su pantalla principal (una sola vez al crear).
                val rutaInicial = remember {
                    when (getUsuarioActual().value?.rol) {
                        RolUsuario.ASESOR -> RutasNav.ASESOR
                        RolUsuario.CLIENTE -> RutasNav.INICIO
                        null -> RutasNav.LOGIN
                    }
                }
                AppScaffold(navController, eventBus, usuario?.rol) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .consumeWindowInsets(paddingValues)
                    ) {
                        AppNavigation(navController, rutaInicial)
                    }
                }
            }
        }
    }
}
