package edu.bonetfrancisco.appdummy.navegacion

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun AppDummyBottomBar(
    rutaActiva: Any?,
    onSeleccionar: (Any) -> Unit
) {
    NavigationBar {
        itemsNavegacion.forEach { item ->
            NavigationBarItem(
                selected = item.ruta == rutaActiva,
                onClick = { onSeleccionar(item.ruta) },
                icon = { Icon(item.icono, contentDescription = null) },
                label = { Text(item.titulo) }
            )
        }
    }
}
