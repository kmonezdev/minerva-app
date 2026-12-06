package com.movil.app_minerva.presentation.screens.evidencia

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.presentation.common.EstiloBadge
import com.movil.app_minerva.presentation.common.EvidenciaItem
import com.movil.app_minerva.presentation.common.IconoCaja
import com.movil.app_minerva.presentation.common.LoadingScreen
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.SecondaryButton
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.TonalBox
import com.movil.app_minerva.presentation.common.formato
import com.movil.app_minerva.presentation.navigation.RutasNav
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryFixed
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OverlineTextStyle
import com.movil.app_minerva.ui.theme.SuccessContainer
import com.movil.app_minerva.ui.theme.SuccessEmerald
import com.movil.app_minerva.ui.theme.SurfaceContainer
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh

@Composable
fun EvidenciaScreen(onVolver: () -> Unit, viewModel: EvidenciaViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Selector de fotos del sistema: no requiere permisos de almacenamiento.
    val galeria = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(EvidenciaUiState.MAX_SELECCION)
    ) { uris -> viewModel.agregarDesdeGaleria(uris.map { it.toString() }) }
    val abrirGaleria = { galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) }
    val etiquetaCodigo = if (uiState.codigo == RutasNav.CODIGO_BORRADOR) "BORRADOR" else uiState.codigo

    if (uiState.isLoading) {
        LoadingScreen("Cargando evidencias...")
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("FLUJO DE DESPACHO", style = OverlineTextStyle, color = OnSurfaceVariant)
                Text("Evidencia de Carga", style = MaterialTheme.typography.headlineSmall, color = Charcoal)
            }
            MetaBadge("PRE-REG: $etiquetaCodigo", conPunto = true, forma = MaterialTheme.shapes.medium)
        }

        SectionCard {
            Row(verticalAlignment = Alignment.Top) {
                IconoCaja(Icons.Outlined.Verified, fondo = SurfaceContainerHigh, tamano = 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Regla de inspección visual", style = MaterialTheme.typography.titleMedium, color = Charcoal, modifier = Modifier.weight(1f))
                        MetaBadge("Norma MTC", estilo = EstiloBadge.SUAVE, forma = MaterialTheme.shapes.extraSmall)
                    }
                    Text(
                        buildAnnotatedString {
                            append("Adjunta hasta ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("3 fotografías") }
                            append(" nítidas del embalaje o ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("1 video") }
                            append(" de máx. 15s para agilizar el aforo en agencia.")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OpcionCaptura(Icons.Default.PhotoCamera, "Tomar foto", "Próximamente", false, Modifier.weight(1f)) { viewModel.capturaNoDisponible() }
            OpcionCaptura(Icons.Default.Videocam, "Grabar video", "Próximamente", false, Modifier.weight(1f), badge = "15S") { viewModel.capturaNoDisponible() }
            OpcionCaptura(Icons.Default.PhotoLibrary, "Galería", "JPG, PNG o MP4", true, Modifier.weight(1f)) { abrirGaleria() }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Material Adjuntado", style = MaterialTheme.typography.titleMedium, color = Charcoal)
            Spacer(Modifier.width(8.dp))
            MetaBadge("${uiState.fotos} de ${EvidenciaUiState.MAX_FOTOS} fotos", estilo = EstiloBadge.SUAVE)
            Spacer(Modifier.weight(1f))
            Text("${uiState.totalMb.formato(1)} MB de ${EvidenciaUiState.MAX_MB.toInt()} MB",
                style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
        }

        uiState.evidencias.forEachIndexed { i, evidencia ->
            EvidenciaItem(evidencia = evidencia, indice = i + 1, onEliminar = { viewModel.eliminar(evidencia) },
                miniatura = { viewModel.miniatura(evidencia) })
        }

        if (uiState.puedeAgregarFoto) {
            SectionCard(onClick = { abrirGaleria() }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoCaja(Icons.Default.AddAPhoto, fondo = SurfaceContainer, tint = MarvisurPrimary, tamano = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("+ Agregar foto ${uiState.fotos + 1} de ${EvidenciaUiState.MAX_FOTOS}",
                            style = MaterialTheme.typography.titleMedium, color = Charcoal)
                        Text("Sugerido: etiqueta de remitente/destino o fragilidad",
                            style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Charcoal)
                }
            }
        }

        TonalBox(padding = 16.dp, fondo = SurfaceContainer) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = MarvisurPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Recomendaciones de foto para admisión", style = MaterialTheme.typography.titleMedium, color = Charcoal)
            }
            Recomendacion("Rotulado legible:", "DNI/RUC y nombres completos de remitente y destinatario visibles sin reflejos.")
            Recomendacion("Etiquetas de fragilidad:", "Señalética de manipulación (\"Frágil\", \"Hacia arriba\") orientada a la toma.")
            Recomendacion("Embalaje íntegro:", "Sin hendiduras ni roturas previas a la carga para validación del seguro.")
        }

        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCaja(Icons.Default.Link, fondo = SuccessContainer, tint = SuccessEmerald, tamano = 36.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    buildAnnotatedString {
                        append("Evidencia vinculada al código ")
                        withStyle(CodeTextStyle.toSpanStyle()) { append(etiquetaCodigo) }
                    },
                    style = MaterialTheme.typography.bodySmall, color = Charcoal, modifier = Modifier.weight(1f)
                )
                Icon(Icons.Default.DoneAll, contentDescription = null, tint = Charcoal)
            }
        }

        PrimaryButton("Guardar evidencia", onClick = { viewModel.guardar(onVolver) }, icono = Icons.Default.Save, loading = uiState.isGuardando)
        SecondaryButton("Cancelar y volver al formulario", onClick = onVolver)
    }
}

@Composable
private fun OpcionCaptura(
    icono: ImageVector,
    titulo: String,
    detalle: String,
    destacado: Boolean,
    modifier: Modifier = Modifier,
    badge: String? = null,
    onClick: () -> Unit
) {
    SectionCard(modifier = modifier, onClick = onClick, contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp), espaciado = 6.dp) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            IconoCaja(icono, fondo = if (destacado) MarvisurPrimaryFixed else SurfaceContainerHigh,
                tint = if (destacado) MarvisurPrimary else Charcoal, tamano = 52.dp)
            if (badge != null) {
                MetaBadge(badge, estilo = EstiloBadge.PRIMARIO, modifier = Modifier.align(Alignment.TopEnd).offset(y = (-6).dp))
            }
        }
        Text(titulo, style = MaterialTheme.typography.titleSmall, color = Charcoal, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(detalle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun Recomendacion(titulo: String, texto: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(Icons.Default.Check, contentDescription = null, tint = MarvisurPrimary, modifier = Modifier.padding(top = 2.dp).size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Charcoal)) { append(titulo) }
                append(" ")
                append(texto)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceVariant
        )
    }
}
