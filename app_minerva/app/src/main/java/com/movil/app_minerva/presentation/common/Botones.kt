package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.Dimens
import com.movil.app_minerva.ui.theme.MarvisurBurgundy
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh

/** Botón primario operacional: rojo sólido, 52dp de alto, radio 4dp. */
@Composable
fun PrimaryButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    iconoFinal: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    color: Color = MarvisurPrimary
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.fillMaxWidth().height(Dimens.buttonHeight),
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White,
            disabledContainerColor = color.copy(alpha = 0.4f),
            disabledContentColor = Color.White
        )
    ) {
        if (loading) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
        } else {
            BotonContenido(texto, icono, iconoFinal)
        }
    }
}

/** Botón secundario: fondo blanco con borde carbón. */
@Composable
fun SecondaryButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(Dimens.buttonHeight),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.5.dp, Charcoal),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Charcoal)
    ) {
        BotonContenido(texto, icono, null)
    }
}

/** Botón tonal gris (acciones como "Confirmar ruta", "Buscar", "Compartir"). */
@Composable
fun TonalButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    enabled: Boolean = true,
    contentColor: Color = Charcoal
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(Dimens.buttonHeight),
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHigh, contentColor = contentColor)
    ) {
        BotonContenido(texto, icono, null)
    }
}

/** Acción de texto en rojo (enlaces, "Nueva validación"). */
@Composable
fun TextActionButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    color: Color = MarvisurBurgundy
) {
    TextButton(onClick = onClick, modifier = modifier.height(Dimens.touchTarget)) {
        if (icono != null) {
            Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(texto, color = color, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun BotonContenido(texto: String, icono: ImageVector?, iconoFinal: ImageVector?) {
    if (icono != null) {
        Icon(icono, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
    }
    Text(texto, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    if (iconoFinal != null) {
        Spacer(Modifier.width(10.dp))
        Icon(iconoFinal, contentDescription = null, modifier = Modifier.size(20.dp))
    }
}
