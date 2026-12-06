package com.movil.app_minerva.presentation.screens.preregistro

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.domain.model.ModalidadPago
import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.presentation.common.EstiloBadge
import com.movil.app_minerva.presentation.common.IconoCaja
import com.movil.app_minerva.presentation.common.InfoBanner
import com.movil.app_minerva.presentation.common.LoadingScreen
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.PuntoRuta
import com.movil.app_minerva.presentation.common.QrCodeView
import com.movil.app_minerva.presentation.common.RutaResumen
import com.movil.app_minerva.presentation.common.SecondaryButton
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.TonalBox
import com.movil.app_minerva.presentation.common.TrackingCodePill
import com.movil.app_minerva.presentation.common.kg
import com.movil.app_minerva.presentation.common.telefonoFormateado
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer
import com.movil.app_minerva.ui.theme.MarvisurPrimaryFixed
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OverlineTextStyle
import com.movil.app_minerva.ui.theme.SurfaceContainer
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh

@Composable
fun PreRegistroGeneradoScreen(viewModel: PreRegistroViewModel, onVolverMenu: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pre = uiState.preRegistro ?: run {
        LoadingScreen()
        return
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row {
                Text("PASO 3 DE 3", style = OverlineTextStyle, color = MarvisurPrimary, modifier = Modifier.weight(1f))
                Text("Confirmación final", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { Box(Modifier.weight(1f).height(5.dp).background(MarvisurPrimary, RoundedCornerShape(50))) }
            }
        }

        Row(
            Modifier.fillMaxWidth().background(SurfaceContainer, MaterialTheme.shapes.medium).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                IconoCaja(Icons.Default.TaskAlt, fondo = MarvisurPrimaryFixed, tamano = 52.dp)
                Box(Modifier.align(Alignment.TopEnd).offset(4.dp, (-4).dp).size(12.dp).background(MarvisurPrimary, CircleShape))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text("¡Pre-registro Exitoso!", style = MaterialTheme.typography.titleLarge, color = Charcoal)
                Text("Presenta este código en la ventanilla de recepción", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
        }

        ComprobantePreRegistro(pre, onAvisar = viewModel::avisar)
        SecondaryButton("Volver al Menú Principal", onClick = onVolverMenu, icono = Icons.Default.Home)
    }
}

/**
 * Comprobante del pre-registro: código, QR, resumen, validez y compartir. Se usa al generarlo
 * y en "Mis pre-registros" (para volver a mostrarlo en ventanilla).
 */
@Composable
fun ColumnScope.ComprobantePreRegistro(pre: PreRegistro, onAvisar: (String) -> Unit) {
    val context = LocalContext.current
    SectionCard(espaciado = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("CÓDIGO DE ATENCIÓN RÁPIDA", style = OverlineTextStyle, color = OnSurfaceVariant, modifier = Modifier.weight(1f))
            MetaBadge("Prioridad", estilo = EstiloBadge.SUAVE, icono = Icons.Default.Bolt)
        }
        TrackingCodePill(
            pre.codigo,
            icono = Icons.Default.ConfirmationNumber,
            modifier = Modifier.fillMaxWidth(),
            onCopiado = { onAvisar("Código $it copiado") }
        )
        Column(
            Modifier.fillMaxWidth().background(Color.White).padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QrCodeView(pre.codigo, tamano = 200.dp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Listo para escaneo óptico", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
            }
        }
        InfoBanner("Muestra este código QR o alfanumérico al asesor en ventanilla para pesaje y emisión inmediata de tu guía.")
    }

    SectionCard(espaciado = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Resumen de Envío", style = MaterialTheme.typography.titleLarge, color = Charcoal, modifier = Modifier.weight(1f))
            Text("Agencia a Agencia", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
        }
        RutaResumen(
            origen = PuntoRuta("Origen", "${pre.origen.nombre} - ${pre.origen.ciudad}", pre.origen.direccion),
            destino = PuntoRuta("Destino", "${pre.destino.nombre} - ${pre.destino.ciudad}", pre.destino.direccion)
        )
        ResumenFila(Icons.Default.AccountBox, "Destinatario registrado", pre.destinatario.nombres,
            "${pre.destinatario.tipoDocumento.etiqueta} ${pre.destinatario.numeroDocumento}  •  +51 ${pre.destinatario.telefono.telefonoFormateado()}")
        ResumenFila(Icons.Default.Inventory2, "Detalle de encomienda", "${pre.carga.cantidad}× ${pre.carga.tipoBulto.etiqueta}",
            "Contenido: ${pre.carga.descripcion}", badge = "${pre.carga.pesoKg.kg(1)} est.")
        ResumenFila(Icons.Default.Payments, "Modalidad de Pago",
            if (pre.modalidadPago == ModalidadPago.PAGO_DESTINO) "Pago en Destino (${pre.destino.ciudad})" else "Contado en Origen",
            null, badge = "Tarifa por tasar")
    }

    Row(
        Modifier.fillMaxWidth().background(SurfaceContainerHigh, MaterialTheme.shapes.medium).padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Default.Timer, contentDescription = null, tint = MarvisurPrimaryContainer)
        Spacer(Modifier.width(12.dp))
        Column {
            Text("Validez del pre-registro: ${pre.validezHoras} horas", style = MaterialTheme.typography.titleMedium, color = Charcoal)
            Text(
                "Acércate a cualquier agencia autorizada de ${pre.origen.ciudad} antes de las 20:00 hrs para despacho hoy mismo.",
                style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant
            )
        }
    }

    PrimaryButton(
        texto = "Compartir o Descargar QR",
        icono = Icons.Default.Share,
        onClick = {
            val texto = "Pre-registro Expreso Marvisur: ${pre.codigo}\n" +
                "Ruta: ${pre.origen.nombreCorto} ➔ ${pre.destino.nombreCorto}\n" +
                "Válido por ${pre.validezHoras} horas."
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, texto)
            }
            context.startActivity(Intent.createChooser(intent, "Compartir pre-registro"))
        }
    )
}

@Composable
private fun ResumenFila(icono: ImageVector, etiqueta: String, titulo: String, detalle: String?, badge: String? = null) {
    TonalBox {
        Row(verticalAlignment = Alignment.Top) {
            IconoCaja(icono, fondo = SurfaceContainerHigh, tint = Charcoal, tamano = 36.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(titulo, style = MaterialTheme.typography.titleMedium, color = Charcoal, modifier = Modifier.weight(1f, fill = false))
                    if (badge != null) {
                        Spacer(Modifier.width(8.dp))
                        MetaBadge(badge, forma = MaterialTheme.shapes.extraSmall)
                    }
                }
                if (detalle != null) Text(detalle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
        }
    }
}
