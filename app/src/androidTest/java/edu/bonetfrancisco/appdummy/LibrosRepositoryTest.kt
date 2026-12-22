package edu.bonetfrancisco.appdummy

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import edu.bonetfrancisco.appdummy.data.datasource.local.AppDatabase
import edu.bonetfrancisco.appdummy.data.datasource.local.LocalDataSource
import edu.bonetfrancisco.appdummy.data.datasource.remote.RemoteDataSource
import edu.bonetfrancisco.appdummy.data.datasource.remote.RetrofitClient
import edu.bonetfrancisco.appdummy.data.datasource.remote.OpenLibraryApiService
import edu.bonetfrancisco.appdummy.data.datasource.remote.dto.BusquedaResponseDto
import edu.bonetfrancisco.appdummy.data.datasource.remote.dto.LibroDto
import edu.bonetfrancisco.appdummy.data.model.Libro
import edu.bonetfrancisco.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LibrosRepositoryTest {
    private lateinit var database: AppDatabase
    private lateinit var local: LocalDataSource
    private lateinit var repositorio: LibrosRepository

    @Before
    fun preparar() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        local = LocalDataSource(database)
        repositorio = LibrosRepository(local, RemoteDataSource(RetrofitClient.servicio))
    }

    @After
    fun cerrar() {
        database.close()
    }

    @Test
    fun cargaElCatalogoEnRoomYConsultaElDetalle() = runTest {
        val libros = repositorio.observarTodos().first()
        assertEquals(5, libros.size)
        val libro = libros.first()
        assertEquals(libro, repositorio.observarPorId(libro.id).first())
    }

    @Test
    fun guardarMetadatosConservaFavoritoYLeido() = runTest {
        val original = Libro(id = "prueba", titulo = "Original")
        local.guardar(original)
        repositorio.cambiarLeido(original.id)
        repositorio.cambiarFavorito(original.id)
        local.guardar(original.copy(titulo = "Actualizado"))

        val favorito = repositorio.observarFavoritos().first().single()
        assertEquals("Actualizado", favorito.titulo)
        assertTrue(favorito.leido)
    }

    @Test
    fun sincronizarActualizaElTituloSinCambiarLasMarcasLocales() = runTest {
        val isbn = "9780441172719"
        local.guardar(Libro(id = "local", titulo = "Anterior", isbn = isbn, esFavorito = true, leido = true))
        val servicio = object : OpenLibraryApiService {
            override suspend fun buscarPorTitulo(titulo: String, limite: Int, campos: String) =
                error("La sincronización busca por ISBN")

            override suspend fun buscarPorIsbn(consulta: String, limite: Int, campos: String): BusquedaResponseDto {
                assertEquals("isbn:$isbn", consulta)
                return BusquedaResponseDto(
                    listOf(LibroDto("/works/prueba", "Dune", listOf("Frank Herbert"), 1965, listOf(isbn), null))
                )
            }
        }
        val repositorioSincronizado = LibrosRepository(local, RemoteDataSource(servicio))
        assertEquals(1, repositorioSincronizado.sincronizarBiblioteca(forzar = true).actualizados)

        val libro = repositorioSincronizado.observarPorTitulo("dun").first().single()
        assertEquals("local", libro.id)
        assertEquals("Dune", libro.titulo)
        assertTrue(libro.esFavorito && libro.leido)
        assertTrue(libro.actualizadoEn > 0)
        assertEquals(0, repositorioSincronizado.sincronizarBiblioteca(forzar = false).actualizados)
    }
}
