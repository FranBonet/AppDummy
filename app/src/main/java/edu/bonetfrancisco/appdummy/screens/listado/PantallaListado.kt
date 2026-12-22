package edu.bonetfrancisco.appdummy.screens.listado

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.Icons
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import edu.bonetfrancisco.appdummy.screens.componentes.BannerSinConexion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaListado(
    viewModel: LibrosViewModel,
    onNavegaADetalle: (String) -> Unit,
    onPermisos: () -> Unit,
    onNuevoLibro: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val hayConexion by viewModel.hayConexion.collectAsStateWithLifecycle()
    val sincronizando by viewModel.estaSincronizando.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.eventos.collect { evento ->
                when (evento) {
                    is LibrosEvento.MostrarSnackbar -> snackbar.showSnackbar(evento.mensaje)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevoLibro) {
                Icon(Icons.Default.Add, contentDescription = "Añadir libro")
            }
        },
        topBar = {
            TopAppBar(
                title = { Text("AppDummy") },
                actions = {
                    IconButton(onClick = onPermisos) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Permisos")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(Modifier.padding(paddingValues).fillMaxSize()) {
            if (!hayConexion) BannerSinConexion()
            PullToRefreshBox(
                isRefreshing = sincronizando,
                onRefresh = { viewModel.sincronizar(forzar = true) },
                modifier = Modifier.weight(1f)
            ) {
                val contenido = Modifier.fillMaxSize()
                when (val actual = estado) {
                    LibrosUiState.Cargando -> Box(contenido, contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    is LibrosUiState.Error -> Box(contenido, contentAlignment = Alignment.Center) {
                        Text(actual.mensaje)
                    }
                    is LibrosUiState.Exito -> ListadoExito(actual, viewModel, onNavegaADetalle, contenido)
                }
            }
        }
    }
}

@Composable
private fun ListadoExito(
    estado: LibrosUiState.Exito,
    viewModel: LibrosViewModel,
    onNavegaADetalle: (String) -> Unit,
    modifier: Modifier
) {
    val busqueda = estado.busqueda
    val librosFiltrados = estado.librosFiltrados
    Column(modifier) {
        // 1. Barra de búsqueda con botón animado para borrar el texto
        OutlinedTextField(
            value = busqueda,
            onValueChange = viewModel::buscar,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Buscar libros...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                AnimatedVisibility(visible = busqueda.isNotEmpty()) {
                    IconButton(onClick = { viewModel.buscar("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Borrar búsqueda")
                    }
                }
            },
            singleLine = true
        )

        // 2. Carrusel horizontal de Chips para filtrar por autor
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            items(estado.autores) { autor ->
                FilterChip(
                    selected = autor == estado.autorSeleccionado,
                    onClick = { viewModel.filtrarPorAutor(autor) },
                    label = { Text(autor) }
                )
            }
        }

        // 3. Resultado del filtrado: estado vacío o cuadrícula de 2 columnas
        if (librosFiltrados.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SearchOff,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Sin resultados para \"$busqueda\"",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                contentPadding = PaddingValues(horizontal = 8.dp),
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(librosFiltrados, key = { it.id }) { libro ->
                    ItemLibro(
                        libro = libro,
                        onToggleLeido = viewModel::cambiarLeido,
                        onToggleFavorito = viewModel::cambiarFavorito,
                        onClick = { onNavegaADetalle(libro.id) }
                    )
                }
            }
        }
    }
}
