package com.movil.app_minerva.presentation.screens.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.domain.model.RolUsuario
import com.movil.app_minerva.domain.model.TipoDocumento
import com.movil.app_minerva.domain.model.Usuario
import com.movil.app_minerva.presentation.common.CampoEtiqueta
import com.movil.app_minerva.presentation.common.EstiloSegmento
import com.movil.app_minerva.presentation.common.InfoBanner
import com.movil.app_minerva.presentation.common.MarvisurLogo
import com.movil.app_minerva.presentation.common.MarvisurTextField
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.OpcionSegmento
import com.movil.app_minerva.presentation.common.PrimaryButton
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.SegmentedSelector
import com.movil.app_minerva.presentation.common.TextActionButton
import com.movil.app_minerva.presentation.common.TipoBanner
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer
import com.movil.app_minerva.ui.theme.OnSurfaceVariant
import com.movil.app_minerva.ui.theme.OutlineVariant
import com.movil.app_minerva.ui.theme.SurfaceContainer
import com.movil.app_minerva.ui.theme.SurfaceContainerHigh

@Composable
fun LoginScreen(
    onLoginExitoso: (Usuario) -> Unit,
    onRegistro: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MarvisurLogo(tamanoIcono = 48.dp)
        MetaBadge("SISTEMA INTEGRADO DE ENVÍOS", conPunto = true)
        Text(
            "Bienvenido a Expreso Marvisur",
            style = MaterialTheme.typography.headlineMedium,
            color = Charcoal,
            textAlign = TextAlign.Center
        )
        Text(
            "Ingresa con tu cuenta de Cliente o Asesor de Agencia",
            style = MaterialTheme.typography.bodyLarge,
            color = OnSurfaceVariant,
            textAlign = TextAlign.Center
        )

        SectionCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp), espaciado = 16.dp) {
            SegmentedSelector(
                opciones = listOf(
                    OpcionSegmento(RolUsuario.CLIENTE, "Cliente", Icons.Default.Person),
                    OpcionSegmento(RolUsuario.ASESOR, "Asesor de Agencia", Icons.Default.Badge)
                ),
                seleccionado = uiState.rol,
                onSeleccion = viewModel::onRolChange,
                estilo = EstiloSegmento.RELLENO
            )

            MarvisurTextField(
                value = uiState.usuario,
                onValueChange = viewModel::onUsuarioChange,
                label = "Usuario",
                ayuda = "DNI / RUC / Correo",
                placeholder = "Nº de documento o correo",
                leadingIcon = Icons.Default.Badge,
                keyboardType = if (uiState.tipoDocumento == TipoDocumento.EMAIL) KeyboardType.Email else KeyboardType.Number
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CampoEtiqueta("Contraseña", modifier = Modifier.weight(1f))
                    Text("¿Olvidaste tu clave?", style = MaterialTheme.typography.labelMedium, color = MarvisurPrimary)
                }
                MarvisurTextField(
                    value = uiState.clave,
                    onValueChange = viewModel::onClaveChange,
                    placeholder = "Ingresa tu contraseña",
                    leadingIcon = Icons.Default.Lock,
                    visualTransformation = if (uiState.claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardType = KeyboardType.Password,
                    trailingContent = {
                        IconButton(onClick = viewModel::onToggleClave) {
                            Icon(
                                if (uiState.claveVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Mostrar contraseña",
                                tint = OnSurfaceVariant
                            )
                        }
                    }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tipo doc:", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
                listOf(TipoDocumento.DNI, TipoDocumento.RUC, TipoDocumento.EMAIL).forEach { tipo ->
                    FilterChip(
                        selected = uiState.tipoDocumento == tipo,
                        onClick = { viewModel.onTipoDocumentoChange(tipo) },
                        label = { Text(if (tipo.longitud > 0) "${tipo.etiqueta} (${tipo.longitud})" else tipo.etiqueta) },
                        shape = MaterialTheme.shapes.extraSmall,
                        border = null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SurfaceContainerHigh,
                            labelColor = Charcoal,
                            selectedContainerColor = Charcoal,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (uiState.error != null) {
                InfoBanner(uiState.error!!, tipo = TipoBanner.ERROR)
            }

            PrimaryButton(
                texto = "Iniciar sesión",
                iconoFinal = Icons.AutoMirrored.Filled.ArrowForward,
                loading = uiState.isLoading,
                color = MarvisurPrimaryContainer,
                onClick = { viewModel.login(onLoginExitoso) }
            )

            Column(
                Modifier.fillMaxWidth().background(SurfaceContainer, MaterialTheme.shapes.small).padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("¿No tienes cuenta?", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant)
                TextActionButton("Regístrate aquí", onClick = onRegistro, icono = Icons.Default.HowToReg)
            }
        }

        InfoBanner(
            titulo = "Acceso Seguro Marvisur",
            texto = "Acceso unificado para clientes y personal de agencia autorizada.",
            icono = Icons.Outlined.Shield
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Rutas Costa, Sierra y Selva", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(5.dp).background(OutlineVariant, CircleShape))
            Spacer(Modifier.width(12.dp))
            Icon(Icons.Default.QrCode2, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Rastreo 24/7", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
    }
}
