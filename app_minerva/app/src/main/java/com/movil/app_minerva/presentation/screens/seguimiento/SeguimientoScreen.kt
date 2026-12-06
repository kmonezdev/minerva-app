package com.movil.app_minerva.presentation.screens.seguimiento

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.presentation.common.EnvioItem
import com.movil.app_minerva.presentation.common.EstiloBadge
import com.movil.app_minerva.presentation.common.LoadingScreen
import com.movil.app_minerva.presentation.common.MarvisurTextField
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.TonalBox
import com.movil.app_minerva.ui.theme.BorderSubtle
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SuccessEmerald
import com.movil.app_minerva.ui.theme.SurfaceContainer
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh

@Composable
fun SeguimientoScreen(
    onDetalle: (String) -> Unit,
    onVerPreRegistro: (String) -> Unit,
    onMapa: (String) -> Unit,
    viewModel: SeguimientoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.cargarEnvios() }

    if (uiState.isLoading) {
        LoadingScreen("Sincronizando con red satelital...")
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text("Seguimiento de Envíos", style = MaterialTheme.typography.headlineMedium, color = Charcoal, modifier = Modifier.weight(1f))
            MetaBadge("Red Satelital Activa", conPunto = true, forma = MaterialTheme.shapes.medium)
        }
        Text(
            "Rastreo satelital en tiempo real de tus guías de remisión a nivel nacional.",
            style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant
        )

        SectionCard(espaciado = 8.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                MarvisurTextField(
                    value = uiState.busqueda,
                    onValueChange = viewModel::onBusqueda,
                    placeholder = "Ej. GRT-001-0048291",
                    leadingIcon = Icons.Default.Search,
                    textStyle = CodeTextStyle,
                    trailingContent = {
                        IconButton(onClick = { viewModel.avisar("Apunta la cámara al código de la guía") }) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear guía", tint = Charcoal)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { viewModel.buscar(onDetalle) },
                    enabled = !uiState.isBuscando,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(containerColor = MarvisurPrimary),
                    modifier = Modifier.height(56.dp)
                ) {
                    if (uiState.isBuscando) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    else Text("Buscar")
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Puedes ingresar Nº de guía o remisión física", style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant, modifier = Modifier.weight(1f))
                Text("Historial", style = MaterialTheme.typography.labelMedium, color = MarvisurPrimary)
            }
        }

        if (uiState.preRegistros.isNotEmpty()) {
            Text("Por entregar en agencia (${uiState.preRegistros.size})", style = MaterialTheme.typography.titleMedium, color = Charcoal)
            uiState.preRegistros.forEach { pre ->
                SectionCard(onClick = { onVerPreRegistro(pre.codigo) }, espaciado = 6.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.QrCode2, contentDescription = null, tint = MarvisurPrimary)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(pre.codigo, style = CodeTextStyle, color = Charcoal)
                            Text("${pre.origen.ciudad} ➔ ${pre.destino.ciudad} • ${pre.destinatario.nombres}",
                                style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                        }
                        MetaBadge("Ver QR", estilo = EstiloBadge.SUAVE)
                    }
                }
            }
        }

        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FiltroEnvio.entries.forEach { filtro ->
                FilterChip(
                    selected = uiState.filtro == filtro,
                    onClick = { viewModel.onFiltro(filtro) },
                    label = { Text("${filtro.etiqueta} (${uiState.conteo(filtro)})", style = MaterialTheme.typography.titleSmall) },
                    shape = MaterialTheme.shapes.extraLarge,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true, selected = uiState.filtro == filtro,
                        borderColor = BorderSubtle, selectedBorderColor = Color.Transparent
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = SurfaceContainer,
                        labelColor = OnSurfaceVariant,
                        selectedContainerColor = MarvisurPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        val envios = uiState.enviosFiltrados
        if (envios.isEmpty()) {
            TonalBox(padding = 20.dp) {
                Text("No hay envíos para este filtro.", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant)
            }
        }
        envios.forEach { envio ->
            EnvioItem(
                envio = envio,
                onDetalle = { onDetalle(envio.guia) },
                onMapa = { onMapa(envio.guia) },
                onCopiado = { viewModel.avisar("Guía $it copiada") }
            )
        }

        TonalBox(padding = 16.dp, fondo = SurfaceContainerHigh) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.HeadsetMic, contentDescription = null, tint = MarvisurPrimary)
                Spacer(Modifier.width(8.dp))
                Text("¿No encuentras tu envío?", style = MaterialTheme.typography.titleMedium, color = Charcoal)
            }
            Text(
                "Si realizaste tu despacho en las últimas 2 horas, el manifiesto digital puede estar en consolidación. Contáctanos con tu comprobante físico.",
                style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                OutlinedButton(
                    onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:017120000"))) },
                    shape = MaterialTheme.shapes.small,
                    border = null,
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Charcoal),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Central (01) 712-0000", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/51958000000"))) },
                    shape = MaterialTheme.shapes.small,
                    border = null,
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Charcoal),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp Oficial", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        Spacer(Modifier.fillMaxWidth().height(8.dp))
    }
}
