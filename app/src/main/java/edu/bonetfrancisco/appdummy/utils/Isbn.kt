package edu.bonetfrancisco.appdummy.utils

object Isbn {
    fun normalizar(texto: String): String = texto.filterNot { it.isWhitespace() || it == '-' }

    fun esValido13(isbn: String): Boolean =
        isbn.length == 13 && isbn.all { it in '0'..'9' } &&
            isbn.mapIndexed { i, cifra -> cifra.digitToInt() * if (i % 2 == 0) 1 else 3 }.sum() % 10 == 0
}
