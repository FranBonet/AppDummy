package edu.bonetfrancisco.appdummy.screens.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.bonetfrancisco.appdummy.AppDummyApplication
import edu.bonetfrancisco.appdummy.data.repository.LibrosRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import edu.bonetfrancisco.appdummy.data.model.Libro
import edu.bonetfrancisco.appdummy.navegacion.Detalle
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed class DetalleUiState {
    data object Cargando : DetalleUiState()
    data class Exito(val libro: Libro) : DetalleUiState()
    data object NoEncontrado : DetalleUiState()
}

class DetalleViewModel(
    savedStateHandle: SavedStateHandle,
    repositorio: LibrosRepository
) : ViewModel() {
    private val id = savedStateHandle.toRoute<Detalle>().id

    val estado = repositorio.observarPorId(id).map { libro ->
        if (libro == null) DetalleUiState.NoEncontrado else DetalleUiState.Exito(libro)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetalleUiState.Cargando)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as AppDummyApplication
                DetalleViewModel(createSavedStateHandle(), app.container.librosRepository)
            }
        }
    }
}
