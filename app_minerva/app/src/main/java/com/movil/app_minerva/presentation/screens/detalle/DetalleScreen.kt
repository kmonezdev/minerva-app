package com.movil.app_minerva.presentation.screens.detalle

import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.EstadoEnvio
import com.movil.app_minerva.domain.model.EstadoEvento
import com.movil.app_minerva.domain.model.ModalidadPago
import com.movil.app_minerva.presentation.common.BarraProgreso
import com.movil.app_minerva.presentation.common.DatoTile
import com.movil.app_minerva.presentation.common.DatosItem
import com.movil.app_minerva.presentation.common.ErrorScreen
import com.movil.app_minerva.presentation.common.EstiloBadge
import com.movil.app_minerva.presentation.common.IconoCaja
import com.movil.app_minerva.presentation.common.InfoBanner
import com.movil.app_minerva.presentation.common.LoadingScreen
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.OpcionSegmento
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.SecondaryButton
import com.movil.app_minerva.presentation.common.SegmentedSelector
import com.movil.app_minerva.presentation.common.TextActionButton
import com.movil.app_minerva.presentation.common.TimelineItem
import com.movil.app_minerva.presentation.common.TipoBanner
import com.movil.app_minerva.presentation.common.TonalBox
import com.movil.app_minerva.presentation.common.TrackingCodePill
import com.movil.app_minerva.presentation.common.formato
import com.movil.app_minerva.presentation.common.kg
import com.movil.app_minerva.presentation.common.soles
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CurrencyTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OverlineTextStyle
import com.movil.app_minerva.ui.theme.SuccessContainer
import com.movil.app_minerva.ui.theme.SuccessEmerald
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

@Composable
fun DetalleScreen(onVerMapa: (String) -> Unit, viewModel: DetalleViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    when {
        uiState.isLoading -> LoadingScreen("Consultando guía...")
        uiState.error != null -> ErrorScreen(uiState.error!!, onReintentar = viewModel::cargar)
        uiState.envio != null -> {
            val envio = uiState.envio!!
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Guía Remisión\nRemitente", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant, modifier = Modifier.weight(1f))
                    MetaBadge("FÍSICA + ELEC", forma = MaterialTheme.shapes.extraSmall)
                    Spacer(Modifier.width(6.dp))
                    MetaBadge(envio.estado.etiqueta.uppercase(), estilo = EstiloBadge.SUAVE, conPunto = envio.estado == EstadoEnvio.EN_TRANSITO)
                }

                SectionCard(fondo = SurfaceContainerLow, contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCaja(Icons.Default.QrCode2, fondo = SurfaceContainerHigh, tint = MarvisurPrimary, tamano = 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            TrackingCodePill(envio.guia, fondo = SurfaceContainerLow, onCopiado = { viewModel.avisar("Guía $it copiada") })
                            Text("  Clave PIN retiro: ${envio.pinRetiro}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                        }
                    }
                }

                ResumenRutaCard(envio)

                SegmentedSelector(
                    opciones = TabDetalle.entries.map { OpcionSegmento(it, it.etiqueta) },
                    seleccionado = uiState.tab,
                    onSeleccion = viewModel::onTab
                )

                when (uiState.tab) {
                    TabDetalle.LINEA_TIEMPO -> LineaTiempo(envio, onVerMapa = { onVerMapa(envio.guia) })
                    TabDetalle.REQUISITOS -> RequisitosRetiro(envio)
                    TabDetalle.GUIA_COSTO -> GuiaCosto(envio)
                }

                Row(
                    Modifier.fillMaxWidth().background(androidx.compose.ui.graphics.Color.White, MaterialTheme.shapes.medium).padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = MarvisurPrimary)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Almacenaje de cortesía en destino", style = MaterialTheme.typography.titleSmall, color = Charcoal, modifier = Modifier.weight(1f))
                            MetaBadge("48 Horas", estilo = EstiloBadge.EXITO, forma = MaterialTheme.shapes.extraSmall)
                        }
                        Text(
                            "Su carga cuenta con 2 días hábiles de almacenaje gratuito a partir de la llegada oficial. Posterior a ello aplicará tarifa de custodia de S/ 3.00 diarios.",
                            style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant
                        )
                    }
                }

                if (envio.rastreo != null) {
                    PrimaryButton("Ver Unidad en Mapa en Vivo", onClick = { onVerMapa(envio.guia) }, icono = Icons.Default.Map)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryButton("Compartir", icono = Icons.Default.Share, modifier = Modifier.weight(1f), onClick = {
                        val texto = "Sigue mi envío Marvisur ${envio.guia}: ${envio.origen.ciudad} ➔ ${envio.destino.ciudad}. " +
                            "Estado: ${envio.estado.etiqueta}. Llegada estimada: ${envio.llegadaEstimada}"
                        context.startActivity(Intent.createChooser(
                            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texto), "Compartir ruta"))
                    })
                    SecondaryButton("Guía PDF", icono = Icons.Default.Download, modifier = Modifier.weight(1f),
                        onClick = { viewModel.avisar("Descargando guía ${envio.guia}.pdf") })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SupportAgent, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(16.dp))
                    Text(" ¿Dudas con este bulto?", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                    TextActionButton("Hablar con Counter ${envio.destino.ciudad}", onClick = {
                        viewModel.avisar("Conectando con ${envio.destino.nombre}...")
                    })
                }
            }
        }
    }
}

@Composable
private fun ResumenRutaCard(envio: Envio) {
    SectionCard(espaciado = 12.dp) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.RadioButtonChecked, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("ORIGEN", style = OverlineTextStyle, color = MarvisurPrimary)
                }
                Text(envio.origen.ciudad, style = MaterialTheme.typography.titleLarge, color = Charcoal)
                Text(envio.origen.nombre, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconoCaja(Icons.Default.LocalShipping, tamano = 36.dp)
                Text(envio.corredor, style = MaterialTheme.typography.labelSmall, color = MarvisurPrimary)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("DESTINO", style = OverlineTextStyle, color = MarvisurPrimary)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(14.dp))
                }
                Text(envio.destino.ciudad, style = MaterialTheme.typography.titleLarge, color = Charcoal)
                Text(envio.destino.etiqueta ?: envio.destino.nombre, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant,
                    textAlign = TextAlign.End)
            }
        }
        Row {
            Text("Progreso de ruta estimada", style = MaterialTheme.typography.bodySmall, color = Charcoal, modifier = Modifier.weight(1f))
            Text("${(envio.progreso * 100).toInt()}% completado", style = MaterialTheme.typography.labelMedium, color = MarvisurPrimary)
        }
        BarraProgreso(envio.progreso)
        Row {
            Text("Salida: ${envio.fechaSalida}", style = MaterialTheme.typography.bodySmall, color = Charcoal, modifier = Modifier.weight(1f))
            Text("Llegada est: ${envio.llegadaEstimada}", style = MaterialTheme.typography.bodySmall, color = Charcoal)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DatoTile("Carga & Peso", envio.carga.pesoKg.kg(), detalle = "${envio.carga.cantidad} Bulto / ${envio.carga.descripcion.substringBefore(" ")}",
                colorValor = MarvisurPrimary, modifier = Modifier.weight(1f))
            DatoTile("Modalidad Cobro", envio.monto.soles(),
                detalle = if (envio.modalidadPago == ModalidadPago.CONTADO) "Flete Pagado" else "Pago en Destino",
                modifier = Modifier.weight(1f))
        }
        TonalBox {
            PersonaFila(Icons.Default.ArrowUpward, "Remitente", envio.remitente.nombres,
                "DNI: ${envio.remitente.numeroDocumento} • Cel: ${envio.remitente.telefono.take(3)} *** ${envio.remitente.telefono.takeLast(3)}")
            PersonaFila(Icons.Default.Person, "Consignatario (Destinatario)", envio.destinatario.nombres,
                "DNI: ${envio.destinatario.numeroDocumento} • Reclama en Ventanilla", destacado = true)
        }
    }
}

@Composable
private fun PersonaFila(icono: ImageVector, etiqueta: String, nombre: String, detalle: String, destacado: Boolean = false) {
    Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 2.dp)) {
        IconoCaja(icono, fondo = SurfaceContainerHigh, tint = if (destacado) MarvisurPrimary else OnSurfaceVariant, tamano = 30.dp)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(etiqueta, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            Text(nombre, style = MaterialTheme.typography.titleSmall, color = Charcoal)
            Text(detalle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
        }
    }
}

@Composable
private fun LineaTiempo(envio: Envio, onVerMapa: () -> Unit) {
    SectionCard(espaciado = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Trazabilidad en tiempo real", style = MaterialTheme.typography.titleMedium, color = Charcoal, modifier = Modifier.weight(1f))
            Icon(Icons.Default.Sync, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text("Act. ${envio.ultimoReporte}", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
        }
        Column {
            envio.eventos.forEachIndexed { i, evento ->
                TimelineItem(
                    evento = evento,
                    esUltimo = i == envio.eventos.lastIndex,
                    accion = if (evento.estado == EstadoEvento.ACTUAL && evento.nota != null && envio.rastreo != null) {
                        {
                            Row(
                                Modifier.fillMaxWidth().background(SurfaceContainerHigh, MaterialTheme.shapes.small).padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Explore, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(evento.nota, style = MaterialTheme.typography.titleSmall, color = Charcoal, modifier = Modifier.weight(1f))
                                TextActionButton("Ver en Vivo", onClick = onVerMapa)
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MarvisurPrimary)
                            }
                        }
                    } else null
                )
            }
        }
    }
}

@Composable
private fun RequisitosRetiro(envio: Envio) {
    SectionCard(espaciado = 12.dp) {
        Text("Requisitos para el retiro", style = MaterialTheme.typography.titleMedium, color = Charcoal)
        Requisito(Icons.Default.Badge, "Documento de identidad original", "${envio.destinatario.tipoDocumento.etiqueta} ${envio.destinatario.numeroDocumento} a nombre del consignatario.")
        Requisito(Icons.Default.Pin, "Clave PIN de retiro", "Indica la clave ${envio.pinRetiro} en ventanilla.")
        Requisito(Icons.Default.Warehouse, "Agencia de entrega", "${envio.destino.nombre} • ${envio.destino.direccion}\n${envio.destino.horario}")
        if (envio.modalidadPago == ModalidadPago.PAGO_DESTINO) {
            InfoBanner("Pago en destino: cancela ${envio.monto.soles()} al momento del retiro.", tipo = TipoBanner.ALERTA)
        }
        InfoBanner("Si retira un tercero, presentar carta poder simple con copia del DNI del titular.", tipo = TipoBanner.MARCA)
    }
}

@Composable
private fun Requisito(icono: ImageVector, titulo: String, detalle: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(Modifier.size(32.dp).background(SuccessContainer, MaterialTheme.shapes.small), contentAlignment = Alignment.Center) {
            Icon(icono, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(titulo, style = MaterialTheme.typography.titleSmall, color = Charcoal)
            Text(detalle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
        }
    }
}

@Composable
private fun GuiaCosto(envio: Envio) {
    val igv = envio.monto - envio.monto / 1.18
    SectionCard(espaciado = 10.dp) {
        Text("Guía & Costo", style = MaterialTheme.typography.titleMedium, color = Charcoal)
        DatosItem("Guía de remisión", envio.guia)
        DatosItem("Pre-registro", envio.codigoPreRegistro)
        DatosItem("Peso facturable", envio.carga.pesoKg.kg())
        DatosItem("Dimensiones", "${envio.carga.largoCm}×${envio.carga.anchoCm}×${envio.carga.altoCm} cm (${envio.carga.pesoVolumetrico.formato(1)} kg vol)")
        DatosItem("Subtotal", (envio.monto - igv).soles(), estiloValor = CurrencyTextStyle)
        DatosItem("IGV (18%)", igv.soles(), estiloValor = CurrencyTextStyle)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Total", style = MaterialTheme.typography.titleMedium, color = Charcoal, modifier = Modifier.weight(1f))
            Text(envio.monto.soles(), style = CurrencyTextStyle, color = MarvisurPrimary)
        }
        MetaBadge(if (envio.modalidadPago == ModalidadPago.CONTADO) "Flete Pagado" else "Pago en Destino",
            estilo = if (envio.modalidadPago == ModalidadPago.CONTADO) EstiloBadge.EXITO else EstiloBadge.ALERTA)
    }
}
