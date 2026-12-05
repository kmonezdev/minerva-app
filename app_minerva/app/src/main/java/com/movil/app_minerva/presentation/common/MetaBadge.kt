package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.domain.model.EstadoEnvio
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurBurgundy
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer
import com.movil.app_minerva.ui.theme.MarvisurPrimaryFixed
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SuccessContainer
import com.movil.app_minerva.ui.theme.SuccessEmerald
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh
import com.movil.app_minerva.ui.theme.WarningAmber
import com.movil.app_minerva.ui.theme.WarningContainer

enum class EstiloBadge(val fondo: Color, val contenido: Color) {
    PRIMARIO(MarvisurPrimaryContainer, Color.White),
    SUAVE(MarvisurPrimaryFixed, MarvisurBurgundy),
    NEUTRO(SurfaceContainerHigh, OnSurfaceVariant),
    OSCURO(Charcoal, Color.White),
    EXITO(SuccessContainer, SuccessEmerald),
    ALERTA(WarningContainer, WarningAmber),
    TEXTO(Color.Transparent, MarvisurPrimary)
}

/**
 * Badge tipo píldora para estados en vivo ("En tránsito"), etiquetas ("Recomendado")
 * y metadatos ("Lima Prov.").
 */
@Composable
fun MetaBadge(
    texto: String,
    modifier: Modifier = Modifier,
    estilo: EstiloBadge = EstiloBadge.NEUTRO,
    icono: ImageVector? = null,
    conPunto: Boolean = false,
    colorPunto: Color = MarvisurPrimary,
    forma: Shape = RoundedCornerShape(50)
) {
    Row(
        modifier = modifier
            .background(estilo.fondo, forma)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (conPunto) {
            Box(Modifier.size(7.dp).background(colorPunto, CircleShape))
            Spacer(Modifier.width(6.dp))
        }
        if (icono != null) {
            Icon(icono, contentDescription = null, tint = estilo.contenido, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(texto, color = estilo.contenido, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

fun EstadoEnvio.estiloBadge(): EstiloBadge = when (this) {
    EstadoEnvio.PRE_REGISTRADO -> EstiloBadge.SUAVE
    EstadoEnvio.RECEPCIONADO -> EstiloBadge.NEUTRO
    EstadoEnvio.EN_TRANSITO -> EstiloBadge.SUAVE
    EstadoEnvio.LISTO_RECOJO -> EstiloBadge.PRIMARIO
    EstadoEnvio.ENTREGADO -> EstiloBadge.EXITO
}
