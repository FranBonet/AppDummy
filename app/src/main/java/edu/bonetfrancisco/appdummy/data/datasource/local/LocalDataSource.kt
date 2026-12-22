package edu.bonetfrancisco.appdummy.data.datasource.local

import edu.bonetfrancisco.appdummy.data.model.Libro

class LocalDataSource(database: AppDatabase) {
    private val dao = database.librosDao()

    fun observarTodos() = dao.observarTodos()
    fun observarPorTitulo(texto: String) = dao.observarPorTitulo(
        texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
    )
    fun observarAutores() = dao.observarAutores()
    fun observarFavoritos() = dao.observarFavoritos()
    fun observarPorId(id: String) = dao.observarPorId(id)
    suspend fun insertarIniciales(libros: List<Libro>) = dao.insertarIniciales(libros)
    suspend fun cambiarFavorito(id: String) = dao.cambiarFavorito(id)
    suspend fun cambiarLeido(id: String) = dao.toggleLeido(id)
    suspend fun guardar(libro: Libro) = dao.upsertConservandoFavorito(libro)
    suspend fun obtenerCaducados(antesDe: Long, limite: Int) = dao.obtenerCaducados(antesDe, limite)

    suspend fun refrescarDesdeRed(id: String, libro: Libro, ahora: Long) =
        dao.refrescarDesdeRed(id, libro.titulo, libro.autor, libro.year, libro.isbn, libro.cover, ahora)

    suspend fun marcarComprobado(id: String, ahora: Long) = dao.marcarComprobado(id, ahora)
}
