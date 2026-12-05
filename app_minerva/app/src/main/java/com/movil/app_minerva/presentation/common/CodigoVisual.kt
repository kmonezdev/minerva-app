package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer
import kotlin.random.Random

/**
 * Representación visual de un código QR (patrones de posición + módulos derivados del
 * contenido). Es determinista: el mismo código siempre dibuja la misma matriz.
 */
@Composable
fun QrCodeView(contenido: String, modifier: Modifier = Modifier, tamano: Dp = 200.dp, conLogo: Boolean = true) {
    val modulos = 25
    val matriz = remember(contenido) {
        val rnd = Random(contenido.hashCode())
        Array(modulos) { BooleanArray(modulos) { rnd.nextFloat() > 0.52f } }
    }
    Box(modifier.size(tamano), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(tamano)) {
            val celda = size.width / modulos
            for (f in 0 until modulos) for (c in 0 until modulos) {
                if (enPatron(f, c, modulos)) continue
                if (matriz[f][c]) drawRect(Charcoal, Offset(c * celda, f * celda), Size(celda, celda))
            }
            patronPosicion(0, 0, celda)
            patronPosicion(0, modulos - 7, celda)
            patronPosicion(modulos - 7, 0, celda)
        }
        if (conLogo) {
            Box(
                Modifier.size(tamano * 0.2f).background(Color.White, MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.size(tamano * 0.17f).background(MarvisurPrimaryContainer, MaterialTheme.shapes.small),
                    contentAlignment = Alignment.Center
                ) {
                    @Suppress("DEPRECATION")
                    Icon(Icons.Default.ShowChart, contentDescription = null, tint = Color.White, modifier = Modifier.size(tamano * 0.12f))
                }
            }
        }
    }
}

private fun enPatron(f: Int, c: Int, n: Int): Boolean =
    (f < 8 && c < 8) || (f < 8 && c >= n - 8) || (f >= n - 8 && c < 8)

private fun DrawScope.patronPosicion(fila: Int, col: Int, celda: Float) {
    val origen = Offset(col * celda, fila * celda)
    drawRect(Charcoal, origen, Size(celda * 7, celda * 7))
    drawRect(Color.White, origen + Offset(celda, celda), Size(celda * 5, celda * 5))
    drawRect(Charcoal, origen + Offset(celda * 2, celda * 2), Size(celda * 3, celda * 3))
}

/** Código de barras (sticker termosensible) con el texto legible debajo. */
@Composable
fun BarcodeView(contenido: String, modifier: Modifier = Modifier, alto: Dp = 64.dp) {
    val barras = remember(contenido) {
        val rnd = Random(contenido.hashCode())
        List(70) { rnd.nextInt(1, 4) }
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.fillMaxWidth().height(alto)) {
            val total = barras.sum().toFloat() + barras.size
            val unidad = size.width / total
            var x = 0f
            barras.forEachIndexed { i, ancho ->
                if (i % 2 == 0) drawRect(Charcoal, Offset(x, 0f), Size(ancho * unidad, size.height))
                x += (ancho + 1) * unidad
            }
        }
        Text("*$contenido*", style = CodeTextStyle, color = Charcoal)
    }
}
