package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh

/** Barra de progreso lineal roja (progreso de ruta, itinerario). */
@Composable
fun BarraProgreso(
    progreso: Float,
    modifier: Modifier = Modifier,
    alto: Dp = 8.dp,
    color: Color = MarvisurPrimary,
    pista: Color = SurfaceContainerHigh
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(alto)
            .background(pista, RoundedCornerShape(50))
    ) {
        Box(
            Modifier
                .fillMaxWidth(progreso.coerceIn(0f, 1f))
                .height(alto)
                .background(color, RoundedCornerShape(50))
        )
    }
}

/** Encabezado del asistente de pre-registro: "Paso 1 de 3" + segmentos + etiquetas. */
@Composable
fun StepProgress(
    pasoActual: Int,
    etiquetas: List<String>,
    titulo: String,
    modifier: Modifier = Modifier,
    estado: String? = null
) {
    SectionCard(modifier = modifier, espaciado = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(24.dp).background(MarvisurPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("$pasoActual", color = Color.White, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                "Paso $pasoActual de ${etiquetas.size}: $titulo",
                style = MaterialTheme.typography.titleSmall,
                color = Charcoal,
                modifier = Modifier.weight(1f)
            )
            if (estado != null) {
                Text(estado, style = MaterialTheme.typography.labelSmall, color = MarvisurPrimary, fontWeight = FontWeight.Bold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            etiquetas.indices.forEach { i ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(5.dp)
                        .background(if (i < pasoActual) MarvisurPrimary else SurfaceContainerHigh, RoundedCornerShape(50))
                )
            }
        }
        Row(Modifier.fillMaxWidth()) {
            etiquetas.forEachIndexed { i, etiqueta ->
                Column(Modifier.weight(1f)) {
                    Text(
                        "${i + 1}. $etiqueta",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (i + 1 == pasoActual) MarvisurPrimary else OnSurfaceVariant
                    )
                }
            }
        }
    }
}
