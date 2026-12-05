package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.Error
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

/** Etiqueta de campo con asterisco de obligatorio y una ayuda opcional a la derecha. */
@Composable
fun CampoEtiqueta(
    texto: String,
    modifier: Modifier = Modifier,
    requerido: Boolean = false,
    ayuda: String? = null,
    colorAyuda: Color = OnSurfaceVariant,
    error: Boolean = false
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            buildAnnotatedString {
                append(texto)
                if (requerido) withStyle(SpanStyle(color = MarvisurPrimary)) { append(" *") }
            },
            style = MaterialTheme.typography.titleSmall,
            color = if (error) Error else Charcoal,
            modifier = Modifier.weight(1f)
        )
        if (ayuda != null) {
            Text(ayuda, style = MaterialTheme.typography.labelSmall, color = colorAyuda)
        }
    }
}

/**
 * Campo de texto Marvisur: fondo gris tonal, radio 4dp, borde rojo en error y mensaje
 * de validación debajo.
 */
@Composable
fun MarvisurTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    requerido: Boolean = false,
    ayuda: String? = null,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    sufijo: String? = null,
    errorText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true,
    minLines: Int = 1,
    readOnly: Boolean = false,
    fondo: Color = SurfaceContainerLow,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge
) {
    val isError = errorText != null
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) CampoEtiqueta(label, requerido = requerido, ayuda = ayuda, error = isError)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, style = textStyle, color = OnSurfaceVariant.copy(alpha = 0.55f)) },
            leadingIcon = leadingContent ?: leadingIcon?.let {
                { Icon(it, contentDescription = null, tint = if (isError) Error else OnSurfaceVariant) }
            },
            trailingIcon = when {
                trailingContent != null -> trailingContent
                isError -> { { Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Error) } }
                sufijo != null -> { { Text(sufijo, style = MaterialTheme.typography.labelLarge, color = OnSurfaceVariant) } }
                else -> null
            },
            isError = isError,
            singleLine = singleLine,
            minLines = minLines,
            readOnly = readOnly,
            textStyle = textStyle,
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = MaterialTheme.shapes.small,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = fondo,
                errorContainerColor = Color.White,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = Charcoal,
                errorBorderColor = Error
            )
        )
        if (errorText != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = Error, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(errorText, style = MaterialTheme.typography.labelMedium, color = Error)
            }
        }
    }
}
