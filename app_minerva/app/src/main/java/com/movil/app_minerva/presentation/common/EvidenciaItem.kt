package com.movil.app_minerva.presentation.common

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.domain.model.Evidencia
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SuccessEmerald
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh

/**
 * Miniatura de foto de carga. Los diseños usan fotografías reales; aquí se muestra un
 * marcador visual con la etiqueta de la toma.
 */
@Composable
fun FotoPlaceholder(
    etiqueta: String,
    modifier: Modifier = Modifier,
    icono: ImageVector = Icons.Default.Inventory2,
    alto: Dp = 88.dp
) {
    Box(
        modifier
            .size(width = alto * 1.15f, height = alto)
            .clip(MaterialTheme.shapes.small)
            .background(Brush.linearGradient(listOf(Color(0xFFC9A27E), Color(0xFF8C6B4F))))
    ) {
        Icon(icono, contentDescription = null, tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.align(Alignment.Center).size(alto * 0.4f))
        Row(
            Modifier.align(Alignment.BottomStart).padding(6.dp)
                .background(Color.Black.copy(alpha = 0.6f), MaterialTheme.shapes.extraSmall)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Image, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
            Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
    }
}

/** Archivo adjunto de evidencia con su validación y botón eliminar. */
@Composable
fun EvidenciaItem(
    evidencia: Evidencia,
    indice: Int,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier,
    /** Carga la miniatura real (JPEG); null mientras no haya archivo. */
    miniatura: (suspend () -> ByteArray?)? = null
) {
    val imagen by produceState<ImageBitmap?>(null, evidencia.id, evidencia.urlDescarga) {
        value = miniatura?.invoke()?.let { bytes ->
            withContext(Dispatchers.Default) { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }
        }
    }
    SectionCard(modifier = modifier, contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            val etiqueta = if (evidencia.esVideo) "VIDEO $indice" else "FOTO $indice"
            val actual = imagen
            if (actual != null) {
                Box(Modifier.size(width = 104.dp, height = 90.dp).clip(MaterialTheme.shapes.small)) {
                    Image(actual, contentDescription = evidencia.nombreArchivo, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    Row(
                        Modifier.align(Alignment.BottomStart).padding(6.dp)
                            .background(Color.Black.copy(alpha = 0.6f), MaterialTheme.shapes.extraSmall)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(if (evidencia.esVideo) Icons.Default.Videocam else Icons.Default.Image, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            } else {
                FotoPlaceholder(
                    etiqueta,
                    icono = if (evidencia.esVideo) Icons.Default.Videocam else Icons.Default.Inventory2,
                    alto = 90.dp
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(evidencia.nombreArchivo, style = MaterialTheme.typography.bodyMedium, color = Charcoal)
                Text("${evidencia.tamanoMb.formato(1)} MB • ${evidencia.descripcion}",
                    style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                val pendiente = evidencia.uriLocal != null
                val colorEstado = if (pendiente) OnSurfaceVariant else SuccessEmerald
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Icon(if (pendiente) Icons.Default.Schedule else Icons.Default.CheckCircleOutline, contentDescription = null,
                        tint = colorEstado, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (pendiente) "Pendiente de subir" else evidencia.validacion, style = MaterialTheme.typography.labelMedium, color = colorEstado)
                }
            }
            IconButton(
                onClick = onEliminar,
                colors = IconButtonDefaults.iconButtonColors(containerColor = SurfaceContainerHigh)
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar ${evidencia.nombreArchivo}", tint = Charcoal)
            }
        }
    }
}
