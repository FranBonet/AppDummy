package edu.bonetfrancisco.appdummy.screens.listado

import edu.bonetfrancisco.appdummy.data.model.Libro

sealed class LibrosUiState {
    data object Cargando : LibrosUiState()
    data class Exito(
        val libros: List<Libro>,
        val busqueda: String = "",
        val autorSeleccionado: String = "Todos"
    ) : LibrosUiState() {
        val autores = listOf("Todos") + libros.map { it.autor }.distinct().sorted()
        val librosFiltrados = libros.filter {
            (busqueda.isBlank() || it.titulo.contains(busqueda, ignoreCase = true)) &&
                (autorSeleccionado == "Todos" || it.autor == autorSeleccionado)
        }
    }

    data class Error(val mensaje: String) : LibrosUiState()
}

sealed class LibrosEvento {
    data class MostrarSnackbar(val mensaje: String) : LibrosEvento()
}
