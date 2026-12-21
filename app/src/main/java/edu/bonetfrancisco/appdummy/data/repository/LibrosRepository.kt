package edu.bonetfrancisco.appdummy.data.repository

import edu.bonetfrancisco.appdummy.data.datasource.local.LocalDataSource
import edu.bonetfrancisco.appdummy.data.datasource.remote.RemoteDataSource
import edu.bonetfrancisco.appdummy.data.model.Libro
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.onStart
import retrofit2.HttpException
import java.io.IOException

class LibrosRepository(
    private val local: LocalDataSource,
    private val remoto: RemoteDataSource
) {
    private val librosIniciales = listOf(
        Libro(
            id = "local-1",
            titulo = "Proyecto Hail Mary",
            autor = "Andy Weir",
            year = 2021,
            isbn = "9788418037016",
            cover = "https://covers.openlibrary.org/b/isbn/9788418037016-L.jpg",
            esFavorito = true,
            leido = false
        ),
        Libro(
            id = "local-2",
            titulo = "Juego de tronos",
            autor = "George R.R. Martin",
            year = 1996,
            isbn = "9780307951182",
            cover = "https://covers.openlibrary.org/b/isbn/9780307951182-L.jpg",
            esFavorito = true,
            leido = true
        ),
        Libro(
            id = "local-3",
            titulo = "Festín de cuervos",
            autor = "George R.R. Martin",
            year = 2005,
            isbn = "9780307951212",
            cover = "",
            esFavorito = false,
            leido = false
        ),
        Libro(
            id = "local-4",
            titulo = "Cementerio de Animales",
            autor = "Stephen King",
            year = 1983,
            isbn = "9788401499845",
            cover = "",
            esFavorito = false,
            leido = true
        ),
        Libro(
            id = "local-5",
            titulo = "El juego de Ender",
            autor = "Orson Scott Card",
            year = 1985,
            isbn = "9788498720068",
            cover = "",
            esFavorito = false,
            leido = true
        )
    )

    fun observarTodos() = local.observarTodos().onStart { local.insertarIniciales(librosIniciales) }
    fun observarFavoritos() = local.observarFavoritos()
    fun observarPorId(id: String) = local.observarPorId(id)
    suspend fun cambiarFavorito(id: String) = local.cambiarFavorito(id)
    suspend fun cambiarLeido(id: String) = local.cambiarLeido(id)
    suspend fun guardar(libro: Libro) = local.guardar(libro)

    suspend fun buscarPorTitulo(titulo: String) = consultarRed { remoto.buscarPorTitulo(titulo) }
    suspend fun buscarPorIsbn(isbn: String) = consultarRed { remoto.buscarPorIsbn(isbn) }

    private suspend fun <T> consultarRed(consulta: suspend () -> T): Result<T> = try {
        Result.success(consulta())
    } catch (error: CancellationException) {
        throw error
    } catch (error: IOException) {
        Result.failure(IOException("No se pudo conectar con Open Library", error))
    } catch (error: HttpException) {
        val mensaje = when (error.code()) {
            403 -> "Open Library ha rechazado la petición"
            404 -> "Open Library no ha encontrado el recurso"
            429 -> "Se ha alcanzado el límite de peticiones. Inténtalo más tarde"
            else -> "Error de Open Library (HTTP ${error.code()})"
        }
        Result.failure(IllegalStateException(mensaje, error))
    } catch (error: Exception) {
        Result.failure(IllegalStateException("No se pudo leer la respuesta de Open Library", error))
    }
}
