package com.movil.app_minerva.presentation.screens.preregistro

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.domain.model.ModalidadPago
import com.movil.app_minerva.domain.model.TipoBulto
import com.movil.app_minerva.domain.model.TipoDocumento
import com.movil.app_minerva.presentation.common.BarraProgreso
import com.movil.app_minerva.presentation.common.CampoEtiqueta
import com.movil.app_minerva.presentation.common.DatosItem
import com.movil.app_minerva.presentation.common.EstiloBadge
import com.movil.app_minerva.presentation.common.FotoPlaceholder
import com.movil.app_minerva.presentation.common.IconoCaja
import com.movil.app_minerva.presentation.common.InfoBanner
import com.movil.app_minerva.presentation.common.MarvisurTextField
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.OpcionSegmento
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.SectionHeader
import com.movil.app_minerva.presentation.common.SegmentedSelector
import com.movil.app_minerva.presentation.common.TipoBanner
import com.movil.app_minerva.presentation.common.formato
import com.movil.app_minerva.presentation.common.soles
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CurrencyTextStyle
import com.movil.app_minerva.ui.theme.Error
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryFixed
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OverlineTextStyle
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

@Composable
fun CargaScreen(
    viewModel: PreRegistroViewModel,
    onAdjuntarEvidencia: () -> Unit,
    onGenerado: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val mostrarErrores = uiState.intentoGenerar

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cabecera de paso con corredor confirmado
        SectionCard(espaciado = 10.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MetaBadge("PASO 2 DE 3", estilo = EstiloBadge.SUAVE)
                Spacer(Modifier.width(8.dp))
                Text("Progreso 66%", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant, modifier = Modifier.weight(1f))
                BarraProgreso(0.66f, modifier = Modifier.width(90.dp), alto = 5.dp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCaja(Icons.Default.LocalShipping, fondo = SurfaceContainerHigh, tamano = 36.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("CORREDOR CONFIRMADO", style = OverlineTextStyle, color = OnSurfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(uiState.origen?.ciudad.orEmpty(), style = MaterialTheme.typography.titleMedium, color = Charcoal,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MarvisurPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp).size(18.dp))
                        Text(uiState.destino?.ciudad.orEmpty(), style = MaterialTheme.typography.titleMedium, color = Charcoal,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    }
                }
                MetaBadge(uiState.montoEstimado.soles(), forma = MaterialTheme.shapes.extraSmall)
            }
        }

        if (mostrarErrores && !uiState.paso2Valido) {
            InfoBanner(
                titulo = "Atención requerida",
                texto = "Por favor corrige los campos marcados en rojo antes de continuar.",
                tipo = TipoBanner.ERROR
            )
        }

        // Destinatario
        SectionCard(espaciado = 14.dp) {
            SectionHeader(
                titulo = "Datos del Destinatario",
                subtitulo = "Persona o empresa que retirará en ${uiState.destino?.ciudad.orEmpty()}",
                icono = Icons.Default.Person
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CampoEtiqueta("Tipo de documento")
                SegmentedSelector(
                    opciones = listOf(
                        OpcionSegmento(TipoDocumento.DNI, "DNI (8 dígitos)", Icons.Default.Badge),
                        OpcionSegmento(TipoDocumento.RUC, "RUC (11 dígitos)", Icons.Default.Business)
                    ),
                    seleccionado = uiState.tipoDocumento,
                    onSeleccion = viewModel::onTipoDocumento
                )
            }
            MarvisurTextField(
                value = uiState.numeroDocumento,
                onValueChange = viewModel::onNumeroDocumento,
                label = "Número de Documento (${uiState.tipoDocumento.etiqueta})",
                requerido = true,
                ayuda = "${uiState.numeroDocumento.length}/${uiState.tipoDocumento.longitud} dígitos",
                placeholder = "Número de documento",
                keyboardType = KeyboardType.Number,
                errorText = if (mostrarErrores) uiState.errorDocumento else null
            )
            MarvisurTextField(
                value = uiState.nombres,
                onValueChange = viewModel::onNombres,
                label = "Nombres y Apellidos / Razón Social",
                placeholder = "Ej. María Elena Valdivia Quispe",
                errorText = if (mostrarErrores) uiState.errorNombres else null,
                trailingContent = if (uiState.errorNombres == null) {
                    { Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = OnSurfaceVariant) }
                } else null
            )
            MarvisurTextField(
                value = uiState.telefono,
                onValueChange = viewModel::onTelefono,
                label = "Teléfono de contacto (Notificaciones SMS/WhatsApp)",
                placeholder = "958 123 456",
                keyboardType = KeyboardType.Phone,
                leadingContent = { Text("+51", style = MaterialTheme.typography.labelLarge, color = Charcoal) },
                trailingContent = { Icon(Icons.Default.Phone, contentDescription = null, tint = OnSurfaceVariant) },
                errorText = if (mostrarErrores) uiState.errorTelefono else null
            )
        }

        // Carga
        SectionCard(espaciado = 14.dp) {
            SectionHeader(
                titulo = "Detalle de la Carga",
                subtitulo = "Clasificación, peso y contenido del bulto",
                icono = Icons.Default.Inventory
            )
            CampoEtiqueta("Tipo de bulto")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TipoBulto.entries.forEach { tipo ->
                    TipoBultoOpcion(
                        tipo = tipo,
                        icono = when (tipo) {
                            TipoBulto.SOBRE -> Icons.Default.Email
                            TipoBulto.CAJA -> Icons.Default.Inventory2
                            TipoBulto.PAQUETE -> Icons.Default.Inventory
                        },
                        seleccionado = uiState.tipoBulto == tipo,
                        onClick = { viewModel.onTipoBulto(tipo) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                MarvisurTextField(
                    value = uiState.descripcion,
                    onValueChange = viewModel::onDescripcion,
                    label = "Descripción del contenido",
                    ayuda = if (uiState.carga().fragil) "Frágil" else null,
                    placeholder = "Ej. Documentos comerciales y repuestos de cómputo frágiles",
                    singleLine = false,
                    minLines = 3,
                    errorText = if (mostrarErrores) uiState.errorDescripcion else null
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.carga().fragil) {
                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = Error, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Manipulación delicada", style = MaterialTheme.typography.labelSmall, color = Error)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("${uiState.descripcion.length}/${PreRegistroUiState.MAX_DESCRIPCION}",
                        style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                MarvisurTextField(
                    value = uiState.peso,
                    onValueChange = viewModel::onPeso,
                    label = "Peso estimado",
                    placeholder = "0.0",
                    sufijo = "kg",
                    keyboardType = KeyboardType.Decimal,
                    errorText = if (mostrarErrores) uiState.errorPeso else null,
                    trailingContent = { Icon(Icons.Default.Scale, contentDescription = null, tint = OnSurfaceVariant) },
                    modifier = Modifier.weight(1f)
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CampoEtiqueta("Cálculo Volumétrico")
                    Column(
                        Modifier.fillMaxWidth().height(56.dp).background(SurfaceContainerLow, MaterialTheme.shapes.small).padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("${uiState.largo}×${uiState.ancho}×${uiState.alto} cm", style = MaterialTheme.typography.bodyMedium, color = Charcoal)
                        Text("${uiState.pesoVolumetrico.formato(1)} kg vol", style = MaterialTheme.typography.labelSmall, color = MarvisurPrimary)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MarvisurTextField(uiState.largo, viewModel::onLargo, label = "Largo", sufijo = "cm",
                    keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                MarvisurTextField(uiState.ancho, viewModel::onAncho, label = "Ancho", sufijo = "cm",
                    keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                MarvisurTextField(uiState.alto, viewModel::onAlto, label = "Alto", sufijo = "cm",
                    keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
            }
            CampoEtiqueta("Inspección preliminar de bultos")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FotoPlaceholder("Frontal", modifier = Modifier.weight(1f), alto = 76.dp)
                FotoPlaceholder("Etiqueta", modifier = Modifier.weight(1f), alto = 76.dp)
                Column(
                    Modifier.weight(1f).height(76.dp).clip(MaterialTheme.shapes.small).background(SurfaceContainerLow)
                        .clickable(onClick = onAdjuntarEvidencia),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = OnSurfaceVariant)
                    Text("Foto adicional", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CampoEtiqueta("Modalidad de pago")
                SegmentedSelector(
                    opciones = listOf(
                        OpcionSegmento(ModalidadPago.CONTADO, "Contado", Icons.Default.Payments),
                        OpcionSegmento(ModalidadPago.PAGO_DESTINO, "Pago en Destino", Icons.Default.Storefront)
                    ),
                    seleccionado = uiState.modalidadPago,
                    onSeleccion = viewModel::onModalidadPago
                )
            }
        }

        // Evidencia multimedia
        SectionCard(onClick = onAdjuntarEvidencia) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCaja(Icons.Default.PhotoCamera, tamano = 44.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Adjuntar evidencia multimedia", style = MaterialTheme.typography.titleMedium, color = Charcoal)
                    Text("Fotos / video de la carga para mayor seguridad", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
                IconoCaja(Icons.Default.AttachFile, fondo = SurfaceContainerHigh, tint = Charcoal, tamano = 36.dp)
            }
        }

        // Montos
        SectionCard(espaciado = 10.dp) {
            DatosItem("Seguro de Carga y Rotulado Especial", uiState.seguro.soles(), icono = Icons.Outlined.Shield, estiloValor = CurrencyTextStyle)
            DatosItem("Flete terrestre ${uiState.origen?.ciudad.orEmpty()} - ${uiState.destino?.ciudad.orEmpty()}",
                uiState.fleteEstimado.soles(), estiloValor = CurrencyTextStyle)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Monto Estimado", style = MaterialTheme.typography.titleMedium, color = Charcoal, modifier = Modifier.weight(1f))
                Text(uiState.montoEstimado.soles(), style = CurrencyTextStyle.copy(fontSize = MaterialTheme.typography.headlineMedium.fontSize),
                    color = MarvisurPrimary)
            }
        }

        PrimaryButton(
            texto = "Generar Pre-registro",
            icono = Icons.AutoMirrored.Filled.FactCheck,
            loading = uiState.isLoading,
            onClick = { viewModel.generarPreRegistro(onGenerado) }
        )
        Text(
            "Al continuar, se emitirá una constancia digital con código QR para ventanilla",
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TipoBultoOpcion(
    tipo: TipoBulto,
    icono: ImageVector,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .height(72.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (seleccionado) MarvisurPrimary else SurfaceContainerLow)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icono, contentDescription = null, tint = if (seleccionado) Color.White else Charcoal)
            Text(tipo.etiqueta, style = MaterialTheme.typography.titleSmall, color = if (seleccionado) Color.White else Charcoal)
        }
        if (seleccionado) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(6.dp).size(8.dp)
                    .background(MarvisurPrimaryFixed, RoundedCornerShape(50))
            )
        }
    }
}

