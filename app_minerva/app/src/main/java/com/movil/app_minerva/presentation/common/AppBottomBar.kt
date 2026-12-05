package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.movil.app_minerva.presentation.navigation.BottomNavItem
import com.movil.app_minerva.presentation.navigation.RutasNav
import com.movil.app_minerva.ui.theme.BorderSubtle
import com.movil.app_minerva.ui.theme.Graphite
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryFixed

@Composable
fun AppBottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Column {
        HorizontalDivider(color = BorderSubtle)
        NavigationBar(containerColor = Color.White) {
            BottomNavItem.items.forEach { item ->
                NavigationBarItem(
                    icon = { Icon(item.icono, contentDescription = item.titulo) },
                    label = { Text(item.titulo, style = MaterialTheme.typography.labelSmall) },
                    selected = currentRoute == item.ruta,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MarvisurPrimary,
                        selectedTextColor = MarvisurPrimary,
                        indicatorColor = MarvisurPrimaryFixed,
                        unselectedIconColor = Graphite,
                        unselectedTextColor = Graphite
                    ),
                    onClick = {
                        navController.navigate(item.destino) {
                            // Inicio es la raíz de las pestañas (el login se retira de la pila al autenticarse)
                            popUpTo(RutasNav.INICIO) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}
