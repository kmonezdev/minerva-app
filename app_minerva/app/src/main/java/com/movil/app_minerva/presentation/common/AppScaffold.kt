package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.movil.app_minerva.domain.model.RolUsuario
import com.movil.app_minerva.presentation.event.UiEvent
import com.movil.app_minerva.presentation.event.UiEventBus
import com.movil.app_minerva.presentation.navigation.BottomNavItem
import com.movil.app_minerva.presentation.navigation.RutasNav
import com.movil.app_minerva.ui.theme.InverseOnSurface
import com.movil.app_minerva.ui.theme.InverseSurface
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppScaffold(
    navController: NavHostController,
    eventBus: UiEventBus,
    rol: RolUsuario?,
    content: @Composable (PaddingValues) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val ruta = navController.currentBackStackEntryAsState().value?.destination?.route

    LaunchedEffect(Unit) {
        eventBus.events.collectLatest { event ->
            when (event) {
                is UiEvent.MostrarMensaje -> snackbarHostState.showSnackbar(event.mensaje)
            }
        }
    }

    val pantallaCompleta = ruta == null || ruta in RutasNav.pantallaCompleta
    val mostrarBottomBar = !pantallaCompleta && ruta in BottomNavItem.rutas && rol != RolUsuario.ASESOR

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) {
                Snackbar(it, containerColor = InverseSurface, contentColor = InverseOnSurface, shape = MaterialTheme.shapes.medium)
            }
        },
        topBar = {
            if (!pantallaCompleta) {
                AppTopBar(navController, onPerfil = {
                    navController.navigate(RutasNav.PERFIL) { launchSingleTop = true }
                })
            }
        },
        bottomBar = { if (mostrarBottomBar) AppBottomBar(navController) }
    ) { paddingValues ->
        content(paddingValues)
    }
}
