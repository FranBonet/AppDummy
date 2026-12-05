package edu.bonetfrancisco.appdummy.screens.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import edu.bonetfrancisco.appdummy.data.model.Libro
import edu.bonetfrancisco.appdummy.navegacion.Detalle
import edu.bonetfrancisco.appdummy.screens.listado.LibrosUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed class DetalleUiState {
    data object Cargando : DetalleUiState()
    data class Exito(val libro: Libro) : DetalleUiState()
    data object NoEncontrado : DetalleUiState()
}

class DetalleViewModel(
    savedStateHandle: SavedStateHandle,
    libros: StateFlow<LibrosUiState>
) : ViewModel() {
    private val id = savedStateHandle.toRoute<Detalle>().id

    val estado = libros.map { estado ->
        when (estado) {
            LibrosUiState.Cargando -> DetalleUiState.Cargando
            is LibrosUiState.Error -> DetalleUiState.NoEncontrado
            is LibrosUiState.Exito -> {
                val libro = estado.libros.firstOrNull { it.id == id }
                if (libro == null) DetalleUiState.NoEncontrado else DetalleUiState.Exito(libro)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetalleUiState.Cargando)
}
