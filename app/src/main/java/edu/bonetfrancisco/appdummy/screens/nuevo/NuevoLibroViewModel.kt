package edu.bonetfrancisco.appdummy.screens.nuevo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.bonetfrancisco.appdummy.AppDummyApplication
import edu.bonetfrancisco.appdummy.data.model.Libro
import edu.bonetfrancisco.appdummy.data.repository.LibrosRepository
import edu.bonetfrancisco.appdummy.utils.Isbn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(FlowPreview::class)
class NuevoLibroViewModel(private val repositorio: LibrosRepository) : ViewModel() {
    private val _estado = MutableStateFlow(NuevoLibroUiState())
    val estado = _estado.asStateFlow()
    private val consulta = MutableStateFlow("")
    private var busquedaIsbn: Job? = null

    init {
        viewModelScope.launch {
            consulta.debounce { if (it.length < 3) 0L else 500L }.collectLatest { titulo ->
                if (titulo.length < 3 || consulta.value != titulo) return@collectLatest
                _estado.update { it.copy(buscando = true) }
                val resultado = repositorio.buscarPorTitulo(titulo)
                if (consulta.value != titulo) return@collectLatest
                _estado.update {
                    it.copy(
                        buscando = false,
                        sugerencias = resultado.getOrDefault(emptyList()).distinctBy { libro -> libro.id },
                        mensaje = resultado.exceptionOrNull()?.message
                            ?: if (resultado.getOrNull()?.isEmpty() == true) "Sin sugerencias" else null
                    )
                }
            }
        }
    }

    fun cambiarTitulo(titulo: String) {
        val texto = titulo.trim()
        if (consulta.value == texto && texto.isNotEmpty()) {
            _estado.update { it.copy(titulo = titulo) }
            return
        }
        busquedaIsbn?.cancel()
        consulta.value = texto
        _estado.update {
            it.copy(titulo = titulo, seleccionado = null, buscando = false, sugerencias = emptyList(), mensaje = null)
        }
    }

    fun cambiarAutor(autor: String) {
        _estado.update { it.copy(autor = autor) }
    }

    fun cambiarYear(year: String) {
        _estado.update { it.copy(year = year) }
    }

    fun cambiarIsbn(texto: String) {
        busquedaIsbn?.cancel()
        _estado.update {
            it.copy(isbn = Isbn.normalizar(texto), seleccionado = null, buscando = false, mensaje = null)
        }
    }

    fun buscarIsbn() {
        val isbn = estado.value.isbn
        if (!Isbn.esValido13(isbn)) return
        consulta.value = ""
        busquedaIsbn?.cancel()
        busquedaIsbn = viewModelScope.launch {
            _estado.update { it.copy(buscando = true, sugerencias = emptyList(), mensaje = null) }
            val resultado = repositorio.buscarPorIsbn(isbn)
            val libro = resultado.getOrNull()
            if (libro != null) {
                seleccionar(libro)
            } else {
                _estado.update {
                    it.copy(buscando = false, mensaje = resultado.exceptionOrNull()?.message ?: "ISBN no encontrado")
                }
            }
        }
    }

    fun seleccionar(libro: Libro) {
        consulta.value = ""
        _estado.update {
            it.copy(
                seleccionado = libro,
                titulo = libro.titulo,
                autor = libro.autor,
                year = libro.year?.toString().orEmpty(),
                isbn = libro.isbn,
                sugerencias = emptyList(),
                buscando = false,
                mensaje = null
            )
        }
    }

    fun guardar() {
        val actual = estado.value
        if (!actual.puedeGuardar) return
        _estado.update { it.copy(guardando = true, mensaje = null) }
        viewModelScope.launch {
            try {
                val libro = actual.seleccionado ?: Libro(id = "/local/${UUID.randomUUID()}")
                repositorio.guardar(
                    libro.copy(
                        titulo = actual.titulo.trim(),
                        autor = actual.autor.trim(),
                        year = actual.year.toIntOrNull(),
                        isbn = actual.isbn
                    )
                )
                _estado.update { it.copy(guardando = false, guardado = true) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _estado.update { it.copy(guardando = false, mensaje = "No se pudo guardar el libro") }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as AppDummyApplication
                NuevoLibroViewModel(app.container.librosRepository)
            }
        }
    }
}
