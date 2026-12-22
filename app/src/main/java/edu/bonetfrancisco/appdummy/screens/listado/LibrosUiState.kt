package edu.bonetfrancisco.appdummy.screens.listado

import edu.bonetfrancisco.appdummy.data.model.Libro

sealed class LibrosUiState {
    data object Cargando : LibrosUiState()
    data class Exito(
        val libros: List<Libro>,
        val busqueda: String = "",
        val autorSeleccionado: String = "Todos",
        val autoresDisponibles: List<String> = emptyList()
    ) : LibrosUiState() {
        val autores = listOf("Todos") + autoresDisponibles
        val librosFiltrados = if (autorSeleccionado == "Todos") libros
            else libros.filter { it.autor == autorSeleccionado }
    }

    data class Error(val mensaje: String) : LibrosUiState()
}

sealed class LibrosEvento {
    data class MostrarSnackbar(val mensaje: String) : LibrosEvento()
}
