package edu.bonetfrancisco.appdummy.navegacion

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.bonetfrancisco.appdummy.screens.bienvenida.PantallaBienvenida
import edu.bonetfrancisco.appdummy.screens.detalle.DetalleViewModel
import edu.bonetfrancisco.appdummy.screens.detalle.PantallaDetalle
import edu.bonetfrancisco.appdummy.screens.favoritos.PantallaFavoritos
import edu.bonetfrancisco.appdummy.screens.listado.LibrosViewModel
import edu.bonetfrancisco.appdummy.screens.listado.PantallaListado
import edu.bonetfrancisco.appdummy.screens.nuevo.NuevoLibroViewModel
import edu.bonetfrancisco.appdummy.screens.nuevo.PantallaNuevoLibro
import edu.bonetfrancisco.appdummy.screens.permisos.PantallaGestionPermisos

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val libros: LibrosViewModel = viewModel(factory = LibrosViewModel.Factory)
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActiva = when {
        entrada?.destination?.hasRoute<Listado>() == true -> Listado
        entrada?.destination?.hasRoute<Favoritos>() == true -> Favoritos
        else -> null
    }
    val abrirDetalle: (String) -> Unit = { navController.navigate(Detalle(it)) }
    val volver: () -> Unit = { navController.navigateUp() }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (rutaActiva != null) {
                AppDummyBottomBar(rutaActiva) { ruta ->
                    if (ruta != rutaActiva) {
                        navController.navigate(ruta) {
                            popUpTo<Listado> { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Inicio,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding)
        ) {
            composable<Inicio> {
                PantallaBienvenida(onEntrar = {
                    navController.navigate(Listado) {
                        popUpTo<Inicio> { inclusive = true }
                    }
                })
            }
            composable<Listado> {
                PantallaListado(
                    libros,
                    abrirDetalle,
                    onPermisos = { navController.navigate(Permisos) },
                    onNuevoLibro = { navController.navigate(NuevoLibro) }
                )
            }
            composable<NuevoLibro> {
                val nuevo: NuevoLibroViewModel = viewModel(factory = NuevoLibroViewModel.Factory)
                PantallaNuevoLibro(nuevo, onVolver = volver)
            }
            composable<Favoritos> {
                PantallaFavoritos(libros, abrirDetalle)
            }
            composable<Detalle> {
                val detalle: DetalleViewModel = viewModel(factory = DetalleViewModel.Factory)
                PantallaDetalle(detalle, libros::cambiarLeido, libros::cambiarFavorito, volver)
            }
            composable<Permisos> {
                PantallaGestionPermisos(onVolver = volver)
            }
        }
    }
}
