package edu.bonetfrancisco.appdummy.navegacion

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.graphics.vector.ImageVector

data class ItemNavegacion<T : Any>(
    val ruta: T,
    val titulo: String,
    val icono: ImageVector
)

val itemsNavegacion: List<ItemNavegacion<out Any>> = listOf(
    ItemNavegacion(Listado, "Listado", Icons.AutoMirrored.Filled.List),
    ItemNavegacion(Favoritos, "Favoritos", Icons.Default.Favorite)
)
