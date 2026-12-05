package com.movil.app_minerva.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Store
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(val ruta: String, val destino: String, val titulo: String, val icono: ImageVector) {
    object Inicio : BottomNavItem(RutasNav.INICIO, RutasNav.INICIO, "Inicio", Icons.Default.LocalShipping)
    object Seguimiento : BottomNavItem(RutasNav.SEGUIMIENTO, RutasNav.seguimiento(), "Seguimiento", Icons.Default.QrCodeScanner)
    object Cotizador : BottomNavItem(RutasNav.COTIZADOR, RutasNav.COTIZADOR, "Cotizador", Icons.Default.Calculate)
    object Agencias : BottomNavItem(RutasNav.AGENCIAS, RutasNav.AGENCIAS, "Agencias", Icons.Default.Store)
    object Perfil : BottomNavItem(RutasNav.PERFIL, RutasNav.PERFIL, "Perfil", Icons.Default.ManageAccounts)

    companion object {
        val items: List<BottomNavItem> by lazy { listOf(Inicio, Seguimiento, Cotizador, Agencias, Perfil) }
        val rutas: Set<String> by lazy { items.map { it.ruta }.toSet() }
    }
}
