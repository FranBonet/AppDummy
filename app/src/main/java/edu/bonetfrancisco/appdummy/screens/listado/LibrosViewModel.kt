package edu.bonetfrancisco.appdummy.screens.listado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.bonetfrancisco.appdummy.AppDummyApplication
import edu.bonetfrancisco.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class LibrosViewModel(
    private val repositorio: LibrosRepository,
    conectividad: Flow<Boolean>
) : ViewModel() {
    private val busqueda = MutableStateFlow("")
    private val autorSeleccionado = MutableStateFlow("Todos")
    private val _eventos = MutableSharedFlow<LibrosEvento>()
    val eventos = _eventos.asSharedFlow()

    private val _estaSincronizando = MutableStateFlow(false)
    val estaSincronizando = _estaSincronizando.asStateFlow()
    val hayConexion = conectividad.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val librosPorTitulo = busqueda.map(String::trim)
        .distinctUntilChanged()
        .debounce { if (it.isEmpty()) 0L else 300L }
        .flatMapLatest { texto ->
            if (texto.isEmpty()) repositorio.observarTodos()
            else repositorio.observarPorTitulo(texto)
        }

    val estado = combine(
        librosPorTitulo, busqueda, autorSeleccionado, repositorio.observarAutores()
    ) { libros, texto, autor, autores ->
        LibrosUiState.Exito(libros, texto, autor, autores)
    }.comoEstado()

    val favoritos = repositorio.observarFavoritos()
        .map { LibrosUiState.Exito(it) }
        .comoEstado()

    init {
        viewModelScope.launch {
            hayConexion.first { it }
            sincronizar(forzar = false)
        }
    }

    fun sincronizar(forzar: Boolean) {
        if (!hayConexion.value) {
            if (forzar) viewModelScope.launch {
                _eventos.emit(LibrosEvento.MostrarSnackbar("Sin conexión para actualizar"))
            }
            return
        }
        if (!_estaSincronizando.compareAndSet(false, true)) return

        viewModelScope.launch {
            val mensaje = try {
                val resultado = repositorio.sincronizarBiblioteca(forzar)
                val resumen = "${resultado.actualizados} actualizados · ${resultado.sinCoincidencia} sin coincidencia · ${resultado.errores} errores"
                resultado.detalleError?.let { "$resumen. $it" } ?: resumen
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                "No se pudo completar la sincronización"
            } finally {
                _estaSincronizando.value = false
            }
            _eventos.emit(LibrosEvento.MostrarSnackbar(mensaje))
        }
    }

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
                LibrosViewModel(
                    app.container.librosRepository,
                    app.container.observadorConectividad.hayConexion
                )
            }
        }
    }
}
