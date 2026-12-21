package edu.bonetfrancisco.appdummy.data.datasource.remote.dto

import edu.bonetfrancisco.appdummy.data.model.Libro
import edu.bonetfrancisco.appdummy.utils.Isbn

fun LibroDto.toLibro(isbnConsultado: String? = null): Libro? {
    val id = key?.takeIf { it.isNotBlank() } ?: return null
    val titulo = title?.takeIf { it.isNotBlank() } ?: return null
    val isbn = isbnConsultado ?: isbns.orEmpty().firstOrNull(Isbn::esValido13).orEmpty()
    val cover = when {
        portada != null -> "https://covers.openlibrary.org/b/id/$portada-L.jpg"
        isbn.isNotEmpty() -> "https://covers.openlibrary.org/b/isbn/$isbn-L.jpg"
        else -> ""
    }
    return Libro(id, titulo, autores.orEmpty().joinToString(", "), year, isbn, cover)
}

fun BusquedaResponseDto.toLibros(): List<Libro> = docs.orEmpty().mapNotNull { it.toLibro() }
