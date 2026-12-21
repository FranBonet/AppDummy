package edu.bonetfrancisco.appdummy

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import edu.bonetfrancisco.appdummy.data.datasource.local.AppDatabase
import edu.bonetfrancisco.appdummy.data.datasource.local.LocalDataSource
import edu.bonetfrancisco.appdummy.data.datasource.remote.RemoteDataSource
import edu.bonetfrancisco.appdummy.data.datasource.remote.RetrofitClient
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
}
