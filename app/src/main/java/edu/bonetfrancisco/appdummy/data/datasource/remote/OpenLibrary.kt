package edu.bonetfrancisco.appdummy.data.datasource.remote

object OpenLibrary {
    const val BASE_URL = "https://openlibrary.org/"
    const val USER_AGENT = "AppDummy/3 (FranBonet/AppDummy)"
    const val CAMPOS = "key,title,author_name,first_publish_year,isbn,cover_i"
    private const val COVERS_URL = "https://covers.openlibrary.org/b/"

    fun urlCaratulaPorId(id: Int) = "${COVERS_URL}id/$id-L.jpg?default=false"
    fun urlCaratulaPorIsbn(isbn: String) = "${COVERS_URL}isbn/$isbn-L.jpg?default=false"
}
