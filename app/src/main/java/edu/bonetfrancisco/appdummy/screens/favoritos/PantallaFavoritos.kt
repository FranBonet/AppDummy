package edu.bonetfrancisco.appdummy.screens.favoritos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.bonetfrancisco.appdummy.screens.listado.ItemLibro
import edu.bonetfrancisco.appdummy.screens.listado.LibrosUiState
import edu.bonetfrancisco.appdummy.screens.listado.LibrosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFavoritos(viewModel: LibrosViewModel, onNavegaADetalle: (Int) -> Unit) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("Favoritos") }) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            when (val actual = estado) {
                LibrosUiState.Cargando -> CircularProgressIndicator()
                is LibrosUiState.Error -> Text(actual.mensaje)
                is LibrosUiState.Exito -> {
                    val favoritos = actual.libros.filter { it.esFavorito }
                    if (favoritos.isEmpty()) {
                        Text("No hay libros favoritos")
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(favoritos, key = { it.id }) { libro ->
                                ItemLibro(
                                    libro,
                                    viewModel::cambiarLeido,
                                    viewModel::cambiarFavorito,
                                    onClick = { onNavegaADetalle(libro.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
