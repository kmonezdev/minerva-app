package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.ui.theme.BorderSubtle
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryFixed
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

/** Tarjeta de módulo (Layer 1): fondo blanco, borde 1dp y radio 8dp. */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    fondo: Color = Color.White,
    borde: Color = BorderSubtle,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    espaciado: Dp = 12.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colores = CardDefaults.cardColors(containerColor = fondo)
    val inner: @Composable ColumnScope.() -> Unit = {
        Column(
            modifier = Modifier.fillMaxWidth().padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(espaciado),
            content = content
        )
    }
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
            colors = colores, border = BorderStroke(1.dp, borde), content = inner)
    } else {
        Card(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
            colors = colores, border = BorderStroke(1.dp, borde), content = inner)
    }
}

/** Contenedor tonal gris para agrupar datos dentro de una tarjeta. */
@Composable
fun TonalBox(
    modifier: Modifier = Modifier,
    fondo: Color = SurfaceContainerLow,
    padding: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(fondo, MaterialTheme.shapes.small)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = content
    )
}

/** Ícono dentro de un cuadrado de color (cabeceras de sección y tarjetas de servicio). */
@Composable
fun IconoCaja(
    icono: ImageVector,
    modifier: Modifier = Modifier,
    fondo: Color = MarvisurPrimaryFixed,
    tint: Color = MarvisurPrimary,
    tamano: Dp = 40.dp
) {
    Box(
        modifier = modifier.size(tamano).background(fondo, MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = tint, modifier = Modifier.size(tamano * 0.55f))
    }
}

/** Cabecera de sección: ícono + título + subtítulo + acción opcional a la derecha. */
@Composable
fun SectionHeader(
    titulo: String,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    subtitulo: String? = null,
    colorSubtitulo: Color = OnSurfaceVariant,
    iconoFondo: Color = MarvisurPrimaryFixed,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (icono != null) {
            IconoCaja(icono, fondo = iconoFondo)
            Box(Modifier.size(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, color = Charcoal)
            if (subtitulo != null) {
                Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = colorSubtitulo)
            }
        }
        trailing?.invoke()
    }
}
