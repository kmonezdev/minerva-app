package com.movil.app_minerva.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.movil.app_minerva.domain.model.RolUsuario
import com.movil.app_minerva.presentation.screens.agencias.AgenciasScreen
import com.movil.app_minerva.presentation.screens.asesor.AsesorScreen
import com.movil.app_minerva.presentation.screens.cotizador.CotizadorScreen
import com.movil.app_minerva.presentation.screens.detalle.DetalleScreen
import com.movil.app_minerva.presentation.screens.evidencia.EvidenciaScreen
import com.movil.app_minerva.presentation.screens.gestion.GestionScreen
import com.movil.app_minerva.presentation.screens.inicio.InicioScreen
import com.movil.app_minerva.presentation.screens.login.LoginScreen
import com.movil.app_minerva.presentation.screens.mapa.MapaScreen
import com.movil.app_minerva.presentation.screens.perfil.PerfilScreen
import com.movil.app_minerva.presentation.screens.preregistro.CargaScreen
import com.movil.app_minerva.presentation.screens.preregistro.MiPreRegistroScreen
import com.movil.app_minerva.presentation.screens.preregistro.PreRegistroGeneradoScreen
import com.movil.app_minerva.presentation.screens.preregistro.PreRegistroViewModel
import com.movil.app_minerva.presentation.screens.preregistro.RutaScreen
import com.movil.app_minerva.presentation.screens.registro.RegistroScreen
import com.movil.app_minerva.presentation.screens.seguimiento.SeguimientoScreen
import com.movil.app_minerva.presentation.screens.validacion.RecepcionConfirmadaScreen
import com.movil.app_minerva.presentation.screens.validacion.ValidacionViewModel
import com.movil.app_minerva.presentation.screens.validacion.ValidarPreRegistroScreen

@Composable
fun AppNavigation(navController: NavHostController, rutaInicial: String = RutasNav.LOGIN) {
    NavHost(navController = navController, startDestination = rutaInicial) {

        // --- Autenticación ---
        composable(RutasNav.LOGIN) {
            LoginScreen(
                onLoginExitoso = { usuario ->
                    val destino = if (usuario.rol == RolUsuario.ASESOR) RutasNav.ASESOR else RutasNav.INICIO
                    navController.navigate(destino) { popUpTo(RutasNav.LOGIN) { inclusive = true } }
                },
                onRegistro = { navController.navigate(RutasNav.REGISTRO) }
            )
        }
        composable(RutasNav.REGISTRO) {
            RegistroScreen(
                onBack = { navController.popBackStack() },
                onRegistrado = {
                    navController.navigate(RutasNav.INICIO) { popUpTo(RutasNav.LOGIN) { inclusive = true } }
                }
            )
        }

        // --- Cliente ---
        composable(RutasNav.INICIO) {
            InicioScreen(
                onPreRegistro = { navController.navigate(RutasNav.preRegistro()) },
                onCotizador = { navController.navigate(RutasNav.COTIZADOR) { launchSingleTop = true } },
                onSeguimiento = { navController.navigate(RutasNav.seguimiento()) { launchSingleTop = true } },
                onRastrear = { guia -> navController.navigate(RutasNav.detalle(guia)) },
                onAgencias = { navController.navigate(RutasNav.AGENCIAS) { launchSingleTop = true } }
            )
        }
        composable(
            RutasNav.SEGUIMIENTO,
            arguments = listOf(navArgument(RutasNav.ARG_GUIA) { type = NavType.StringType; nullable = true; defaultValue = null })
        ) {
            SeguimientoScreen(
                onDetalle = { guia -> navController.navigate(RutasNav.detalle(guia)) },
                onVerPreRegistro = { codigo -> navController.navigate(RutasNav.miPreRegistro(codigo)) },
                onMapa = { guia -> navController.navigate(RutasNav.mapa(guia)) }
            )
        }
        composable(RutasNav.COTIZADOR) {
            CotizadorScreen(
                onIniciarPreRegistro = { origen, destino, peso, largo, ancho, alto ->
                    navController.navigate(RutasNav.preRegistroDesdeCotizacion(origen, destino, peso, largo, ancho, alto))
                },
                onAdjuntarEvidencia = { navController.navigate(RutasNav.evidencia(RutasNav.CODIGO_BORRADOR)) }
            )
        }
        composable(RutasNav.AGENCIAS) { AgenciasScreen() }
        composable(RutasNav.PERFIL) {
            PerfilScreen(onLogout = {
                navController.navigate(RutasNav.LOGIN) { popUpTo(0) { inclusive = true } }
            })
        }

        // --- Pre-registro (3 pasos, ViewModel compartido) ---
        navigation(
            route = RutasNav.PRE_REGISTRO_FLOW,
            startDestination = RutasNav.PRE_RUTA,
            arguments = listOf(
                navArgument(RutasNav.ARG_ORIGEN) { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument(RutasNav.ARG_DESTINO) { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument(RutasNav.ARG_PESO) { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument(RutasNav.ARG_LARGO) { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument(RutasNav.ARG_ANCHO) { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument(RutasNav.ARG_ALTO) { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) {
            composable(RutasNav.PRE_RUTA) { entry ->
                val viewModel: PreRegistroViewModel = sharedViewModel(entry, navController, RutasNav.PRE_REGISTRO_FLOW)
                RutaScreen(viewModel, onContinuar = { navController.navigate(RutasNav.PRE_CARGA) })
            }
            composable(RutasNav.PRE_CARGA) { entry ->
                val viewModel: PreRegistroViewModel = sharedViewModel(entry, navController, RutasNav.PRE_REGISTRO_FLOW)
                CargaScreen(
                    viewModel,
                    onAdjuntarEvidencia = { navController.navigate(RutasNav.evidencia(RutasNav.CODIGO_BORRADOR)) },
                    onGenerado = {
                        navController.navigate(RutasNav.PRE_GENERADO) { popUpTo(RutasNav.PRE_RUTA) { inclusive = true } }
                    }
                )
            }
            composable(RutasNav.PRE_GENERADO) { entry ->
                val viewModel: PreRegistroViewModel = sharedViewModel(entry, navController, RutasNav.PRE_REGISTRO_FLOW)
                PreRegistroGeneradoScreen(viewModel, onVolverMenu = {
                    navController.navigate(RutasNav.INICIO) { popUpTo(RutasNav.INICIO) { inclusive = true } }
                })
            }
        }

        // --- Asesor ---
        composable(RutasNav.ASESOR) {
            AsesorScreen(
                onIniciarValidacion = { navController.navigate(RutasNav.validacion()) },
                onBuscarCodigo = { codigo -> navController.navigate(RutasNav.validacion(codigo)) },
                onGestionEnvios = { navController.navigate(RutasNav.GESTION) }
            )
        }
        composable(RutasNav.MI_PRE_REGISTRO, arguments = listOf(navArgument(RutasNav.ARG_CODIGO) { type = NavType.StringType })) {
            MiPreRegistroScreen()
        }
        composable(RutasNav.GESTION) {
            GestionScreen()
        }
        navigation(
            route = RutasNav.VALIDACION_FLOW,
            startDestination = RutasNav.VALIDAR,
            arguments = listOf(navArgument(RutasNav.ARG_CODIGO) { type = NavType.StringType; nullable = true; defaultValue = null })
        ) {
            composable(RutasNav.VALIDAR) { entry ->
                val viewModel: ValidacionViewModel = sharedViewModel(entry, navController, RutasNav.VALIDACION_FLOW)
                ValidarPreRegistroScreen(
                    viewModel,
                    onAdjuntarEvidencia = { codigo -> navController.navigate(RutasNav.evidencia(codigo)) },
                    onConfirmado = { navController.navigate(RutasNav.RECEPCION) }
                )
            }
            composable(RutasNav.RECEPCION) { entry ->
                val viewModel: ValidacionViewModel = sharedViewModel(entry, navController, RutasNav.VALIDACION_FLOW)
                RecepcionConfirmadaScreen(viewModel, onNuevaValidacion = {
                    navController.popBackStack(RutasNav.VALIDAR, inclusive = false)
                })
            }
        }

        // --- Detalle / Evidencia / Mapa ---
        composable(RutasNav.EVIDENCIA, arguments = listOf(navArgument(RutasNav.ARG_CODIGO) { type = NavType.StringType })) {
            EvidenciaScreen(onVolver = { navController.popBackStack() })
        }
        composable(RutasNav.DETALLE, arguments = listOf(navArgument(RutasNav.ARG_GUIA) { type = NavType.StringType })) {
            DetalleScreen(onVerMapa = { guia -> navController.navigate(RutasNav.mapa(guia)) })
        }
        composable(RutasNav.MAPA, arguments = listOf(navArgument(RutasNav.ARG_GUIA) { type = NavType.StringType })) {
            MapaScreen(onHojaRuta = { guia ->
                if (!navController.popBackStack(RutasNav.DETALLE, inclusive = false)) {
                    navController.navigate(RutasNav.detalle(guia))
                }
            })
        }
    }
}

/** ViewModel asociado al grafo anidado [rutaGrafo] para compartir estado entre sus pantallas. */
@Composable
private inline fun <reified VM : androidx.lifecycle.ViewModel> sharedViewModel(
    entry: NavBackStackEntry,
    navController: NavHostController,
    rutaGrafo: String
): VM {
    val parentEntry = remember(entry) { navController.getBackStackEntry(rutaGrafo) }
    return hiltViewModel(parentEntry)
}
