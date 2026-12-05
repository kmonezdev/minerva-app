package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CurrencyTextStyle
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

/** Fila etiqueta / valor (desglose de tarifa, datos de operación). */
@Composable
fun DatosItem(
    etiqueta: String,
    valor: String,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    estiloValor: TextStyle = MaterialTheme.typography.titleSmall,
    colorValor: Color = Charcoal
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (icono != null) {
            Icon(icono, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(valor, style = estiloValor, color = colorValor, textAlign = TextAlign.End)
    }
}

/** Mosaico de dato (Peso Verificado, Flete Cobrado, Carga & Peso...). */
@Composable
fun DatoTile(
    etiqueta: String,
    valor: String,
    modifier: Modifier = Modifier,
    detalle: String? = null,
    icono: ImageVector? = null,
    colorValor: Color = Charcoal,
    fondo: Color = SurfaceContainerLow,
    estiloValor: TextStyle = CurrencyTextStyle
) {
    Column(
        modifier = modifier.background(fondo, MaterialTheme.shapes.small).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icono != null) {
                Icon(icono, contentDescription = null, tint = Charcoal, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
        }
        Text(valor, style = estiloValor, color = colorValor)
        if (detalle != null) Text(detalle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
    }
}

/** Mosaico de indicador del panel del asesor (48 envíos recepcionados, 12 pendientes...). */
@Composable
fun StatTile(
    icono: ImageVector,
    valor: String,
    etiqueta: String,
    modifier: Modifier = Modifier,
    badge: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier.background(SurfaceContainerLow, MaterialTheme.shapes.medium).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoCaja(icono, fondo = Color(0xFFE5E2E1), tint = OnSurfaceVariant, tamano = 36.dp)
            Spacer(Modifier.weight(1f))
            badge?.invoke()
        }
        Text(valor, style = MaterialTheme.typography.headlineMedium, color = Charcoal)
        Text(etiqueta, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
    }
}
