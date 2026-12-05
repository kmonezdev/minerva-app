package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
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
import com.movil.app_minerva.ui.theme.Error
import com.movil.app_minerva.ui.theme.ErrorContainer
import com.movil.app_minerva.ui.theme.MarvisurBurgundy
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OnErrorContainer
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SurfaceContainerLow
import com.movil.app_minerva.ui.theme.WarningAmber
import com.movil.app_minerva.ui.theme.WarningContainer

enum class TipoBanner(val fondo: Color, val acento: Color, val texto: Color, val icono: ImageVector) {
    INFO(SurfaceContainerLow, MarvisurPrimary, OnSurfaceVariant, Icons.Default.Info),
    MARCA(Color(0xFFFFEDEA), MarvisurPrimary, MarvisurBurgundy, Icons.Default.Info),
    ERROR(ErrorContainer, Error, OnErrorContainer, Icons.Default.ErrorOutline),
    ALERTA(WarningContainer, WarningAmber, Charcoal, Icons.Default.WarningAmber)
}

/** Aviso contextual: info, error de validación, nota importante, etc. */
@Composable
fun InfoBanner(
    texto: String,
    modifier: Modifier = Modifier,
    titulo: String? = null,
    tipo: TipoBanner = TipoBanner.INFO,
    icono: ImageVector = tipo.icono,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(tipo.fondo, MaterialTheme.shapes.medium)
            .padding(14.dp),
        verticalAlignment = if (titulo == null) Alignment.CenterVertically else Alignment.Top
    ) {
        Icon(icono, contentDescription = null, tint = tipo.acento, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            if (titulo != null) {
                Text(titulo, style = MaterialTheme.typography.titleMedium, color = if (tipo == TipoBanner.INFO) Charcoal else tipo.acento)
            }
            Text(texto, style = MaterialTheme.typography.bodySmall, color = tipo.texto)
        }
        trailing?.invoke()
    }
}
