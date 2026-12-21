package edu.bonetfrancisco.appdummy.data.datasource.remote

import edu.bonetfrancisco.appdummy.data.datasource.remote.dto.toLibro
import edu.bonetfrancisco.appdummy.data.datasource.remote.dto.toLibros

class RemoteDataSource(private val servicio: OpenLibraryApiService) {
    suspend fun buscarPorTitulo(titulo: String) = servicio.buscarPorTitulo(titulo).toLibros()

    suspend fun buscarPorIsbn(isbn: String) =
        servicio.buscarPorIsbn("isbn:$isbn").docs.orEmpty().firstNotNullOfOrNull { it.toLibro(isbn) }
}
