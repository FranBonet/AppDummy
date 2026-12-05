# AppDummy v2 — G-APPDUMMY-V2

Francisco Manuel Bonet López · 10160293

## Qué hace

La app abre una bienvenida y presenta un catálogo con búsqueda por título y filtro por autor.
Cada libro tiene una ficha y se puede marcar como favorito o leído y compartir.
La pestaña Favoritos muestra los libros marcados. El listado da acceso al permiso de cámara.

## Arquitectura

`Pantallas Compose ↔ ViewModel ↔ LibrosRepository → datos estáticos`

- `Libro` representa los datos y las marcas de cada libro.
- `LibrosRepository` proporciona el catálogo inicial.
- `LibrosViewModel` carga y filtra el catálogo y gestiona las marcas. Expone estado y eventos.
- `LibrosUiState` representa la carga, los datos o un error.
- `DetalleViewModel` lee el ID de la ruta y obtiene el libro del estado compartido.
- `AppNavigation` define los destinos y pasa callbacks a las pantallas.
- `AppDummyBottomBar` muestra las pestañas y refleja cuál está activa.

## Grafo de navegación

`Inicio → Listado ↔ Favoritos`. Al entrar se elimina Inicio de la pila. Atrás desde Listado cierra la app.
Desde Listado y Favoritos se abre `Detalle(id: Int)`. Desde Listado también se abre Permisos.
Detalle y Permisos vuelven con `navigateUp()`. Las pestañas guardan y restauran su estado con `popUpTo`, `saveState` y `restoreState`, y evitan duplicados con `launchSingleTop`.

## Dependencias añadidas

| Librería | Para qué |
| --- | --- |
| Lifecycle ViewModel Compose y Runtime Compose | Crear ViewModels con una Factory y observar el estado con el ciclo de vida. |
| Kotlinx Coroutines Android y Test | Ejecutar corrutinas en Android y controlar su ejecución en las pruebas. |
| Navigation Compose | Declarar el grafo y gestionar la pila. |
| Plugin Kotlin Serialization y Kotlinx Serialization JSON | Habilitar las rutas tipadas. |

## Decisiones propias

1. Compartir el ViewModel del catálogo para que las marcas coincidan en las tres pantallas.
2. Pasar sólo el ID al detalle para consultar siempre el libro actualizado.
3. Emitir el aviso de favoritos con SharedFlow sin repetición para que no reaparezca al rotar.

## Limitaciones conocidas

El catálogo es estático y las marcas se pierden al cerrar el proceso. Las portadas remotas necesitan conexión.
