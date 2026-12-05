package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

/** Copia texto al portapapeles y avisa al llamador. */
@Composable
fun rememberCopiar(onCopiado: (String) -> Unit = {}): (String) -> Unit {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    return { texto ->
        clipboard.setText(AnnotatedString(texto))
        onCopiado(texto)
    }
}

/** Píldora de código de guía / tracking con atajo para copiar al portapapeles. */
@Composable
fun TrackingCodePill(
    codigo: String,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    fondo: Color = SurfaceContainerLow,
    estiloTexto: TextStyle = CodeTextStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
    colorTexto: Color = Charcoal,
    onCopiado: (String) -> Unit = {}
) {
    val copiar = rememberCopiar(onCopiado)
    Row(
        modifier = modifier
            .background(fondo, MaterialTheme.shapes.small)
            .padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, tint = Charcoal, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(codigo, style = estiloTexto, color = colorTexto, modifier = Modifier.weight(1f, fill = false))
        IconButton(onClick = { copiar(codigo) }) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copiar $codigo", tint = OnSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}
