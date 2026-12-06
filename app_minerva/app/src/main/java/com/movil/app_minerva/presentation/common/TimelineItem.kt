package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.domain.model.EstadoEvento
import com.movil.app_minerva.domain.model.EventoSeguimiento
import com.movil.app_minerva.ui.theme.BorderSubtle
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer
import com.movil.app_minerva.ui.theme.MarvisurPrimaryFixed
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SuccessEmerald
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

/**
 * Hito de la línea de tiempo de tránsito: nodo esmeralda (completado), rojo (actual) o
 * anillo gris (pendiente) con espina continua de 2dp.
 */
@Composable
fun TimelineItem(
    evento: EventoSeguimiento,
    esUltimo: Boolean,
    modifier: Modifier = Modifier,
    accion: (@Composable () -> Unit)? = null
) {
    val pendiente = evento.estado == EstadoEvento.PENDIENTE
    Row(modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(Modifier.width(32.dp).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            NodoTimeline(evento.estado)
            if (!esUltimo) Box(Modifier.width(2.dp).weight(1f).background(BorderSubtle))
        }
        Spacer(Modifier.width(12.dp))
        Column(
            Modifier.weight(1f).padding(bottom = if (esUltimo) 0.dp else 20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    evento.titulo,
                    style = if (evento.estado == EstadoEvento.ACTUAL) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = when (evento.estado) {
                        EstadoEvento.ACTUAL -> MarvisurPrimary
                        EstadoEvento.PENDIENTE -> OnSurfaceVariant.copy(alpha = 0.6f)
                        else -> Charcoal
                    },
                    modifier = Modifier.weight(1f)
                )
                if (evento.estado == EstadoEvento.ACTUAL && evento.fecha == "EN VIVO") {
                    MetaBadge("EN VIVO", estilo = EstiloBadge.SUAVE, forma = MaterialTheme.shapes.extraSmall)
                } else {
                    Text(evento.fecha, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
            }
            Text(
                evento.detalle,
                style = MaterialTheme.typography.bodySmall,
                color = if (pendiente) OnSurfaceVariant.copy(alpha = 0.6f) else OnSurfaceVariant
            )
            if (evento.nota != null && evento.estado != EstadoEvento.PENDIENTE && accion == null) {
                Row(
                    Modifier.fillMaxWidth().background(SurfaceContainerLow, MaterialTheme.shapes.small).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Scale, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(evento.nota, style = MaterialTheme.typography.bodySmall, color = MarvisurPrimary)
                }
            }
            accion?.invoke()
        }
    }
}

@Composable
private fun NodoTimeline(estado: EstadoEvento) {
    when (estado) {
        EstadoEvento.COMPLETADO -> Box(
            Modifier.size(28.dp).background(SuccessEmerald, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }

        EstadoEvento.ACTUAL -> Box(
            Modifier.size(32.dp).background(MarvisurPrimaryFixed, CircleShape).padding(3.dp)
                .background(MarvisurPrimaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp)) }

        EstadoEvento.PENDIENTE -> Box(
            Modifier.size(24.dp).background(SurfaceContainerLow, CircleShape).border(2.dp, BorderSubtle, CircleShape)
        )
    }
}
