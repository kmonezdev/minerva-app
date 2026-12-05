package com.movil.app_minerva.presentation.screens.validacion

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
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.presentation.common.BarcodeView
import com.movil.app_minerva.presentation.common.DatoTile
import com.movil.app_minerva.presentation.common.DatosItem
import com.movil.app_minerva.presentation.common.EstiloBadge
import com.movil.app_minerva.presentation.common.FotoPlaceholder
import com.movil.app_minerva.presentation.common.IconoCaja
import com.movil.app_minerva.presentation.common.LoadingScreen
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.PuntoRuta
import com.movil.app_minerva.presentation.common.RutaResumen
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.TextActionButton
import com.movil.app_minerva.presentation.common.TonalBox
import com.movil.app_minerva.presentation.common.TonalButton
import com.movil.app_minerva.presentation.common.TrackingCodePill
import com.movil.app_minerva.presentation.common.formato
import com.movil.app_minerva.presentation.common.soles
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OverlineTextStyle
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh

@Composable
fun RecepcionConfirmadaScreen(viewModel: ValidacionViewModel, onNuevaValidacion: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recepcion = uiState.recepcion ?: run {
        LoadingScreen()
        return
    }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionCard(espaciado = 12.dp) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                IconoCaja(Icons.Default.TaskAlt, tamano = 72.dp)
                MetaBadge("RECEPCIONADO EN AGENCIA", estilo = EstiloBadge.PRIMARIO, icono = Icons.Outlined.Verified)
                Text("Guía de Remisión Emitida", style = MaterialTheme.typography.headlineSmall, color = Charcoal)
                Text(
                    "Comprobante físico y electrónico generado exitosamente en sistema central SUNAT.",
                    style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant, textAlign = TextAlign.Center
                )
            }
            TonalBox(fondo = SurfaceContainerHigh) {
                Text("GUÍA REMITENTE / TRANSPORTISTA Nº", style = OverlineTextStyle, color = OnSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TrackingCodePill(recepcion.guia, fondo = SurfaceContainerHigh, onCopiado = { viewModel.avisar("Guía $it copiada") })
                }
            }
        }

        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.QrCode2, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sticker Termosensible de Carga", style = MaterialTheme.typography.titleSmall, color = Charcoal, modifier = Modifier.weight(1f))
                MetaBadge("Bulto 1 de 1", forma = MaterialTheme.shapes.extraSmall)
            }
            BarcodeView(recepcion.guia.replace("-", "") + "PE", modifier = Modifier.fillMaxWidth())
        }

        SectionCard(espaciado = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = MarvisurPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Detalles de Operación", style = MaterialTheme.typography.titleLarge, color = Charcoal, modifier = Modifier.weight(1f))
                Text("PRE: ${recepcion.codigoPreRegistro}", style = CodeTextStyle, color = Charcoal,
                    modifier = Modifier.background(SurfaceContainerHigh, MaterialTheme.shapes.extraSmall).padding(horizontal = 8.dp, vertical = 4.dp))
            }
            TonalBox {
                RutaResumen(
                    origen = PuntoRuta("Origen", "${recepcion.origen.nombre.removePrefix("Agencia ")} (${recepcion.origen.ciudad})", extra = "Sede Principal"),
                    destino = PuntoRuta("Destino", "${recepcion.destino.nombre.removePrefix("Agencia ")} (${recepcion.destino.ciudad})", extra = recepcion.tiempoTransito)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DatoTile("Peso Verificado", "${recepcion.pesoVerificadoKg.formato(2)} kg", detalle = recepcion.bascula,
                    icono = Icons.Default.Scale, modifier = Modifier.weight(1f))
                DatoTile("Flete Cobrado", recepcion.fleteCobrado.soles(), detalle = recepcion.formaPago,
                    icono = Icons.Default.Payments, colorValor = MarvisurPrimary, modifier = Modifier.weight(1f))
            }
            TonalBox {
                DatosItem("Asesor de ventanilla:", recepcion.asesor, icono = Icons.Default.Badge)
                DatosItem("Sello de tiempo:", recepcion.fechaHora, icono = Icons.Default.Schedule)
            }
        }

        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FotoPlaceholder("Recepción", alto = 80.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("EVIDENCIA FOTOGRÁFICA", style = OverlineTextStyle, color = MarvisurPrimary)
                    }
                    Text("Captura de recepción almacenada en el manifiesto digital. Estado: Conforme sin roturas.",
                        style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
            }
        }

        PrimaryButton(
            texto = "IMPRIMIR COMPROBANTE Y STICKER",
            icono = Icons.Default.Print,
            onClick = { viewModel.avisar("Enviando comprobante y sticker a la impresora térmica...") }
        )
        TonalButton(
            texto = "COMPARTIR CONSTANCIA DIGITAL",
            icono = Icons.Default.Share,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val texto = "Expreso Marvisur - Guía ${recepcion.guia}\n" +
                    "${recepcion.origen.nombreCorto} ➔ ${recepcion.destino.nombreCorto}\n" +
                    "Peso: ${recepcion.pesoVerificadoKg.formato(2)} kg • Flete: ${recepcion.fleteCobrado.soles()}"
                context.startActivity(
                    Intent.createChooser(
                        Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texto),
                        "Compartir constancia"
                    )
                )
            }
        )
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TextActionButton("NUEVA VALIDACIÓN / SIGUIENTE CLIENTE", onClick = {
                viewModel.nuevaValidacion()
                onNuevaValidacion()
            }, icono = Icons.Default.PersonAdd)
        }
    }
}
