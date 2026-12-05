package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryFixed
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh

data class CaracteristicaServicio(val icono: ImageVector, val texto: String)

/** Tarjeta de servicio del menú principal del cliente (Pre-registro, Cotizador, Seguimiento). */
@Composable
fun ServicioItem(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    iconoSecundario: ImageVector,
    caracteristicas: List<CaracteristicaServicio>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destacado: Boolean = false,
    encabezado: (@Composable () -> Unit)? = null
) {
    SectionCard(modifier = modifier, onClick = onClick, espaciado = 10.dp) {
        encabezado?.invoke()
        Row(verticalAlignment = Alignment.Top) {
            Box {
                IconoCaja(
                    icono,
                    fondo = if (destacado) MarvisurPrimaryFixed else SurfaceContainerHigh,
                    tint = MarvisurPrimary,
                    tamano = 64.dp
                )
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = 6.dp, y = 6.dp).size(26.dp)
                        .background(Color.White, MaterialTheme.shapes.small),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(iconoSecundario, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(titulo, style = MaterialTheme.typography.titleLarge, color = Charcoal, modifier = Modifier.weight(1f))
                    Box(
                        Modifier.size(36.dp).background(SurfaceContainerHigh, MaterialTheme.shapes.medium),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Charcoal, modifier = Modifier.size(20.dp))
                    }
                }
                Text(descripcion, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 4.dp)) {
                    caracteristicas.forEach { c ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(c.icono, contentDescription = null, tint = Charcoal, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(c.texto, style = MaterialTheme.typography.labelSmall, color = Charcoal)
                        }
                    }
                }
            }
        }
    }
}
