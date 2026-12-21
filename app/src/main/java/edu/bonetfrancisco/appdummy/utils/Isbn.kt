package edu.bonetfrancisco.appdummy.utils

object Isbn {
    fun normalizar(texto: String): String = texto.filter { it in '0'..'9' }

    fun esValido13(texto: String): Boolean {
        val isbn = normalizar(texto)
        return isbn.length == 13 &&
            isbn.mapIndexed { i, cifra -> cifra.digitToInt() * if (i % 2 == 0) 1 else 3 }.sum() % 10 == 0
    }
}
