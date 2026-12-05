package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer

/** Isotipo + logotipo de Expreso Marvisur. */
@Composable
fun MarvisurLogo(
    modifier: Modifier = Modifier,
    tamanoIcono: Dp = 36.dp,
    mostrarTexto: Boolean = true,
    colorTexto: Color = Charcoal
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(tamanoIcono)
                .background(MarvisurPrimaryContainer, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.LocalShipping,
                contentDescription = "Expreso Marvisur",
                tint = Color.White,
                modifier = Modifier.size(tamanoIcono * 0.6f)
            )
        }
        if (mostrarTexto) {
            Column {
                Text(
                    "EXPRESO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MarvisurPrimaryContainer,
                    letterSpacing = 0.12.em
                )
                Text(
                    "MARVISUR",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    lineHeight = 18.sp,
                    color = colorTexto
                )
            }
        }
    }
}
