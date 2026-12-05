package com.movil.app_minerva.presentation.screens.agencias

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movil.app_minerva.presentation.common.AgenciaItem
import com.movil.app_minerva.presentation.common.InfoBanner
import com.movil.app_minerva.presentation.common.LoadingScreen
import com.movil.app_minerva.presentation.common.TipoBanner
import com.movil.app_minerva.presentation.common.TonalButton
import com.movil.app_minerva.ui.theme.Charcoal
import com.movil.app_minerva.ui.theme.MarvisurPrimary
import com.movil.app_minerva.ui.theme.SurfaceContainer

@Composable
fun AgenciasScreen(viewModel: AgenciasViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    if (uiState.isLoading) {
        LoadingScreen("Cargando agencias...")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Agencias Perú", style = MaterialTheme.typography.headlineMedium, color = Charcoal)
        }
        item {
            InfoBanner(
                "${uiState.agencias.size} sucursales disponibles en costa, sierra y selva.",
                tipo = TipoBanner.MARCA,
                icono = Icons.Default.Store
            )
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (listOf<String?>(null) + uiState.departamentos).forEach { dep ->
                    FilterChip(
                        selected = uiState.departamento == dep,
                        onClick = { viewModel.onDepartamento(dep) },
                        label = { Text(dep ?: "Todas") },
                        shape = MaterialTheme.shapes.extraLarge,
                        border = null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SurfaceContainer,
                            selectedContainerColor = MarvisurPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }
        items(uiState.filtradas, key = { it.id }) { agencia ->
            AgenciaItem(
                agencia = agencia,
                seleccionada = uiState.seleccionada?.id == agencia.id,
                onClick = { viewModel.onSeleccion(agencia) },
                mostrarSeleccion = false
            )
            if (uiState.seleccionada?.id == agencia.id) {
                TonalButton(
                    "Cómo llegar",
                    icono = Icons.Default.Directions,
                    contentColor = MarvisurPrimary,
                    onClick = {
                        val query = Uri.encode("${agencia.direccion}, ${agencia.ciudad}, Perú")
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query")))
                    }
                )
            }
        }
    }
}
