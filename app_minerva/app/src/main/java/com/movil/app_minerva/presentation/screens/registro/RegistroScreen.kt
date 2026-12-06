package com.movil.app_minerva.presentation.screens.registro

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.domain.model.TipoDocumento
import com.movil.app_minerva.presentation.common.CampoEtiqueta
import com.movil.app_minerva.presentation.common.InfoBanner
import com.movil.app_minerva.presentation.common.MarvisurTextField
import com.movil.app_minerva.presentation.common.OpcionSegmento
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.SegmentedSelector
import com.movil.app_minerva.presentation.common.TextActionButton
import com.movil.app_minerva.presentation.common.TonalBox
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.CodeTextStyle
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OverlineTextStyle
import com.movil.app_minerva.ui.theme.SuccessEmerald
import com.movil.app_minerva.ui.theme.SurfaceContainer
import com.movil.app_minerva.ui.theme.SurfaceContainerLow

@Composable
fun RegistroScreen(
    onBack: () -> Unit,
    onRegistrado: () -> Unit,
    viewModel: RegistroViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(
                onClick = onBack,
                shape = MaterialTheme.shapes.large,
                colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = SurfaceContainer),
                modifier = Modifier.size(52.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Charcoal)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text("EXPRESO MARVISUR", style = OverlineTextStyle, color = MarvisurPrimary)
                Text("Crear cuenta de cliente", style = MaterialTheme.typography.headlineMedium, color = Charcoal)
            }
        }

        TonalBox(padding = 16.dp) {
            Text(
                "Regístrate para generar pre-registros y cotizar tus envíos a todo el Perú de forma rápida y segura.",
                style = MaterialTheme.typography.bodyLarge,
                color = OnSurfaceVariant
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CampoEtiqueta("Tipo de documento", requerido = true, ayuda = "Identificación SUNAT")
            SegmentedSelector(
                opciones = listOf(
                    OpcionSegmento(TipoDocumento.DNI, "DNI (Persona)", Icons.Default.Badge),
                    OpcionSegmento(TipoDocumento.RUC, "RUC (Empresa)", Icons.Default.Business)
                ),
                seleccionado = uiState.tipoDocumento,
                onSeleccion = viewModel::onTipoDocumentoChange
            )
        }

        MarvisurTextField(
            value = uiState.numeroDocumento,
            onValueChange = viewModel::onDocumentoChange,
            label = "Número de documento",
            requerido = true,
            placeholder = if (uiState.tipoDocumento == TipoDocumento.DNI) "8 dígitos" else "11 dígitos",
            leadingIcon = Icons.Default.Pin,
            keyboardType = KeyboardType.Number,
            errorText = uiState.errorDocumento,
            textStyle = CodeTextStyle.copy(fontSize = MaterialTheme.typography.bodyLarge.fontSize)
        )

        MarvisurTextField(
            value = uiState.nombres,
            onValueChange = viewModel::onNombresChange,
            label = if (uiState.tipoDocumento == TipoDocumento.RUC) "Razón social" else "Nombres y apellidos",
            requerido = true,
            placeholder = if (uiState.tipoDocumento == TipoDocumento.RUC) "Ej. Comercial Andina S.A.C." else "Ej. Carlos Ramos Pérez",
            leadingIcon = Icons.Default.Person,
            errorText = uiState.errorNombres
        )

        MarvisurTextField(
            value = uiState.correo,
            onValueChange = viewModel::onCorreoChange,
            label = "Correo electrónico",
            requerido = true,
            placeholder = "ejemplo@correo.com",
            leadingIcon = Icons.Default.AlternateEmail,
            keyboardType = KeyboardType.Email,
            errorText = uiState.errorCorreo
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CampoEtiqueta("Teléfono móvil", requerido = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Row(
                    Modifier.height(56.dp).background(SurfaceContainer, MaterialTheme.shapes.small).padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("PE", style = CodeTextStyle, color = MarvisurPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("+51", style = CodeTextStyle, color = Charcoal)
                }
                MarvisurTextField(
                    value = uiState.telefono,
                    onValueChange = viewModel::onTelefonoChange,
                    placeholder = "987 654 321",
                    leadingIcon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone,
                    errorText = uiState.errorTelefono,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        MarvisurTextField(
            value = uiState.clave,
            onValueChange = viewModel::onClaveChange,
            label = "Contraseña",
            requerido = true,
            placeholder = "••••••••",
            leadingIcon = Icons.Default.Lock,
            keyboardType = KeyboardType.Password,
            visualTransformation = if (uiState.claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingContent = {
                IconButton(onClick = viewModel::onToggleClave) {
                    Icon(if (uiState.claveVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Mostrar contraseña", tint = OnSurfaceVariant)
                }
            }
        )

        TonalBox {
            Text("Requisitos de seguridad:", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
            RequisitoClave("Mínimo 6 caracteres", uiState.claveLongitudOk)
            RequisitoClave("Al menos un número o símbolo", uiState.claveSimboloOk)
        }

        Row(
            Modifier.fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(SurfaceContainerLow)
                .toggleable(
                    value = uiState.aceptaTerminos,
                    role = Role.Checkbox,
                    onValueChange = viewModel::onTerminosChange
                )
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = uiState.aceptaTerminos,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(checkedColor = MarvisurPrimary)
            )
            Text(
                buildAnnotatedString {
                    append("He leído y acepto los ")
                    withStyle(SpanStyle(color = MarvisurPrimary, textDecoration = TextDecoration.Underline)) { append("Términos y Condiciones") }
                    append(" y la ")
                    withStyle(SpanStyle(color = MarvisurPrimary, textDecoration = TextDecoration.Underline)) { append("Política de Privacidad") }
                    append(" de Expreso Marvisur.")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Charcoal
            )
        }

        if (uiState.intentoEnviar && !uiState.aceptaTerminos) {
            InfoBanner("Debes aceptar los términos para continuar.", tipo = com.movil.app_minerva.presentation.common.TipoBanner.ERROR)
        }

        PrimaryButton(
            texto = "Registrarse",
            icono = Icons.Default.PersonAdd,
            color = MarvisurPrimaryContainer,
            loading = uiState.isLoading,
            onClick = { viewModel.registrar(onRegistrado) }
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text("¿Ya tienes una cuenta?", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant)
            TextActionButton("Inicia sesión", onClick = onBack)
        }
    }
}

@Composable
private fun RequisitoClave(texto: String, cumplido: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            if (cumplido) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (cumplido) SuccessEmerald else OnSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(texto, style = MaterialTheme.typography.labelMedium, color = if (cumplido) SuccessEmerald else OnSurfaceVariant)
    }
}
