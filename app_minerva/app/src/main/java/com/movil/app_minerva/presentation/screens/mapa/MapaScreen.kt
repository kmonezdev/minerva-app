package com.movil.app_minerva.presentation.screens.mapa

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.Rastreo
import com.movil.app_minerva.presentation.common.BarraProgreso
import com.movil.app_minerva.presentation.common.ErrorScreen
import com.movil.app_minerva.presentation.common.IconoCaja
import com.movil.app_minerva.presentation.common.LoadingScreen
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.TextActionButton
import com.movil.app_minerva.presentation.common.TonalBox
import com.movil.app_minerva.presentation.common.TrackingCodePill
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.CurrencyTextStyle
import com.movil.app_minerva.ui.theme.MapBackground
import com.movil.app_minerva.ui.theme.MapGrid
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OverlineTextStyle
import com.movil.app_minerva.ui.theme.SuccessEmerald
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

@Composable
fun MapaScreen(onHojaRuta: (String) -> Unit, viewModel: MapaViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val envio = uiState.envio

    when {
        uiState.isLoading -> LoadingScreen("Conectando con GPS satelital...")
        uiState.error != null -> ErrorScreen(uiState.error!!, onReintentar = viewModel::actualizar)
        envio != null -> {
            val rastreo = envio.rastreo
            if (rastreo == null) {
                ErrorScreen("La guía ${envio.guia} no tiene una unidad en ruta (${envio.estado.etiqueta}).", onReintentar = viewModel::actualizar)
            } else {
                MapaContenido(envio, rastreo, uiState.zoom, viewModel, onHojaRuta)
            }
        }
    }
}

@Composable
private fun MapaContenido(envio: Envio, rastreo: Rastreo, zoom: Float, viewModel: MapaViewModel, onHojaRuta: (String) -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(520.dp).background(MapBackground)) {
            MapaRuta(rastreo, zoom, Modifier.fillMaxSize())

            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.55f), MaterialTheme.shapes.medium)
                        .padding(start = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(10.dp).background(MarvisurPrimaryContainer, CircleShape))
                    Spacer(Modifier.width(8.dp))
                    if (rastreo.satelites > 0) {
                        Text("GPS SATELITAL ACTIVO • ", style = OverlineTextStyle, color = Color.White)
                        Text("EN VIVO", style = OverlineTextStyle, color = Color(0xFFFFB4A9), modifier = Modifier.weight(1f))
                    } else {
                        Text("UNIDAD EN RUTA • SIN GPS", style = OverlineTextStyle, color = Color.White, modifier = Modifier.weight(1f))
                    }
                    IconButton(onClick = viewModel::actualizar) {
                        Icon(Icons.Default.Sync, contentDescription = "Actualizar", tint = Color.White)
                    }
                }
                Column(Modifier.fillMaxWidth().background(Color.White, MaterialTheme.shapes.medium).padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("GUÍA DE\nREMISIÓN", style = OverlineTextStyle, color = OnSurfaceVariant)
                        Spacer(Modifier.width(8.dp))
                        TrackingCodePill(envio.guia, colorTexto = MarvisurPrimary, fondo = Color.White, modifier = Modifier.weight(1f),
                            onCopiado = { viewModel.avisar("Guía $it copiada") })
                        if (rastreo.satelites > 0) MetaBadge("${rastreo.velocidadKmh} km/h", icono = Icons.Default.Speed)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${envio.origen.ciudad} (${envio.origen.nombre.removePrefix("Agencia ")})", style = MaterialTheme.typography.bodyMedium, color = Charcoal)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MarvisurPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp).size(16.dp))
                        Text(envio.destino.ciudad, style = MaterialTheme.typography.bodyMedium, color = Charcoal)
                    }
                }
            }

            Column(
                Modifier.align(Alignment.CenterEnd).padding(end = 12.dp, top = 120.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BotonMapa(Icons.Default.Add, "Acercar", onClick = viewModel::zoomIn)
                BotonMapa(Icons.Default.Remove, "Alejar", onClick = viewModel::zoomOut)
                BotonMapa(Icons.Default.MyLocation, "Centrar", destacado = true, onClick = viewModel::centrar)
                BotonMapa(Icons.Default.Layers, "Capas", onClick = { viewModel.avisar("Capa satelital activada") })
            }

            Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (rastreo.satelites > 0) {
                    Row {
                        Metrica("VELOCIDAD", "${rastreo.velocidadKmh}", "km/h", if (rastreo.velocidadKmh > 0) "En movimiento" else "Detenido", Modifier.weight(1f))
                        Metrica("RESTANTE", "${rastreo.kmRestantes}", "km", envio.corredor, Modifier.weight(1f))
                        Metrica("ESTIMADA", rastreo.horaEstimada, "hrs", "En horario", Modifier.weight(1f), MarvisurPrimaryContainer, SuccessEmerald)
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        if (rastreo.temperatura.isNotBlank()) Telemetria(Icons.Default.Thermostat, "Furgón: ${rastreo.temperatura}")
                        Telemetria(Icons.Default.Lock, "Sellos CCO Intactos", SuccessEmerald)
                        Telemetria(Icons.Default.SatelliteAlt, "${rastreo.satelites} Satélites")
                    }
                } else {
                    // Sin telemetría GPS integrada: solo se conoce la unidad y el avance por etapas.
                    Row(
                        Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.6f), MaterialTheme.shapes.medium).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.SatelliteAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Unidad ${rastreo.unidad} en ruta • Posición GPS no disponible (telemetría no integrada). Llegada estimada: ${envio.llegadaEstimada}",
                            style = MaterialTheme.typography.bodySmall, color = Color.White
                        )
                    }
                }
            }
        }

        // Hoja inferior
        Column(
            Modifier.fillMaxWidth().offset(y = (-16).dp)
                .background(Color.White, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).width(40.dp).height(4.dp).background(SurfaceContainerHigh, RoundedCornerShape(50)))

            TonalBox(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoCaja(Icons.Default.Person, fondo = SurfaceContainerHigh, tint = MarvisurPrimary, tamano = 52.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(rastreo.conductor, style = MaterialTheme.typography.titleMedium, color = Charcoal)
                            Spacer(Modifier.width(6.dp))
                            if (rastreo.licencia.isNotBlank()) MetaBadge(rastreo.licencia, forma = MaterialTheme.shapes.extraSmall)
                        }
                        Text(listOf(rastreo.vehiculo, "Placa ${rastreo.placa} (${rastreo.unidad})").filter { it.isNotBlank() }.joinToString(" • "), style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Shield, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Monitoreo CCO Central Lima 24/7", style = MaterialTheme.typography.labelSmall, color = MarvisurPrimary)
                        }
                    }
                    FilledIconButton(
                        onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${rastreo.telefonoConductor}"))) },
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = SurfaceContainerHigh, contentColor = Charcoal)
                    ) { Icon(Icons.Default.Call, contentDescription = "Llamar") }
                }
            }

            TonalBox(padding = 12.dp) {
                Row {
                    Text("ITINERARIO DE RUTA", style = OverlineTextStyle, color = OnSurfaceVariant, modifier = Modifier.weight(1f))
                    Text("Progreso: ${(rastreo.progreso * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MarvisurPrimary)
                }
                BarraProgreso(rastreo.progreso)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(rastreo.ubicacionActual, style = MaterialTheme.typography.bodySmall, color = Charcoal, modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Charcoal, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(16.dp))
                    Text("${envio.destino.ciudad} Destino", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
            }

            PrimaryButton(
                "Llamar a Central de Monitoreo CCO",
                icono = Icons.Default.HeadsetMic,
                color = MarvisurPrimaryContainer,
                onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:017125555"))) }
            )
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TextActionButton("Compartir Ubicación en Tiempo Real", icono = Icons.Default.ShareLocation, color = Charcoal, onClick = {
                    val texto = "Unidad ${rastreo.unidad} con mi envío ${envio.guia}: ${rastreo.ubicacionActual}, " +
                        "${rastreo.kmRestantes} km a ${envio.destino.ciudad}. Llegada ${rastreo.horaEstimada} hrs."
                    context.startActivity(Intent.createChooser(
                        Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texto), "Compartir ubicación"))
                })
            }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TextActionButton("Ver Hoja de Ruta y Línea de Tiempo Completa", icono = Icons.AutoMirrored.Filled.FormatListBulleted,
                    color = OnSurfaceVariant, onClick = { onHojaRuta(envio.guia) })
            }
            Row(
                Modifier.fillMaxWidth().background(SurfaceContainerLow, MaterialTheme.shapes.small).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Shield, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Carga asegurada • Póliza flotante Nº 34091-PE", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
        }
    }
}

/** Mapa estilizado: retícula, trazo de la ruta, puntos de control y la unidad en tránsito. */
@Composable
private fun MapaRuta(rastreo: Rastreo, zoom: Float, modifier: Modifier) {
    BoxWithConstraints(modifier.scale(zoom)) {
        val densidad = LocalDensity.current
        val ancho = with(densidad) { maxWidth.toPx() }
        val alto = with(densidad) { maxHeight.toPx() }
        val inicio = Offset(ancho * 0.30f, alto * 0.12f)
        val control = Offset(ancho * 0.26f, alto * 0.55f)
        val fin = Offset(ancho * 0.80f, alto * 0.80f)
        val t = rastreo.progreso.coerceIn(0f, 1f)
        val unidad = bezier(inicio, control, fin, t)

        Canvas(Modifier.fillMaxSize()) {
            val paso = 48.dp.toPx()
            var x = 0f
            while (x < size.width) { drawLine(MapGrid, Offset(x, 0f), Offset(x, size.height), 1f); x += paso }
            var y = 0f
            while (y < size.height) { drawLine(MapGrid, Offset(0f, y), Offset(size.width, y), 1f); y += paso }

            val recorrido = Path().apply {
                moveTo(inicio.x, inicio.y)
                quadraticTo(control.x, control.y, fin.x, fin.y)
            }
            // Trazo pendiente (punteado) y recorrido (sólido)
            drawPath(recorrido, Color.White.copy(alpha = 0.35f), style = Stroke(5.dp.toPx(), cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 14f))))
            val recorridoHecho = Path().apply {
                moveTo(inicio.x, inicio.y)
                val pasos = 40
                for (i in 1..pasos) {
                    val p = bezier(inicio, control, fin, t * i / pasos)
                    lineTo(p.x, p.y)
                }
            }
            drawPath(recorridoHecho, MarvisurPrimaryContainer, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))

            rastreo.puntosControl.forEachIndexed { i, punto ->
                val s = i.toFloat() / (rastreo.puntosControl.size - 1).coerceAtLeast(1)
                val p = bezier(inicio, control, fin, s)
                drawCircle(if (punto.superado) SuccessEmerald else Color.White, radius = 7.dp.toPx(), center = p)
                drawCircle(MapBackground, radius = 3.dp.toPx(), center = p)
            }
        }
        // Unidad en tránsito, anclada a su posición sobre la ruta
        val marcador = 52.dp
        IconoCaja(
            Icons.Default.LocalShipping, fondo = MarvisurPrimaryContainer, tint = Color.White, tamano = marcador,
            modifier = Modifier.offset {
                IntOffset((unidad.x - marcador.toPx() / 2).roundToInt(), (unidad.y - marcador.toPx() / 2).roundToInt())
            }
        )
        Text(
            "● ${rastreo.unidad.uppercase()} • ${rastreo.ubicacionActual.uppercase()}",
            style = CodeTextStyle,
            color = Color.White,
            modifier = Modifier
                .offset {
                    IntOffset(
                        (unidad.x - 170.dp.toPx()).coerceAtLeast(8.dp.toPx()).roundToInt(),
                        (unidad.y - marcador.toPx() / 2 - 36.dp.toPx()).roundToInt()
                    )
                }
                .background(Color.Black.copy(alpha = 0.7f), MaterialTheme.shapes.small)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

private fun bezier(p0: Offset, p1: Offset, p2: Offset, t: Float): Offset {
    val u = 1 - t
    return Offset(
        u * u * p0.x + 2 * u * t * p1.x + t * t * p2.x,
        u * u * p0.y + 2 * u * t * p1.y + t * t * p2.y
    )
}

@Composable
private fun BotonMapa(icono: ImageVector, descripcion: String, destacado: Boolean = false, onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = if (destacado) MarvisurPrimaryContainer else Color.White,
            contentColor = if (destacado) Color.White else Charcoal
        ),
        modifier = Modifier.size(48.dp)
    ) { Icon(icono, contentDescription = descripcion) }
}

@Composable
private fun Metrica(
    etiqueta: String,
    valor: String,
    unidad: String,
    detalle: String,
    modifier: Modifier = Modifier,
    colorValor: Color = Color.White,
    colorDetalle: Color = Color.White.copy(alpha = 0.8f)
) {
    Column(modifier) {
        Text(etiqueta, style = OverlineTextStyle, color = Color.White.copy(alpha = 0.75f))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(valor, style = CurrencyTextStyle.copy(fontSize = MaterialTheme.typography.headlineSmall.fontSize), color = colorValor)
            Text(" $unidad", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
        }
        Text(detalle, style = MaterialTheme.typography.bodySmall, color = colorDetalle)
    }
}

@Composable
private fun Telemetria(icono: ImageVector, texto: String, tint: Color = Color.White) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(texto, style = MaterialTheme.typography.labelSmall, color = Color.White)
    }
}
