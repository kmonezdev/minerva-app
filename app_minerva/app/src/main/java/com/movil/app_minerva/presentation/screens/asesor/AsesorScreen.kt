package com.movil.app_minerva.presentation.screens.asesor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.presentation.common.EstiloBadge
import com.movil.app_minerva.presentation.common.IconoCaja
import com.movil.app_minerva.presentation.common.MarvisurTextField
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.StatTile
import com.movil.app_minerva.presentation.common.TonalButton
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SurfaceContainer
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

@Composable
fun AsesorScreen(
    onIniciarValidacion: () -> Unit,
    onBuscarCodigo: (String) -> Unit,
    onGestionEnvios: () -> Unit,
    viewModel: AsesorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val usuario = uiState.usuario

    LaunchedEffect(Unit) { viewModel.cargarResumen() }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MetaBadge("MODO AGENCIA / OPERACIONES", estilo = EstiloBadge.PRIMARIO, conPunto = true, colorPunto = Color.White)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.Sensors, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("En línea (Turno Mañana)", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
        }

        // Perfil del asesor
        Row(
            Modifier.fillMaxWidth().background(SurfaceContainerLow, MaterialTheme.shapes.medium).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Box(
                    Modifier.size(56.dp).background(SurfaceContainerHigh, MaterialTheme.shapes.medium),
                    contentAlignment = Alignment.Center
                ) {
                    Text(usuario?.iniciales ?: "--", style = MaterialTheme.typography.titleLarge, color = MarvisurPrimary)
                }
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(4.dp, 4.dp).size(14.dp)
                        .border(2.dp, Color.White, CircleShape).background(MarvisurPrimaryContainer, CircleShape)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(usuario?.nombres ?: "Asesor", style = MaterialTheme.typography.titleLarge, color = Charcoal)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.Verified, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(18.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Store, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${usuario?.agencia.orEmpty()} (${usuario?.ventanilla.orEmpty()})",
                        style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
            }
        }

        // Acción principal
        SectionCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp), espaciado = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MetaBadge("Operación principal de ventanilla", estilo = EstiloBadge.SUAVE, icono = Icons.Outlined.StarOutline)
                Spacer(Modifier.weight(1f))
                MetaBadge("F1 - SCAN", estilo = EstiloBadge.NEUTRO, forma = MaterialTheme.shapes.extraSmall)
            }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(112.dp).background(SurfaceContainer, MaterialTheme.shapes.extraLarge),
                    contentAlignment = Alignment.Center
                ) {
                    IconoCaja(Icons.Default.QrCodeScanner, fondo = MarvisurPrimary, tint = Color.White, tamano = 80.dp)
                }
                Row(
                    Modifier.align(Alignment.BottomCenter).offset(y = 10.dp)
                        .background(Charcoal, MaterialTheme.shapes.extraLarge).padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ViewWeek, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Láser listo", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("Validar pre-registro", style = MaterialTheme.typography.headlineMedium, color = Charcoal,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text(
                "Escanea el código QR del cliente o ingresa el código alfanumérico para verificar datos, pesar la carga y confirmar recepción.",
                style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
            PrimaryButton("Iniciar validación", onClick = onIniciarValidacion, icono = Icons.Default.DocumentScanner)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                MarvisurTextField(
                    value = uiState.codigo,
                    onValueChange = viewModel::onCodigoChange,
                    placeholder = "MV-7829-PE...",
                    textStyle = CodeTextStyle,
                    fondo = SurfaceContainerHigh,
                    modifier = Modifier.weight(1f)
                )
                TonalButton("Buscar", onClick = { viewModel.buscar(onBuscarCodigo) }, modifier = Modifier.height(56.dp))
            }
        }

        // Estado operativo
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Insights, contentDescription = null, tint = MarvisurPrimary)
            Spacer(Modifier.width(8.dp))
            Text("Estado operativo de la agencia", style = MaterialTheme.typography.titleLarge, color = Charcoal, modifier = Modifier.weight(1f))
            Text(uiState.resumen?.corte.orEmpty(), style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                icono = Icons.Default.Inventory2,
                valor = uiState.resumen?.enviosRecepcionados?.toString() ?: "—",
                etiqueta = "Envíos recepcionados hoy en agencia",
                modifier = Modifier.weight(1f),
                badge = { Text(uiState.resumen?.variacionHoy.orEmpty(), style = MaterialTheme.typography.labelMedium, color = MarvisurPrimary) }
            )
            StatTile(
                icono = Icons.Default.LocalShipping,
                valor = uiState.resumen?.pendientesDespacho?.toString() ?: "—",
                etiqueta = "Pendientes de despacho nacional",
                modifier = Modifier.weight(1f),
                badge = { uiState.resumen?.let { MetaBadge(it.proximoCamion, estilo = EstiloBadge.SUAVE) } }
            )
        }
        SectionCard(onClick = onGestionEnvios) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCaja(Icons.Default.LocalShipping, tamano = 44.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Despacho y entrega", style = MaterialTheme.typography.titleMedium, color = Charcoal)
                    Text("Despachar carga, registrar llegadas y entregar al consignatario",
                        style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Charcoal)
            }
        }
        DispositivoCard(Icons.Default.Scale, "Báscula industrial conectada", "Calibración certificada: 0.00 kg tara lista") {
            Box(Modifier.size(10.dp).background(MarvisurPrimaryContainer, CircleShape))
        }
        DispositivoCard(Icons.Default.Sensors, "Lector Zebra USB / Bluetooth", "Modo continuo activo") {
            MetaBadge("ACTIVO", estilo = EstiloBadge.NEUTRO, forma = MaterialTheme.shapes.extraSmall)
        }
    }
}

@Composable
private fun DispositivoCard(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    titulo: String,
    detalle: String,
    estado: @Composable () -> Unit
) {
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoCaja(icono, fondo = SurfaceContainerHigh, tint = OnSurfaceVariant, tamano = 44.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleSmall, color = Charcoal)
                Text(detalle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
            estado()
        }
    }
}
