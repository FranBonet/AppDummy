package edu.bonetfrancisco.appdummy.screens.nuevo

import edu.bonetfrancisco.appdummy.data.model.Libro
import edu.bonetfrancisco.appdummy.utils.Isbn

data class NuevoLibroUiState(
    val titulo: String = "",
    val autor: String = "",
    val year: String = "",
    val isbn: String = "",
    val sugerencias: List<Libro> = emptyList(),
    val buscando: Boolean = false,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null,
    val seleccionado: Libro? = null
) {
    val puedeGuardar: Boolean
        get() = titulo.isNotBlank() && autor.isNotBlank() &&
            (isbn.isBlank() || Isbn.esValido13(isbn)) && !buscando && !guardando && !guardado
}
