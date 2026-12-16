package edu.bonetfrancisco.appdummy.screens.listado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.bonetfrancisco.appdummy.AppDummyApplication
import edu.bonetfrancisco.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibrosViewModel(private val repositorio: LibrosRepository) : ViewModel() {
    private val busqueda = MutableStateFlow("")
    private val autorSeleccionado = MutableStateFlow("Todos")
    private val _eventos = MutableSharedFlow<LibrosEvento>()
    val eventos = _eventos.asSharedFlow()

    val estado = combine(repositorio.observarTodos(), busqueda, autorSeleccionado) { libros, texto, autor ->
        LibrosUiState.Exito(libros, texto, autor)
    }.comoEstado()

    val favoritos = repositorio.observarFavoritos()
        .map { LibrosUiState.Exito(it) }
        .comoEstado()

    private fun Flow<LibrosUiState>.comoEstado() = catch {
        emit(LibrosUiState.Error(it.message ?: "No se pueden cargar los libros"))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibrosUiState.Cargando)

    fun buscar(texto: String) {
        busqueda.value = texto
    }

    fun filtrarPorAutor(autor: String) {
        autorSeleccionado.value = autor
    }

    fun cambiarLeido(id: String) = guardarCambio { repositorio.cambiarLeido(id) }

    fun cambiarFavorito(id: String) = guardarCambio {
        val favorito = repositorio.cambiarFavorito(id) ?: return@guardarCambio
        val mensaje = if (favorito) "Añadido a favoritos" else "Quitado de favoritos"
        _eventos.emit(LibrosEvento.MostrarSnackbar(mensaje))
    }

    private fun guardarCambio(accion: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                accion()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _eventos.emit(LibrosEvento.MostrarSnackbar("No se pudo guardar el cambio"))
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as AppDummyApplication
                LibrosViewModel(app.container.librosRepository)
            }
        }
    }
}
