package edu.bonetfrancisco.appdummy.screens.listado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.bonetfrancisco.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LibrosViewModel(repositorio: LibrosRepository) : ViewModel() {
    private val _estado = MutableStateFlow<LibrosUiState>(LibrosUiState.Cargando)
    val estado = _estado.asStateFlow()

    private val _eventos = MutableSharedFlow<LibrosEvento>()
    val eventos = _eventos.asSharedFlow()

    init {
        viewModelScope.launch {
            _estado.value = try {
                LibrosUiState.Exito(repositorio.obtenerLibros())
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                LibrosUiState.Error(error.message ?: "No se pueden cargar los libros")
            }
        }
    }

    fun buscar(texto: String) {
        val actual = _estado.value as? LibrosUiState.Exito ?: return
        _estado.value = actual.copy(busqueda = texto)
    }

    fun filtrarPorAutor(autor: String) {
        val actual = _estado.value as? LibrosUiState.Exito ?: return
        _estado.value = actual.copy(autorSeleccionado = autor)
    }

    fun cambiarLeido(id: Int) {
        val actual = _estado.value as? LibrosUiState.Exito ?: return
        _estado.value = actual.copy(libros = actual.libros.map {
            if (it.id == id) it.copy(leido = !it.leido) else it
        })
    }

    fun cambiarFavorito(id: Int) {
        val actual = _estado.value as? LibrosUiState.Exito ?: return
        val libro = actual.libros.firstOrNull { it.id == id } ?: return
        _estado.value = actual.copy(libros = actual.libros.map {
            if (it.id == id) it.copy(esFavorito = !it.esFavorito) else it
        })
        viewModelScope.launch {
            val mensaje = if (libro.esFavorito) "Quitado de favoritos" else "Añadido a favoritos"
            _eventos.emit(LibrosEvento.MostrarSnackbar(mensaje))
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { LibrosViewModel(LibrosRepository()) }
        }
    }
}
