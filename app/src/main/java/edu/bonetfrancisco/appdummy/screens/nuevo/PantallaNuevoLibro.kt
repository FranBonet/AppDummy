package edu.bonetfrancisco.appdummy.screens.nuevo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.bonetfrancisco.appdummy.screens.componentes.CaratulaLibro
import edu.bonetfrancisco.appdummy.utils.Isbn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaNuevoLibro(viewModel: NuevoLibroViewModel, onVolver: () -> Unit) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LaunchedEffect(estado.guardado) {
        if (estado.guardado) onVolver()
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Añadir libro") },
            navigationIcon = {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            }
        )
    }) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                OutlinedTextField(
                    value = estado.titulo,
                    onValueChange = viewModel::cambiarTitulo,
                    label = { Text("Título") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            items(estado.sugerencias, key = { it.id }) { libro ->
                ListItem(
                    headlineContent = { Text(libro.titulo) },
                    supportingContent = { Text(libro.autor) },
                    leadingContent = { CaratulaLibro(libro, Modifier.size(36.dp, 54.dp)) },
                    modifier = Modifier.clickable { viewModel.seleccionar(libro) }
                )
            }
            item {
                OutlinedTextField(
                    value = estado.autor,
                    onValueChange = viewModel::cambiarAutor,
                    label = { Text("Autor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = estado.year,
                    onValueChange = viewModel::cambiarYear,
                    label = { Text("Año") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                val valido = Isbn.esValido13(estado.isbn)
                OutlinedTextField(
                    value = estado.isbn,
                    onValueChange = viewModel::cambiarIsbn,
                    label = { Text("ISBN-13") },
                    singleLine = true,
                    isError = estado.isbn.isNotEmpty() && !valido,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = viewModel::buscarIsbn, enabled = valido && !estado.buscando) {
                    Text("Buscar por ISBN")
                }
            }
            if (estado.buscando || estado.guardando) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            }
            estado.mensaje?.let { mensaje -> item { Text(mensaje) } }
            item {
                Button(onClick = viewModel::guardar, enabled = estado.puedeGuardar) {
                    Text("Guardar")
                }
            }
        }
    }
}
