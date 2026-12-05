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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.ui.theme.BorderSubtle
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OverlineTextStyle

/** Punto de una ruta (origen o destino) para [RutaResumen]. */
data class PuntoRuta(val etiqueta: String, val titulo: String, val detalle: String? = null, val extra: String? = null)

/**
 * Resumen vertical de ruta Origen ➔ Destino con espina roja (pre-registro, recepción, rutas).
 */
@Composable
fun RutaResumen(origen: PuntoRuta, destino: PuntoRuta, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(
            modifier = Modifier.width(20.dp).fillMaxHeight().padding(top = 4.dp, bottom = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(12.dp).background(MarvisurPrimary, CircleShape))
            Box(Modifier.width(2.dp).weight(1f).background(MarvisurPrimary.copy(alpha = 0.35f)))
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            PuntoRutaTexto(origen)
            PuntoRutaTexto(destino)
        }
    }
}

@Composable
private fun PuntoRutaTexto(punto: PuntoRuta) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(punto.etiqueta.uppercase(), style = OverlineTextStyle, color = MarvisurPrimary, modifier = Modifier.weight(1f))
            if (punto.extra != null) Text(punto.extra, style = MaterialTheme.typography.labelSmall, color = MarvisurPrimary)
        }
        Text(punto.titulo, style = MaterialTheme.typography.titleMedium, color = Charcoal)
        if (punto.detalle != null) Text(punto.detalle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
    }
}

/** Ruta horizontal compacta: ORIGEN  ➔  DESTINO (tarjetas de seguimiento y validación). */
@Composable
fun RutaHorizontal(
    origen: String,
    destino: String,
    modifier: Modifier = Modifier,
    centro: @Composable () -> Unit = {
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MarvisurPrimary)
    }
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text("ORIGEN", style = OverlineTextStyle, color = OnSurfaceVariant)
            Text(origen, style = MaterialTheme.typography.titleMedium, color = Charcoal, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box(Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.Center) { centro() }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text("DESTINO", style = OverlineTextStyle, color = OnSurfaceVariant)
            Text(destino, style = MaterialTheme.typography.titleMedium, color = Charcoal, maxLines = 1,
                overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End)
        }
    }
}

/** Círculo con inicial para origen/destino ("L", "A"). */
@Composable
fun InicialCirculo(letra: String, oscuro: Boolean = false) {
    Box(
        Modifier
            .size(30.dp)
            .background(if (oscuro) Charcoal else MarvisurPrimary, CircleShape)
            .border(2.dp, BorderSubtle, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(letra, color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.labelLarge)
    }
}
