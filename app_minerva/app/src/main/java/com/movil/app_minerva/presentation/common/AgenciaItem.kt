package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.ui.theme.BorderSubtle
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

/** Fila seleccionable de agencia (dirección + horario + etiqueta opcional). */
@Composable
fun AgenciaItem(
    agencia: Agencia,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    mostrarSeleccion: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(if (seleccionada) Color(0xFFFFF1EE) else SurfaceContainerLow)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (mostrarSeleccion) {
            if (seleccionada) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Seleccionada", tint = MarvisurPrimary, modifier = Modifier.size(22.dp))
            } else {
                Box(Modifier.size(22.dp).padding(2.dp).border(1.5.dp, BorderSubtle, CircleShape).background(Color.White, CircleShape))
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(agencia.nombre, style = MaterialTheme.typography.titleMedium, color = Charcoal, modifier = Modifier.weight(1f))
                if (agencia.etiqueta != null) {
                    MetaBadge(
                        agencia.etiqueta,
                        estilo = if (seleccionada) EstiloBadge.PRIMARIO else EstiloBadge.NEUTRO,
                        forma = MaterialTheme.shapes.extraSmall
                    )
                }
            }
            Text(agencia.direccion, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(agencia.horario, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
        }
    }
}
