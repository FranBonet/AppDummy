package edu.bonetfrancisco.appdummy.screens.listado

\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\
\



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaListado(
    viewModel: LibrosViewModel,
    onNavegaADetalle: (Int) -> Unit,
    onPermisos: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.eventos.collect { evento ->
                when (evento) {
                    is LibrosEvento.MostrarSnackbar -> snackbar.showSnackbar(evento.mensaje)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("AppDummy") },
                actions = {
                    IconButton(onClick = onPermisos) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Permisos")
                    }
                }
            )
        }
    ) { paddingValues ->
        val contenido = Modifier.padding(paddingValues).fillMaxSize()
        when (val actual = estado) {
            LibrosUiState.Cargando -> Box(contenido, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is LibrosUiState.Error -> Box(contenido, contentAlignment = Alignment.Center) {
                Text(actual.mensaje)
            }
            is LibrosUiState.Exito -> ListadoExito(actual, viewModel, onNavegaADetalle, contenido)
        }
    }
}

@Composable
private fun ListadoExito(
    estado: LibrosUiState.Exito,
    viewModel: LibrosViewModel,
    onNavegaADetalle: (Int) -> Unit,
    modifier: Modifier
) {
    val busqueda = estado.busqueda
    val librosFiltrados = estado.librosFiltrados
    Column(modifier) {
        // 1. Barra de búsqueda con botón animado para borrar el texto
        OutlinedTextField(
            value = busqueda,
            onValueChange = viewModel::buscar,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Buscar libros...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                AnimatedVisibility(visible = busqueda.isNotEmpty()) {
                    IconButton(onClick = { viewModel.buscar("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Borrar búsqueda")
                    }
                }
            },
            singleLine = true
        )

        // 2. Carrusel horizontal de Chips para filtrar por autor
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            items(estado.autores) { autor ->
                FilterChip(
                    selected = autor == estado.autorSeleccionado,
                    onClick = { viewModel.filtrarPorAutor(autor) },
                    label = { Text(autor) }
                )
            }
        }

        // 3. Resultado del filtrado: estado vacío o cuadrícula de 2 columnas
        if (librosFiltrados.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SearchOff,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Sin resultados para \"$busqueda\"",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                contentPadding = PaddingValues(horizontal = 8.dp),
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(librosFiltrados, key = { it.id }) { libro ->
                    ItemLibro(
                        libro = libro,
                        onToggleLeido = viewModel::cambiarLeido,
                        onToggleFavorito = viewModel::cambiarFavorito,
                        onClick = { onNavegaADetalle(libro.id) }
                    )
                }
            }
        }
    }
}
