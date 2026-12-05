package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SurfaceContainer

enum class EstiloSegmento {
    /** Seleccionado en rojo sólido (Cliente / Asesor en login). */
    RELLENO,
    /** Seleccionado en blanco con texto rojo (DNI / RUC, pestañas). */
    ELEVADO
}

data class OpcionSegmento<T>(val valor: T, val etiqueta: String, val icono: ImageVector? = null)

/** Control segmentado usado para tipo de usuario, tipo de documento y pestañas. */
@Composable
fun <T> SegmentedSelector(
    opciones: List<OpcionSegmento<T>>,
    seleccionado: T,
    onSeleccion: (T) -> Unit,
    modifier: Modifier = Modifier,
    estilo: EstiloSegmento = EstiloSegmento.ELEVADO
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(SurfaceContainer)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        opciones.forEach { opcion ->
            val activo = opcion.valor == seleccionado
            val (fondo, contenido) = when {
                activo && estilo == EstiloSegmento.RELLENO -> MarvisurPrimary to Color.White
                activo -> Color.White to MarvisurPrimary
                else -> Color.Transparent to OnSurfaceVariant
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .then(if (activo) Modifier.shadow(1.dp, RoundedCornerShape(6.dp)) else Modifier)
                    .clip(RoundedCornerShape(6.dp))
                    .background(fondo)
                    .clickable { onSeleccion(opcion.valor) }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (opcion.icono != null) {
                    Icon(opcion.icono, contentDescription = null, tint = contenido, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    opcion.etiqueta,
                    color = contenido,
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
