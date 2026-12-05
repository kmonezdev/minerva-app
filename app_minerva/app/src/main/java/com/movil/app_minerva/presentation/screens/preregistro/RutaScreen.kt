package com.movil.app_minerva.presentation.screens.preregistro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.domain.model.Agencia
import com.movil.app_minerva.presentation.common.AgenciaItem
import com.movil.app_minerva.presentation.common.CampoEtiqueta
import com.movil.app_minerva.presentation.common.DatoTile
import com.movil.app_minerva.presentation.common.DropdownSelector
import com.movil.app_minerva.presentation.common.InfoBanner
import com.movil.app_minerva.presentation.common.LoadingScreen
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.PuntoRuta
import com.movil.app_minerva.presentation.common.RutaResumen
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.SectionHeader
import com.movil.app_minerva.presentation.common.StepProgress
import com.movil.app_minerva.presentation.common.TipoBanner
import com.movil.app_minerva.presentation.common.TonalButton
import com.movil.app_minerva.presentation.common.soles
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CurrencyTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh

val PASOS_PRE_REGISTRO = listOf("Ruta", "Remitente & Consignatario", "Encomienda")

@Composable
fun RutaScreen(viewModel: PreRegistroViewModel, onContinuar: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading && uiState.agencias.isEmpty()) {
        LoadingScreen("Cargando red de agencias...")
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StepProgress(pasoActual = 1, etiquetas = PASOS_PRE_REGISTRO, titulo = "Selección de Ruta", estado = "ACTIVO")

        InfoBanner(
            titulo = "Red Interprovincial Directa",
            texto = "Despachos diarios monitoreados por GPS en corredores Panamericana y Sur Andino.",
            tipo = TipoBanner.MARCA,
            icono = Icons.Default.Hub
        )

        PuntoAgenciasCard(
            titulo = "Punto de Origen",
            subtitulo = "¿Dónde entregarás el paquete?",
            icono = Icons.Default.RadioButtonChecked,
            etiquetaDepartamento = "Departamento de Envío",
            departamentos = uiState.departamentos,
            departamento = uiState.departamentoOrigen,
            onDepartamento = viewModel::onDepartamentoOrigen,
            agencias = uiState.agenciasOrigen,
            seleccionada = uiState.origen,
            onAgencia = viewModel::onOrigen
        )

        PuntoAgenciasCard(
            titulo = "Punto de Destino",
            subtitulo = "¿Dónde retirará la carga el consignatario?",
            icono = Icons.Default.LocationOn,
            etiquetaDepartamento = "Departamento de Recepción",
            departamentos = uiState.departamentos,
            departamento = uiState.departamentoDestino,
            onDepartamento = viewModel::onDepartamentoDestino,
            agencias = uiState.agenciasDestino,
            seleccionada = uiState.destino,
            onAgencia = viewModel::onDestino
        )

        TonalButton(
            texto = if (uiState.rutaConfirmada) "Ruta confirmada" else "Confirmar ruta",
            icono = Icons.Default.SwapHoriz,
            onClick = viewModel::confirmarRuta,
            modifier = Modifier.fillMaxWidth()
        )

        val origen = uiState.origen
        val destino = uiState.destino
        if (uiState.rutaConfirmada && origen != null && destino != null) {
            SectionCard {
                SectionHeader(
                    titulo = "Resumen de Ruta Confirmada",
                    subtitulo = "Trazabilidad Asignada • ${destino.region.ifBlank { "Troncal" }}",
                    colorSubtitulo = MarvisurPrimary,
                    icono = Icons.Default.LocalShipping,
                    iconoFondo = MarvisurPrimaryContainer.copy(alpha = 0.15f),
                    trailing = { Icon(Icons.Outlined.Verified, contentDescription = null, tint = MarvisurPrimary) }
                )
                RutaResumen(
                    origen = PuntoRuta("Agencia emisora (origen)", "${origen.nombre} - ${origen.ciudad}", origen.direccion),
                    destino = PuntoRuta("Agencia receptora (destino)", "${destino.nombre} - ${destino.ciudad}", destino.direccion)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DatoTile("Tiempo en Tránsito", "24 - 48 horas", icono = Icons.Default.Timer, modifier = Modifier.weight(1f),
                        estiloValor = MaterialTheme.typography.titleSmall)
                    DatoTile("Seguro Incluido", "Cobertura total", icono = Icons.Outlined.Shield, modifier = Modifier.weight(1f),
                        estiloValor = MaterialTheme.typography.titleSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Tarifa mínima de ruta:", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant, modifier = Modifier.weight(1f))
                    Text(PreRegistroUiState.TARIFA_MINIMA.soles(), style = CurrencyTextStyle, color = MarvisurPrimary)
                }
            }
        }

        PrimaryButton(
            texto = "Continuar con Datos de Carga",
            iconoFinal = Icons.AutoMirrored.Filled.ArrowForward,
            enabled = uiState.rutaConfirmada,
            onClick = onContinuar
        )
        Text(
            "Siguiente: Especificaciones de paquetes, remitente y consignatario",
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun PuntoAgenciasCard(
    titulo: String,
    subtitulo: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    etiquetaDepartamento: String,
    departamentos: List<String>,
    departamento: String?,
    onDepartamento: (String) -> Unit,
    agencias: List<Agencia>,
    seleccionada: Agencia?,
    onAgencia: (Agencia) -> Unit
) {
    SectionCard {
        SectionHeader(
            titulo = titulo,
            subtitulo = subtitulo,
            icono = icono,
            iconoFondo = SurfaceContainerHigh,
            trailing = { seleccionada?.region?.let { MetaBadge(it) } }
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CampoEtiqueta(etiquetaDepartamento)
            DropdownSelector(
                opciones = departamentos,
                seleccionado = departamento,
                onSeleccion = onDepartamento,
                etiqueta = { if (it == "Lima") "Lima (Capital)" else it }
            )
        }
        Text("Agencias disponibles en ${departamento.orEmpty()}", style = MaterialTheme.typography.titleSmall, color = Charcoal)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            agencias.forEach { agencia ->
                AgenciaItem(agencia = agencia, seleccionada = agencia.id == seleccionada?.id, onClick = { onAgencia(agencia) })
            }
        }
    }
}

