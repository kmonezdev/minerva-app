package com.movil.app_minerva.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.EstadoEnvio
import androidx.compose.ui.unit.em
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OverlineTextStyle
import com.movil.app_minerva.ui.theme.SurfaceContainerLow
import com.movil.app_minerva.ui.theme.Tertiary

/** Tarjeta de envío en "Seguimiento de Envíos" con barra de estado lateral. */
@Composable
fun EnvioItem(
    envio: Envio,
    onDetalle: () -> Unit,
    onMapa: () -> Unit,
    onCopiado: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val acento = if (envio.estado == EstadoEnvio.RECEPCIONADO) Tertiary else MarvisurPrimary
    Card(
        onClick = onDetalle,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(4.dp).fillMaxHeight().background(acento))
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TrackingCodePill(
                        envio.guia,
                        icono = iconoEstado(envio.estado),
                        estiloTexto = CodeTextStyle.copy(letterSpacing = 0.02.em),
                        modifier = Modifier.weight(1f),
                        onCopiado = onCopiado
                    )
                    Spacer(Modifier.width(8.dp))
                    when (envio.estado) {
                        EstadoEnvio.EN_TRANSITO -> MetaBadge(envio.estado.etiqueta, estilo = EstiloBadge.NEUTRO, icono = Icons.AutoMirrored.Filled.TrendingUp)
                        EstadoEnvio.LISTO_RECOJO -> MetaBadge(envio.estado.etiqueta, estilo = EstiloBadge.PRIMARIO, icono = Icons.Default.TaskAlt)
                        else -> MetaBadge(envio.estado.etiqueta, estilo = envio.estado.estiloBadge(), icono = Icons.Default.Warehouse)
                    }
                }

                RutaHorizontal(
                    origen = envio.origen.ciudad + " (" + envio.origen.nombre.removePrefix("Agencia ") + ")",
                    destino = envio.destino.ciudad,
                    centro = {
                        if (envio.estado == EstadoEnvio.EN_TRANSITO) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(envio.corredor, style = MaterialTheme.typography.labelSmall, color = MarvisurPrimary)
                                Box(Modifier.size(10.dp).background(MarvisurPrimary, CircleShape))
                                Text("GPS Activo", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                            }
                        } else {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MarvisurPrimary)
                        }
                    }
                )

                when (envio.estado) {
                    EstadoEnvio.EN_TRANSITO -> {
                        TonalBox {
                            FilaIconoTexto(Icons.Default.LocationOn, envio.ubicacionActual, "Último reporte: ${envio.ultimoReporte}")
                            Row(
                                Modifier.fillMaxWidth().background(Color.White, MaterialTheme.shapes.small).padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = Charcoal, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Llegada estimada: ${envio.llegadaEstimada}", style = MaterialTheme.typography.labelMedium,
                                    color = Charcoal, modifier = Modifier.weight(1f))
                                Text("A tiempo", style = MaterialTheme.typography.labelMedium, color = MarvisurPrimary)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${envio.carga.cantidad} ${envio.carga.tipoBulto.etiqueta} (${envio.carga.pesoKg.kg()}) • ${envio.destinatario.nombres.split(" ").first().first()}. ${envio.destinatario.nombres.split(" ").getOrElse(2) { "" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            TextActionButton("Ver mapa y ruta", onClick = onMapa)
                        }
                    }

                    EstadoEnvio.LISTO_RECOJO -> {
                        TonalBox {
                            FilaIconoTexto(Icons.Default.EventAvailable, envio.ubicacionActual, envio.destino.direccion)
                            InfoBanner("Requisito: Presentar DNI original físico para retiro.", tipo = TipoBanner.MARCA, icono = Icons.Default.Badge)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("HORARIO DE ATENCIÓN", style = OverlineTextStyle, color = OnSurfaceVariant)
                                Text(envio.destino.horario, style = MaterialTheme.typography.bodySmall, color = Charcoal)
                            }
                            TonalButton("Ver requisitos", onClick = onDetalle, contentColor = MarvisurPrimary)
                        }
                    }

                    else -> {
                        Row(
                            Modifier.fillMaxWidth().background(SurfaceContainerLow, MaterialTheme.shapes.small)
                                .clickable(onClick = onDetalle).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Inventory2, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(envio.ubicacionActual, style = MaterialTheme.typography.bodySmall, color = Charcoal, modifier = Modifier.weight(1f))
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = OnSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaIconoTexto(icono: androidx.compose.ui.graphics.vector.ImageVector, titulo: String, detalle: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icono, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(titulo, style = MaterialTheme.typography.titleSmall, color = Charcoal, fontWeight = FontWeight.SemiBold)
            Text(detalle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
        }
    }
}

private fun iconoEstado(estado: EstadoEnvio) = when (estado) {
    EstadoEnvio.EN_TRANSITO -> Icons.Default.LocalShipping
    EstadoEnvio.LISTO_RECOJO -> Icons.Default.Store
    else -> Icons.Default.Inventory2
}

