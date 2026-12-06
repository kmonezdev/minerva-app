package com.movil.app_minerva.presentation.screens.gestion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.presentation.common.InfoBanner
import com.movil.app_minerva.presentation.common.LoadingScreen
import com.movil.app_minerva.presentation.common.MarvisurTextField
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.OpcionSegmento
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.RutaHorizontal
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.SegmentedSelector
import com.movil.app_minerva.presentation.common.TipoBanner
import com.movil.app_minerva.presentation.common.TonalBox
import com.movil.app_minerva.presentation.common.estiloBadge
import com.movil.app_minerva.presentation.common.kg
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.OnSurfaceVariant

/** Asesor: despacho de la carga recepcionada, llegada a destino y entrega al consignatario. */
@Composable
fun GestionScreen(viewModel: GestionViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading && uiState.envios.isEmpty()) {
        LoadingScreen("Cargando envíos...")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Despacho y Entrega", style = MaterialTheme.typography.headlineMedium, color = Charcoal)
                    Text("Mueve la carga por cada etapa del recorrido", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant)
                }
                IconButton(onClick = viewModel::cargar) { Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = MarvisurPrimary) }
            }
        }
        item {
            SegmentedSelector(
                opciones = TabGestion.entries.map { OpcionSegmento(it, "${it.etiqueta} (${uiState.conteo(it)})") },
                seleccionado = uiState.tab,
                onSeleccion = viewModel::onTab
            )
        }
        item {
            MarvisurTextField(
                value = uiState.busqueda,
                onValueChange = viewModel::onBusqueda,
                placeholder = "Buscar por guía o destinatario",
                leadingIcon = Icons.Default.Search
            )
        }
        if (uiState.visibles.isEmpty()) {
            item {
                TonalBox(padding = 20.dp) {
                    Text("No hay envíos en \"${uiState.tab.etiqueta}\".", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant)
                }
            }
        }
        items(uiState.visibles, key = { it.guia }) { envio ->
            EnvioGestionItem(envio, accion = accion(uiState.tab), onAccion = { viewModel.abrirAccion(envio) })
        }
    }

    when (val dialogo = uiState.dialogo) {
        is DialogoGestion.Despacho -> DialogoAccion(
            titulo = "Despachar ${dialogo.envio.guia}",
            confirmar = "Despachar",
            habilitado = dialogo.unidad.isNotBlank() && dialogo.placa.isNotBlank() && dialogo.conductor.isNotBlank(),
            guardando = uiState.isGuardando,
            onConfirmar = viewModel::confirmar,
            onCancelar = viewModel::cerrarDialogo
        ) {
            Text("Unidad troncal que lleva la carga a ${dialogo.envio.destino.ciudad}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            MarvisurTextField(dialogo.unidad, { viewModel.onDespacho(unidad = it) }, label = "Unidad", placeholder = "Ej. Tracto T-402", leadingIcon = Icons.Default.LocalShipping)
            MarvisurTextField(dialogo.placa, { viewModel.onDespacho(placa = it) }, label = "Placa", placeholder = "Ej. V7T-824", textStyle = CodeTextStyle)
            MarvisurTextField(dialogo.conductor, { viewModel.onDespacho(conductor = it) }, label = "Conductor", placeholder = "Nombre del piloto", leadingIcon = Icons.Default.Person)
        }

        is DialogoGestion.Llegada -> DialogoAccion(
            titulo = "Registrar llegada",
            confirmar = "Registrar llegada",
            habilitado = true,
            guardando = uiState.isGuardando,
            onConfirmar = viewModel::confirmar,
            onCancelar = viewModel::cerrarDialogo
        ) {
            Text(
                "La guía ${dialogo.envio.guia} quedará disponible para recojo en ${dialogo.envio.destino.nombre}. " +
                    "El consignatario ${dialogo.envio.destinatario.nombres} lo verá como \"Listo para recojo\" en su Seguimiento.",
                style = MaterialTheme.typography.bodyMedium, color = Charcoal
            )
        }

        is DialogoGestion.Entrega -> DialogoAccion(
            titulo = "Entregar ${dialogo.envio.guia}",
            confirmar = "Entregar",
            habilitado = dialogo.documento.isNotBlank() && dialogo.pin.length == 4,
            guardando = uiState.isGuardando,
            onConfirmar = viewModel::confirmar,
            onCancelar = viewModel::cerrarDialogo
        ) {
            Text("Consignatario: ${dialogo.envio.destinatario.nombres}", style = MaterialTheme.typography.titleSmall, color = Charcoal)
            MarvisurTextField(dialogo.documento, { viewModel.onEntrega(documento = it) }, label = "Documento presentado",
                placeholder = "DNI o RUC", leadingIcon = Icons.Default.Badge, keyboardType = KeyboardType.Number)
            MarvisurTextField(dialogo.pin, { viewModel.onEntrega(pin = it) }, label = "Clave PIN de retiro",
                placeholder = "4 dígitos", leadingIcon = Icons.Default.Pin, keyboardType = KeyboardType.NumberPassword, textStyle = CodeTextStyle,
                visualTransformation = PasswordVisualTransformation())
            dialogo.error?.let { InfoBanner(it, tipo = TipoBanner.ERROR) }
        }

        null -> Unit
    }
}

private fun accion(tab: TabGestion): Pair<String, ImageVector> = when (tab) {
    TabGestion.POR_DESPACHAR -> "Despachar" to Icons.Default.LocalShipping
    TabGestion.EN_TRANSITO -> "Registrar llegada" to Icons.Default.Warehouse
    TabGestion.POR_ENTREGAR -> "Entregar" to Icons.Default.TaskAlt
}

@Composable
private fun EnvioGestionItem(envio: Envio, accion: Pair<String, ImageVector>, onAccion: () -> Unit) {
    SectionCard(espaciado = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(envio.guia, style = CodeTextStyle, color = Charcoal, modifier = Modifier.weight(1f))
            MetaBadge(envio.estado.etiqueta, estilo = envio.estado.estiloBadge())
        }
        RutaHorizontal(origen = "${envio.origen.ciudad} (${envio.origen.nombre.removePrefix("Agencia ")})", destino = envio.destino.ciudad)
        TonalBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("${envio.destinatario.nombres} • ${envio.destinatario.tipoDocumento.etiqueta} ${envio.destinatario.numeroDocumento}",
                    style = MaterialTheme.typography.bodySmall, color = Charcoal)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Store, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("${envio.carga.cantidad} ${envio.carga.tipoBulto.etiqueta} • ${envio.carga.pesoKg.kg()} • ${envio.ubicacionActual}",
                    style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
        }
        PrimaryButton(accion.first, onClick = onAccion, icono = accion.second, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun DialogoAccion(
    titulo: String,
    confirmar: String,
    habilitado: Boolean,
    guardando: Boolean,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    contenido: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!guardando) onCancelar() },
        title = { Text(titulo, style = MaterialTheme.typography.titleLarge) },
        text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { contenido() } },
        confirmButton = {
            TextButton(onClick = onConfirmar, enabled = habilitado && !guardando) {
                Text(if (guardando) "Guardando..." else confirmar, color = if (habilitado) MarvisurPrimary else OnSurfaceVariant)
            }
        },
        dismissButton = { TextButton(onClick = onCancelar, enabled = !guardando) { Text("Cancelar", color = Charcoal) } }
    )
}
