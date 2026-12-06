package com.movil.app_minerva.presentation.screens.validacion

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.domain.model.EstadoEnvio
import com.movil.app_minerva.domain.model.ModalidadPago
import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.presentation.common.DatoTile
import com.movil.app_minerva.presentation.common.EstiloBadge
import com.movil.app_minerva.presentation.common.IconoCaja
import com.movil.app_minerva.presentation.common.InfoBanner
import com.movil.app_minerva.presentation.common.InicialCirculo
import com.movil.app_minerva.presentation.common.MarvisurTextField
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.OpcionSegmento
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.RutaHorizontal
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.SegmentedSelector
import com.movil.app_minerva.presentation.common.TipoBanner
import com.movil.app_minerva.presentation.common.TonalBox
import com.movil.app_minerva.presentation.common.formato
import com.movil.app_minerva.presentation.common.soles
import com.movil.app_minerva.presentation.common.telefonoFormateado
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.CurrencyTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OverlineTextStyle
import com.movil.app_minerva.ui.theme.SuccessContainer
import com.movil.app_minerva.ui.theme.SuccessEmerald
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

@Composable
fun ValidarPreRegistroScreen(
    viewModel: ValidacionViewModel,
    onAdjuntarEvidencia: (String) -> Unit,
    onConfirmado: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Módulo mostrador
        Row(
            Modifier.fillMaxWidth().background(SurfaceContainerLow, MaterialTheme.shapes.medium).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(10.dp).background(MarvisurPrimary, CircleShape))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("MÓDULO MOSTRADOR", style = OverlineTextStyle, color = OnSurfaceVariant)
                Text(uiState.asesor?.agencia ?: "Agencia", style = MaterialTheme.typography.titleMedium, color = Charcoal)
            }
            MetaBadge("Asesor: ${uiState.asesor?.codigoAsesor.orEmpty()}", icono = Icons.Default.Badge, forma = MaterialTheme.shapes.medium)
        }

        SegmentedSelector(
            opciones = listOf(
                OpcionSegmento(ModoValidacion.ESCANEO, "Escanear QR", Icons.Default.QrCodeScanner),
                OpcionSegmento(ModoValidacion.MANUAL, "Código Manual", Icons.Default.Keyboard)
            ),
            seleccionado = uiState.modo,
            onSeleccion = viewModel::onModo
        )

        if (uiState.modo == ModoValidacion.ESCANEO) {
            VisorEscaner(
                linterna = uiState.linterna,
                onLinterna = viewModel::onToggleLinterna,
                onEscanear = viewModel::simularEscaneo
            )
        }

        SectionCard(espaciado = 10.dp) {
            Row {
                Text("CÓDIGO DE PRE-REGISTRO WEB / APP", style = OverlineTextStyle, color = OnSurfaceVariant, modifier = Modifier.weight(1f))
                Text("Válido 24h", style = MaterialTheme.typography.labelMedium, color = MarvisurPrimary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                MarvisurTextField(
                    value = uiState.codigo,
                    onValueChange = viewModel::onCodigo,
                    placeholder = "MVS-XXXXXX",
                    leadingIcon = Icons.Default.Receipt,
                    textStyle = CodeTextStyle,
                    fondo = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = viewModel::consultar,
                    enabled = !uiState.isBuscando,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(containerColor = Charcoal),
                    modifier = Modifier.height(56.dp)
                ) {
                    if (uiState.isBuscando) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Consultar")
                }
            }
            uiState.error?.let { InfoBanner(it, tipo = TipoBanner.ERROR) }
        }

        uiState.preRegistro?.let { pre ->
            DetallePreRegistro(
                pre = pre,
                uiState = uiState,
                onPesoReal = viewModel::onPesoReal,
                onCapturar = viewModel::capturarBascula,
                onImprimir = { viewModel.avisar("Enviando constancia a la impresora...") },
                onEvidencia = { onAdjuntarEvidencia(pre.codigo) },
                onConfirmar = { viewModel.confirmar(onConfirmado) }
            )
        }
    }
}

@Composable
private fun VisorEscaner(linterna: Boolean, onLinterna: () -> Unit, onEscanear: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(Brush.verticalGradient(listOf(Color(0xFF4A4F57), Color(0xFF23262B))))
            .clickable(onClick = onEscanear)
    ) {
        // Marco de enfoque
        Canvas(Modifier.align(Alignment.Center).size(170.dp)) {
            val largo = size.width * 0.18f
            val grosor = 4.dp.toPx()
            val c = MarvisurPrimaryContainer
            listOf(
                Offset(0f, 0f) to Offset(largo, 0f), Offset(0f, 0f) to Offset(0f, largo),
                Offset(size.width, 0f) to Offset(size.width - largo, 0f), Offset(size.width, 0f) to Offset(size.width, largo),
                Offset(0f, size.height) to Offset(largo, size.height), Offset(0f, size.height) to Offset(0f, size.height - largo),
                Offset(size.width, size.height) to Offset(size.width - largo, size.height),
                Offset(size.width, size.height) to Offset(size.width, size.height - largo)
            ).forEach { (a, b) -> drawLine(c, a, b, grosor, StrokeCap.Square) }
            drawLine(c.copy(alpha = 0.8f), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 2.dp.toPx())
        }
        Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color.White.copy(alpha = 0.6f),
            modifier = Modifier.align(Alignment.Center).size(64.dp))
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier.clip(MaterialTheme.shapes.small).background(Color.Black.copy(alpha = 0.55f))
                    .clickable(onClick = onLinterna).padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(if (linterna) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff, contentDescription = null,
                    tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Linterna", style = MaterialTheme.typography.labelMedium, color = Color.White)
            }
            Spacer(Modifier.weight(1f))
            Text(
                "AUTO-SCAN ACTIVO",
                style = OverlineTextStyle,
                color = Color.White,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.7f), MaterialTheme.shapes.extraSmall)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {}) {
                Icon(Icons.Default.Cameraswitch, contentDescription = "Cambiar cámara", tint = Color.White)
            }
        }
        Text(
            "Cámara no integrada: usa Código Manual",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)
        )
    }
}

@Composable
private fun DetallePreRegistro(
    pre: PreRegistro,
    uiState: ValidacionUiState,
    onPesoReal: (String) -> Unit,
    onCapturar: () -> Unit,
    onImprimir: () -> Unit,
    onEvidencia: () -> Unit,
    onConfirmar: () -> Unit
) {
    SectionCard(espaciado = 12.dp) {
        Row(verticalAlignment = Alignment.Top) {
            IconoCaja(Icons.Default.VerifiedUser, tamano = 40.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(pre.codigo, style = CodeTextStyle, color = Charcoal)
                    Spacer(Modifier.width(8.dp))
                    MetaBadge(pre.estado.etiqueta, estilo = EstiloBadge.SUAVE)
                }
                Text(pre.generadoEl, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
            IconButton(onClick = onImprimir) { Icon(Icons.Default.Print, contentDescription = "Imprimir", tint = Charcoal) }
        }

        TonalBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InicialCirculo(pre.origen.ciudad.take(1))
                Spacer(Modifier.width(8.dp))
                RutaHorizontal(
                    origen = pre.origen.nombre,
                    destino = pre.destino.nombre.removePrefix("Agencia "),
                    modifier = Modifier.weight(1f),
                    centro = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(18.dp))
                            Text("Directo", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                        }
                    }
                )
                Spacer(Modifier.width(8.dp))
                InicialCirculo(pre.destino.ciudad.take(1), oscuro = true)
            }
        }

        PersonaBox(Icons.Default.Badge, "REMITENTE", pre.remitente.numeroDocumento, pre.remitente.nombres, pre.remitente.telefono)
        PersonaBox(Icons.Default.LocationOn, "DESTINATARIO", pre.destinatario.numeroDocumento, pre.destinatario.nombres, pre.destinatario.telefono)

        TonalBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("DETALLE DE ENCOMIENDA", style = OverlineTextStyle, color = OnSurfaceVariant, modifier = Modifier.weight(1f))
                MetaBadge("${pre.carga.cantidad} Bulto", forma = MaterialTheme.shapes.extraSmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DatoTile("Embalaje", "${pre.carga.tipoBulto.etiqueta} Cartón", icono = Icons.Default.Inventory2,
                    fondo = Color.White, modifier = Modifier.weight(1f), estiloValor = MaterialTheme.typography.titleMedium)
                DatoTile("Peso Declarado", "${pre.carga.pesoKg.formato(2)} kg", fondo = Color.White,
                    modifier = Modifier.weight(1f), estiloValor = CurrencyTextStyle)
            }
            DatoTile("Contenido declarado", pre.carga.descripcion, fondo = Color.White,
                modifier = Modifier.fillMaxWidth(), estiloValor = MaterialTheme.typography.bodyMedium)
        }

        // Pesaje físico obligatorio
        TonalBox(padding = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Scale, contentDescription = null, tint = MarvisurPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Pesaje Físico Obligatorio", style = MaterialTheme.typography.titleMedium, color = Charcoal, modifier = Modifier.weight(1f))
                Row(
                    Modifier.background(SuccessContainer, MaterialTheme.shapes.large).padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(6.dp).background(SuccessEmerald, CircleShape))
                    Spacer(Modifier.width(4.dp))
                    Text("Balanza USB Conectada", style = MaterialTheme.typography.labelSmall, color = SuccessEmerald)
                }
            }
            Text("Peso real comprobado", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                MarvisurTextField(
                    value = uiState.pesoReal,
                    onValueChange = onPesoReal,
                    placeholder = "0.00",
                    sufijo = "kg",
                    keyboardType = KeyboardType.Decimal,
                    fondo = Color.White,
                    textStyle = CurrencyTextStyle,
                    modifier = Modifier.weight(1f)
                )
                Column(
                    Modifier.height(56.dp).clip(MaterialTheme.shapes.small).background(SurfaceContainerHigh)
                        .clickable(onClick = onCapturar).padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(18.dp))
                    Text("Capturar Báscula", style = MaterialTheme.typography.labelSmall, color = Charcoal)
                }
            }
            if (uiState.pesoRealKg > 0) {
                Row {
                    Text("Variación detectada:", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant, modifier = Modifier.weight(1f))
                    val signo = if (uiState.variacionKg >= 0) "+" else ""
                    Text(
                        "$signo${uiState.variacionKg.formato(2)} kg sobre estimado (Tarifa base recalculada)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MarvisurPrimary,
                        modifier = Modifier.weight(1.6f)
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().background(Color.White, MaterialTheme.shapes.small).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(if (pre.modalidadPago == ModalidadPago.PAGO_DESTINO) "Total a cobrar en destino" else "Total a liquidar (Contado)", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                    Text("Incluye IGV 18%", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                }
                Text(uiState.totalLiquidar.soles(), style = CurrencyTextStyle.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                    color = MarvisurPrimary)
            }
        }

        RowAccionEvidencia(Icons.Default.Inventory2, onEvidencia)

        val pendiente = pre.estado == EstadoEnvio.PRE_REGISTRADO
        if (!pendiente) {
            InfoBanner(
                titulo = "Ya recepcionado",
                texto = "Este pre-registro ya fue recibido en agencia (${pre.estado.etiqueta}). Revisa el envío en Seguimiento.",
                tipo = TipoBanner.ALERTA
            )
        }
        PrimaryButton(
            texto = "Confirmar Recepción de Carga",
            icono = Icons.Default.TaskAlt,
            color = MarvisurPrimaryContainer,
            enabled = pendiente && uiState.pesoRealKg > 0,
            loading = uiState.isConfirmando,
            onClick = onConfirmar
        )
        Text(
            "Se emitirá el comprobante electrónico y etiqueta con código de barras de despacho.",
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PersonaBox(icono: ImageVector, etiqueta: String, documento: String, nombre: String, telefono: String) {
    TonalBox {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(etiqueta, style = OverlineTextStyle, color = MarvisurPrimary, modifier = Modifier.weight(1f))
            Text("DNI: $documento", style = MaterialTheme.typography.labelMedium, color = Charcoal)
        }
        Text(nombre, style = MaterialTheme.typography.titleMedium, color = Charcoal)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Phone, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text("+51 ${telefono.telefonoFormateado()}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
        }
    }
}

@Composable
private fun RowAccionEvidencia(icono: ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).background(SurfaceContainerLow)
            .clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = MarvisurPrimary)
        Spacer(Modifier.width(10.dp))
        Text("Registrar evidencia fotográfica de recepción", style = MaterialTheme.typography.titleSmall, color = Charcoal)
    }
}
