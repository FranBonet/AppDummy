package edu.bonetfrancisco.appdummy

import edu.bonetfrancisco.appdummy.data.repository.LibrosRepository
import edu.bonetfrancisco.appdummy.screens.listado.LibrosUiState
import edu.bonetfrancisco.appdummy.screens.listado.LibrosViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LibrosViewModelTest {
    @Before
    fun preparar() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun restaurar() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargaLosLibrosDelRepositorio() = runTest {
        val repositorio = LibrosRepository()
        val viewModel = LibrosViewModel(repositorio)

        assertEquals(LibrosUiState.Cargando, viewModel.estado.value)
        advanceUntilIdle()

        val estado = viewModel.estado.value as LibrosUiState.Exito
        assertEquals(repositorio.obtenerLibros(), estado.libros)
    }

    @Test
    fun combinaBusquedaAutorYCambioDeFavorito() = runTest {
        val viewModel = LibrosViewModel(LibrosRepository())
        advanceUntilIdle()

        viewModel.buscar("festín")
        viewModel.filtrarPorAutor("George R.R. Martin")
        viewModel.cambiarFavorito(3)
        advanceUntilIdle()

        val estado = viewModel.estado.value as LibrosUiState.Exito
        assertEquals(3, estado.librosFiltrados.single().id)
        assertTrue(estado.librosFiltrados.single().esFavorito)

        viewModel.buscar(" ")
        val sinTexto = viewModel.estado.value as LibrosUiState.Exito
        assertEquals(listOf(2, 3), sinTexto.librosFiltrados.map { it.id })
    }
}
