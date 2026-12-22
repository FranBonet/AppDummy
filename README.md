# AppDummy v3 — G-APPDUMMY-V3

Francisco Manuel Bonet López · 10160293

## Qué hace

Muestra una biblioteca que se conserva al cerrar la aplicación.
Permite buscar libros en Open Library y guardarlos desde la pantalla Añadir libro.
El catálogo local y sus marcas siguen disponibles en modo avión.
Al deslizar hacia abajo se actualizan los metadatos cuando hay conexión.

## Arquitectura

`Compose ↔ ViewModel ↔ LibrosRepository ↔ LocalDataSource ↔ Room`
`                                      ↔ RemoteDataSource ↔ Retrofit ↔ Open Library`

- `AppDummyApplication` y `AppContainer` ensamblan las dependencias y comparten el cliente HTTP.
- `LibrosViewModel` observa el catálogo y coordina la búsqueda y la sincronización.
- `NuevoLibroViewModel` consulta sugerencias y guarda la ficha en Room.
- `DetalleViewModel` observa la ficha por su identificador.
- `LibrosRepository` coordina ambos orígenes y conserva las marcas locales.
- `LocalDataSource` envuelve el DAO y `RemoteDataSource` transforma las respuestas de la API.
- `ObservadorConectividad` publica el estado de red mediante Flow.

## Dependencias añadidas

| Librería | Para qué |
| --- | --- |
| Room y KSP | Generar los accesos a SQLite y exportar el esquema. |
| Retrofit y Gson | Consultar Open Library y deserializar las respuestas. |
| OkHttp y logging-interceptor | Configurar tiempos de espera y registrar la cabecera User-Agent en depuración. |

## Permisos declarados

| Permiso | Por qué es necesario |
| --- | --- |
| INTERNET | Consultar libros y descargar portadas. |
| ACCESS_NETWORK_STATE | Detectar cambios de conectividad y mostrar el aviso. |
| CAMERA | Mantener la pantalla de permisos de versiones anteriores. |

## Base de datos

Room usa la tabla `libros` y el esquema está en la versión 2. La migración de 1 a 2 conserva las filas y añade `actualizado_en` con valor inicial 0 para que se puedan sincronizar. La v2 de la app mantenía sus marcas en memoria.

## Decisiones propias

1. Conservar favorito y leído al actualizar metadatos mediante una consulta SQL que sólo toca los campos remotos.
2. Mantener el alta manual con ISBN opcional para guardar libros sin resultados de red.
3. Aplicar 300 ms de debounce a la búsqueda local y 500 ms a las sugerencias de red.

## Limitaciones conocidas

La sincronización trata hasta 20 fichas con ISBN por tanda. Las portadas que Coil aún no ha guardado necesitan conexión.
