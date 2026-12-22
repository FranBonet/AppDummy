package edu.bonetfrancisco.appdummy

import edu.bonetfrancisco.appdummy.data.model.Libro
import edu.bonetfrancisco.appdummy.screens.listado.LibrosUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class LibrosUiStateTest {
    @Test
    fun elFiltroRespetaElAutorDeLosResultadosDeRoom() {
        val libros = listOf(
            Libro(id = "1", titulo = "Primer libro", autor = "Autor A"),
            Libro(id = "2", titulo = "Segundo libro", autor = "Autor B")
        )
        val estado = LibrosUiState.Exito(libros, autorSeleccionado = "Autor B")
        assertEquals(listOf("2"), estado.librosFiltrados.map { it.id })
        assertEquals(libros, estado.copy(autorSeleccionado = "Todos").librosFiltrados)
    }
}
