package com.movil.app_minerva.presentation.screens.cotizador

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.presentation.common.DatosItem
import com.movil.app_minerva.presentation.common.DropdownSelector
import com.movil.app_minerva.presentation.common.IconoCaja
import com.movil.app_minerva.presentation.common.InfoBanner
import com.movil.app_minerva.presentation.common.LoadingScreen
import com.movil.app_minerva.presentation.common.MarvisurTextField
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.TextActionButton
import com.movil.app_minerva.presentation.common.TipoBanner
import com.movil.app_minerva.presentation.common.TonalBox
import com.movil.app_minerva.presentation.common.formato
import com.movil.app_minerva.presentation.common.soles
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.CurrencyTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OverlineTextStyle
import com.movil.app_minerva.ui.theme.SurfaceContainer
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

@Composable
fun CotizadorScreen(
    onIniciarPreRegistro: (origenId: String, destinoId: String, peso: String, largo: String, ancho: String, alto: String) -> Unit,
    onAdjuntarEvidencia: () -> Unit,
    viewModel: CotizadorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading) {
        LoadingScreen("Cargando tarifario...")
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Ruta
        SectionCard(fondo = SurfaceContainerLow, espaciado = 10.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Route, contentDescription = null, tint = MarvisurPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Ruta de Envío", style = MaterialTheme.typography.titleLarge, color = Charcoal, modifier = Modifier.weight(1f))
                MetaBadge("Nacional")
            }
            EtiquetaPunto("ORIGEN (CIUDAD Y AGENCIA)", MarvisurPrimary)
            SelectorAgencia(uiState.agencias, uiState.origen, viewModel::onOrigen, Icons.Default.Store)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                FilledTonalIconButton(
                    onClick = viewModel::intercambiar,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = Color.White, contentColor = MarvisurPrimary)
                ) { Icon(Icons.Default.SwapVert, contentDescription = "Intercambiar origen y destino") }
            }
            EtiquetaPunto("DESTINO (CIUDAD Y AGENCIA)", OnSurfaceVariant)
            SelectorAgencia(uiState.agencias, uiState.destino, viewModel::onDestino, Icons.Default.LocationOn)
        }

        // Medidas
        SectionCard(fondo = SurfaceContainerLow, espaciado = 10.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Inventory2, contentDescription = null, tint = MarvisurPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Medidas y Carga", style = MaterialTheme.typography.titleLarge, color = Charcoal, modifier = Modifier.weight(1f))
                Text("Factor: 5,000 cm³/kg", style = MaterialTheme.typography.labelSmall, color = MarvisurPrimary)
            }
            Row {
                Text("PESO FÍSICO BÁSCULA", style = OverlineTextStyle, color = OnSurfaceVariant, modifier = Modifier.weight(1f))
                Text("Bulto estándar", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
            }
            MarvisurTextField(
                value = uiState.peso, onValueChange = viewModel::onPeso, leadingIcon = Icons.Default.Scale,
                sufijo = "kg", keyboardType = KeyboardType.Decimal, fondo = Color.White, textStyle = CurrencyTextStyle
            )
            Text("DIMENSIONES DEL PAQUETE", style = OverlineTextStyle, color = OnSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MarvisurTextField(uiState.largo, viewModel::onLargo, label = "Largo (cm)", sufijo = "cm",
                    keyboardType = KeyboardType.Number, fondo = Color.White, modifier = Modifier.weight(1f))
                MarvisurTextField(uiState.ancho, viewModel::onAncho, label = "Ancho (cm)", sufijo = "cm",
                    keyboardType = KeyboardType.Number, fondo = Color.White, modifier = Modifier.weight(1f))
                MarvisurTextField(uiState.alto, viewModel::onAlto, label = "Alto (cm)", sufijo = "cm",
                    keyboardType = KeyboardType.Number, fondo = Color.White, modifier = Modifier.weight(1f))
            }
            Row(
                Modifier.fillMaxWidth().background(SurfaceContainerHigh, MaterialTheme.shapes.small).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Calculate, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Peso volumétrico computado:", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant, modifier = Modifier.weight(1f))
                Text(uiState.pesoVolumetrico.formato(2), style = CurrencyTextStyle, color = MarvisurPrimary)
                Text(" kg vol", style = MaterialTheme.typography.labelSmall, color = MarvisurPrimary)
            }
        }

        SectionCard(onClick = onAdjuntarEvidencia) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCaja(Icons.Default.PhotoCamera, fondo = SurfaceContainerHigh, tamano = 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Adjuntar evidencia multimedia", style = MaterialTheme.typography.titleMedium, color = Charcoal)
                    Text("Para bultos con forma irregular o frágiles", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Charcoal)
            }
        }

        PrimaryButton("Calcular Tarifa", onClick = viewModel::calcular, icono = Icons.Default.Payments, loading = uiState.isCalculando)

        uiState.cotizacion?.let { cot ->
            SectionCard(espaciado = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Receipt, contentDescription = null, tint = MarvisurPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("Resumen de Cotización", style = MaterialTheme.typography.titleMedium, color = Charcoal, modifier = Modifier.weight(1f))
                    Text(cot.codigo, style = CodeTextStyle, color = Charcoal,
                        modifier = Modifier.background(SurfaceContainer, MaterialTheme.shapes.extraSmall).padding(horizontal = 8.dp, vertical = 4.dp))
                }
                TonalBox(padding = 16.dp, fondo = SurfaceContainer) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("TARIFA ESTIMADA", style = OverlineTextStyle, color = OnSurfaceVariant)
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(cot.total.soles(), style = CurrencyTextStyle.copy(fontSize = MaterialTheme.typography.headlineMedium.fontSize),
                                    color = MarvisurPrimary)
                                Text(" PEN", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            }
                            Text("Incluye IGV (18%)", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Row(
                                Modifier.background(Color.White, MaterialTheme.shapes.large).padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(cot.tiempoTransito, style = MaterialTheme.typography.labelMedium, color = Charcoal)
                            }
                            Text("Tránsito estándar", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                        }
                    }
                }
                DatosItem("Flete base tasado (${cot.pesoFacturableKg.formato(1)} kg)", cot.fleteBase.soles(), estiloValor = CurrencyTextStyle)
                DatosItem("Seguro básico de carga protegida", cot.seguro.soles(), estiloValor = CurrencyTextStyle)
                DatosItem("Ruta interprovincial", "${cot.origen.ciudad} ➔ ${cot.destino.ciudad}")
                InfoBanner(
                    titulo = "Nota Importante",
                    texto = "Precio referencial, sujeto a pesaje físico en sede.",
                    tipo = TipoBanner.ERROR
                )
                PrimaryButton(
                    "Iniciar Pre-registro con esta cotización",
                    onClick = { onIniciarPreRegistro(cot.origen.id, cot.destino.id, uiState.peso, uiState.largo, uiState.ancho, uiState.alto) },
                    iconoFinal = Icons.AutoMirrored.Filled.ArrowForward
                )
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextActionButton("Ver artículos restringidos y condiciones de flete", onClick = viewModel::mostrarRestricciones,
                        icono = Icons.AutoMirrored.Filled.HelpOutline, color = OnSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun EtiquetaPunto(texto: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(texto, style = OverlineTextStyle, color = OnSurfaceVariant)
    }
}

@Composable
private fun SelectorAgencia(
    agencias: List<Agencia>,
    seleccionada: Agencia?,
    onSeleccion: (Agencia) -> Unit,
    icono: androidx.compose.ui.graphics.vector.ImageVector
) {
    DropdownSelector(
        opciones = agencias,
        seleccionado = seleccionada,
        onSeleccion = onSeleccion,
        etiqueta = { "${it.ciudad} - ${it.nombre.removePrefix("Agencia ")}" },
        icono = icono,
        fondo = Color.White,
        conBorde = true
    )
}
