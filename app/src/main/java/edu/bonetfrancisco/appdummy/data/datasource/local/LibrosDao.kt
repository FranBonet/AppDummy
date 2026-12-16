package edu.bonetfrancisco.appdummy.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import edu.bonetfrancisco.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

@Dao
interface LibrosDao {
    @Query("SELECT * FROM libros ORDER BY titulo COLLATE NOCASE")
    fun observarTodos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE es_favorito = 1 ORDER BY titulo COLLATE NOCASE")
    fun observarFavoritos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE id = :id")
    fun observarPorId(id: String): Flow<Libro?>

    @Query("SELECT * FROM libros WHERE id = :id")
    suspend fun obtenerPorId(id: String): Libro?

    @Query("UPDATE libros SET es_favorito = NOT es_favorito WHERE id = :id")
    suspend fun toggleFavorito(id: String)

    @Query("UPDATE libros SET leido = NOT leido WHERE id = :id")
    suspend fun toggleLeido(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(libro: Libro)

    @Query("SELECT EXISTS(SELECT 1 FROM libros)")
    suspend fun hayLibros(): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarTodos(libros: List<Libro>)

    @Transaction
    suspend fun insertarIniciales(libros: List<Libro>) {
        if (!hayLibros()) insertarTodos(libros)
    }

    @Transaction
    suspend fun upsertConservandoFavorito(libro: Libro) {
        val anterior = obtenerPorId(libro.id)
        guardar(
            if (anterior == null) libro
            else libro.copy(esFavorito = anterior.esFavorito, leido = anterior.leido)
        )
    }

    @Transaction
    suspend fun cambiarFavorito(id: String): Boolean? {
        toggleFavorito(id)
        return obtenerPorId(id)?.esFavorito
    }
}
