package com.movil.app_minerva.presentation.screens.preregistro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.domain.model.EstadoEnvio
import com.movil.app_minerva.presentation.common.ErrorScreen
import com.movil.app_minerva.presentation.common.InfoBanner
import com.movil.app_minerva.presentation.common.LoadingScreen
import com.movil.app_minerva.presentation.common.TipoBanner
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.OnSurfaceVariant

@Composable
fun MiPreRegistroScreen(viewModel: MiPreRegistroViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pre = uiState.preRegistro

    when {
        uiState.isLoading -> LoadingScreen("Cargando pre-registro...")
        uiState.error != null -> ErrorScreen(uiState.error!!, onReintentar = viewModel::cargar)
        pre != null -> Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text("Mi pre-registro", style = MaterialTheme.typography.headlineMedium, color = Charcoal)
                Text(pre.generadoEl, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
            if (pre.estado != EstadoEnvio.PRE_REGISTRADO) {
                InfoBanner("Este pre-registro ya fue recibido en agencia. Sigue tu envío en la pestaña Seguimiento.", tipo = TipoBanner.ALERTA)
            }
            ComprobantePreRegistro(pre, onAvisar = viewModel::avisar)
        }
    }
}
