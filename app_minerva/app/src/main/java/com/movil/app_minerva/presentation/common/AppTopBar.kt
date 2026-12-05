package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.movil.app_minerva.presentation.navigation.RutasNav
import com.movil.app_minerva.ui.theme.BorderSubtle
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OverlineTextStyle

/**
 * Barra superior común. En pantallas raíz muestra la marca + notificaciones + perfil;
 * en pantallas de flujo muestra flecha atrás + título + perfil.
 */
@Composable
fun AppTopBar(navController: NavHostController, onPerfil: () -> Unit) {
    val ruta = navController.currentBackStackEntryAsState().value?.destination?.route
    val titulo = RutasNav.getTitulo(ruta)
    val esRaiz = ruta in RutasNav.raiz

    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (esRaiz) {
                    Spacer(Modifier.width(8.dp))
                    MarvisurLogo(mostrarTexto = false, tamanoIcono = 36.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("EXPRESO MARVISUR", style = OverlineTextStyle, color = MarvisurPrimary)
                        Text(titulo, style = MaterialTheme.typography.titleLarge, color = Charcoal, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (ruta != RutasNav.ASESOR) {
                        IconButton(onClick = { }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notificaciones", tint = Charcoal)
                        }
                    }
                } else {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Charcoal)
                    }
                    MarvisurLogo(mostrarTexto = false, tamanoIcono = 30.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        if (ruta == RutasNav.MAPA) titulo.uppercase() else titulo,
                        style = MaterialTheme.typography.titleLarge,
                        color = Charcoal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.width(4.dp))
                FilledIconButton(
                    onClick = onPerfil,
                    shape = MaterialTheme.shapes.large,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MarvisurPrimary, contentColor = Color.White)
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Perfil", modifier = Modifier.size(22.dp))
                }
            }
            HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
        }
    }
}
