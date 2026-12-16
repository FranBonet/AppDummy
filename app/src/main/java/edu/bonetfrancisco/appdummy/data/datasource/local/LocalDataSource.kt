package edu.bonetfrancisco.appdummy.data.datasource.local

import edu.bonetfrancisco.appdummy.data.model.Libro

class LocalDataSource(database: AppDatabase) {
    private val dao = database.librosDao()

    fun observarTodos() = dao.observarTodos()
    fun observarFavoritos() = dao.observarFavoritos()
    fun observarPorId(id: String) = dao.observarPorId(id)
    suspend fun insertarIniciales(libros: List<Libro>) = dao.insertarIniciales(libros)
    suspend fun cambiarFavorito(id: String) = dao.cambiarFavorito(id)
    suspend fun cambiarLeido(id: String) = dao.toggleLeido(id)
    suspend fun guardar(libro: Libro) = dao.upsertConservandoFavorito(libro)
}
