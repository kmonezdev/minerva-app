package com.movil.app_minerva.presentation.screens.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.presentation.common.CaracteristicaServicio
import com.movil.app_minerva.presentation.common.EstiloBadge
import com.movil.app_minerva.presentation.common.IconoCaja
import com.movil.app_minerva.presentation.common.MarvisurLogo
import com.movil.app_minerva.presentation.common.MarvisurTextField
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.ServicioItem
import com.movil.app_minerva.presentation.common.TonalBox
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer
import com.movil.app_minerva.ui.theme.MarvisurPrimaryFixed
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OverlineTextStyle
import com.movil.app_minerva.ui.theme.SuccessEmerald
import com.movil.app_minerva.ui.theme.SurfaceContainer
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh

@Composable
fun InicioScreen(
    onPreRegistro: () -> Unit,
    onCotizador: () -> Unit,
    onSeguimiento: () -> Unit,
    onRastrear: (String) -> Unit,
    onAgencias: () -> Unit,
    viewModel: InicioViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val usuario = uiState.usuario

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Panel personal
        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MetaBadge("Operativo Nacional", conPunto = true, colorPunto = SuccessEmerald)
                Spacer(Modifier.weight(1f))
                Text("RED MARVISUR 24/7", style = OverlineTextStyle, color = MarvisurPrimary)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    IconoCaja(Icons.Default.AccountCircle, fondo = MarvisurPrimaryContainer, tint = Color.White, tamano = 64.dp)
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(16.dp)
                            .border(2.dp, Color.White, CircleShape).background(SuccessEmerald, CircleShape)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("PANEL PERSONAL", style = OverlineTextStyle, color = OnSurfaceVariant)
                    Text("¡Hola, ${usuario?.nombres?.ifBlank { null } ?: "Cliente"}!", style = MaterialTheme.typography.headlineMedium, color = Charcoal)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Cliente Particular", style = MaterialTheme.typography.titleSmall, color = MarvisurPrimary)
                        Text(
                            "  •  ${usuario?.tipoDocumento?.etiqueta ?: "DNI"} ${usuario?.documentoEnmascarado.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant
                        )
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().background(SurfaceContainer, MaterialTheme.shapes.small).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MarvisurLogo(tamanoIcono = 26.dp)
                Spacer(Modifier.weight(1f))
                if (usuario?.verificado != false) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cuenta Verificada", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
                }
            }
        }

        // Anuncio
        Row(
            Modifier.fillMaxWidth().background(MarvisurPrimaryFixed, MaterialTheme.shapes.small)
                .clickable(onClick = onPreRegistro).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconoCaja(Icons.Default.Campaign, fondo = MarvisurPrimaryContainer, tint = Color.White, tamano = 34.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                "Nuevo: Pre-registra tu encomienda y pasa directo a ventanilla",
                style = MaterialTheme.typography.bodySmall,
                color = Charcoal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MarvisurPrimary)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Servicios Principales", style = MaterialTheme.typography.titleLarge, color = Charcoal, modifier = Modifier.weight(1f))
            Text("3 OPCIONES DISPONIBLES", style = OverlineTextStyle, color = OnSurfaceVariant)
        }

        ServicioItem(
            titulo = "Pre-registro de envío",
            descripcion = "Genera tu código y agiliza la entrega de tu encomienda en agencia sin colas.",
            icono = Icons.Default.Inventory2,
            iconoSecundario = Icons.Default.Description,
            destacado = true,
            caracteristicas = listOf(
                CaracteristicaServicio(Icons.Default.QrCode2, "Genera QR instantáneo"),
                CaracteristicaServicio(Icons.Default.Bolt, "Atención rápida")
            ),
            onClick = onPreRegistro,
            encabezado = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MetaBadge("Recomendado", estilo = EstiloBadge.PRIMARIO, icono = Icons.Default.Star)
                    Spacer(Modifier.weight(1f))
                    MetaBadge("Sin esperas", estilo = EstiloBadge.TEXTO, conPunto = true)
                }
            }
        )
        ServicioItem(
            titulo = "Cotizador estimado",
            descripcion = "Calcula la tarifa aproximada según origen, destino y peso de tu carga.",
            icono = Icons.Default.Calculate,
            iconoSecundario = Icons.Default.HourglassBottom,
            caracteristicas = listOf(
                CaracteristicaServicio(Icons.Default.Payments, "Precios en Soles (S/)"),
                CaracteristicaServicio(Icons.Default.ViewInAr, "Peso volumétrico")
            ),
            onClick = onCotizador
        )
        ServicioItem(
            titulo = "Seguimiento de envíos",
            descripcion = "Rastrea en tiempo real la ubicación y estado de tus paquetes con tu código.",
            icono = Icons.Default.LocalShipping,
            iconoSecundario = Icons.Default.MyLocation,
            caracteristicas = listOf(
                CaracteristicaServicio(Icons.Default.GpsFixed, "GPS en ruta"),
                CaracteristicaServicio(Icons.Default.History, "Historial de paradas")
            ),
            onClick = onSeguimiento
        )

        // Rastreo exprés
        TonalBox(padding = 16.dp, fondo = SurfaceContainer) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.QrCode2, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Rastreo Exprés con Guía", style = MaterialTheme.typography.titleSmall, color = Charcoal, modifier = Modifier.weight(1f))
                Text("Ej: GRT-001-0048291", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MarvisurTextField(
                    value = uiState.guiaRastreo,
                    onValueChange = viewModel::onGuiaChange,
                    placeholder = "INGRESA TU NÚMERO DE GUÍA",
                    leadingIcon = Icons.Default.Tag,
                    fondo = Color.White,
                    textStyle = CodeTextStyle,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { viewModel.rastrear(onRastrear) },
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(containerColor = MarvisurPrimary),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Buscar")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }

        Text("CANALES Y SOPORTE NACIONAL", style = OverlineTextStyle, color = OnSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CanalCard(
                icono = Icons.Default.SupportAgent,
                iconoAccion = Icons.Default.NorthEast,
                titulo = "Atención al Cliente",
                descripcion = "Central telefónica y WhatsApp operativo.",
                accion = "(01) 710-5555",
                onClick = {},
                modifier = Modifier.weight(1f)
            )
            CanalCard(
                icono = Icons.Default.Store,
                iconoAccion = Icons.Default.LocationOn,
                titulo = "Agencias Perú",
                descripcion = "+90 sucursales en costa, sierra y selva.",
                accion = "Ver ubicaciones",
                onClick = onAgencias,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            Modifier.fillMaxWidth().background(SurfaceContainerHigh, MaterialTheme.shapes.small).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Shield, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Envíos con cobertura integral y garantía Marvisur", style = MaterialTheme.typography.labelMedium,
                color = OnSurfaceVariant, modifier = Modifier.weight(1f))
            Text("v1.0.0", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
        }
    }
}

@Composable
private fun CanalCard(
    icono: ImageVector,
    iconoAccion: ImageVector,
    titulo: String,
    descripcion: String,
    accion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionCard(modifier = modifier, onClick = onClick, espaciado = 8.dp) {
        Row {
            IconoCaja(icono, fondo = SurfaceContainerHigh, tamano = 44.dp)
            Spacer(Modifier.weight(1f))
            Icon(iconoAccion, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(18.dp))
        }
        Text(titulo, style = MaterialTheme.typography.titleMedium, color = Charcoal)
        Text(descripcion, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
        Text(accion, style = MaterialTheme.typography.labelMedium, color = MarvisurPrimary)
    }
}
