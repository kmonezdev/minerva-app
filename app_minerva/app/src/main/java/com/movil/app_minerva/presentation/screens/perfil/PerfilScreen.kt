package com.movil.app_minerva.presentation.screens.perfil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.domain.model.RolUsuario
import com.movil.app_minerva.presentation.common.DatosItem
import com.movil.app_minerva.presentation.common.EstiloBadge
import com.movil.app_minerva.presentation.common.IconoCaja
import com.movil.app_minerva.presentation.common.MetaBadge
import com.movil.app_minerva.presentation.common.SecondaryButton
import com.movil.app_minerva.presentation.common.SectionCard
import com.movil.app_minerva.presentation.common.telefonoFormateado
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurPrimaryContainer
import androidx.compose.material.icons.filled.Person

@Composable
fun PerfilScreen(onLogout: () -> Unit, viewModel: PerfilViewModel = hiltViewModel()) {
    val usuario by viewModel.usuario.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionCard {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IconoCaja(Icons.Default.Person, fondo = MarvisurPrimaryContainer, tint = Color.White, tamano = 72.dp)
                Text(usuario?.nombres ?: "Invitado", style = MaterialTheme.typography.headlineSmall, color = Charcoal)
                MetaBadge(
                    if (usuario?.rol == RolUsuario.ASESOR) "Asesor de Agencia" else "Cliente Particular",
                    estilo = EstiloBadge.SUAVE,
                    icono = Icons.Outlined.Verified
                )
            }
        }
        usuario?.let { u ->
            SectionCard(espaciado = 14.dp) {
                DatosItem("Documento", "${u.tipoDocumento.etiqueta} ${u.documentoEnmascarado}", icono = Icons.Default.Badge)
                DatosItem("Correo", u.correo, icono = Icons.Default.AlternateEmail)
                DatosItem("Teléfono", "+51 ${u.telefono.telefonoFormateado()}", icono = Icons.Default.Phone)
                if (u.agencia != null) DatosItem("Agencia", "${u.agencia} (${u.ventanilla.orEmpty()})", icono = Icons.Default.Store)
            }
        }
        SecondaryButton("Cerrar sesión", onClick = {
            viewModel.logout()
            onLogout()
        }, icono = Icons.AutoMirrored.Filled.Logout)
    }
}
