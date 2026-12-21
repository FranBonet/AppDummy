package edu.bonetfrancisco.appdummy.screens.componentes

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import edu.bonetfrancisco.appdummy.R
import edu.bonetfrancisco.appdummy.data.model.Libro

@Composable
fun CaratulaLibro(libro: Libro, modifier: Modifier = Modifier) {
    val sinPortada = painterResource(R.drawable.nocover)
    AsyncImage(
        model = libro.cover.ifBlank { null },
        contentDescription = "Portada de ${libro.titulo}",
        contentScale = ContentScale.Crop,
        placeholder = sinPortada,
        error = sinPortada,
        fallback = sinPortada,
        modifier = modifier
    )
}
