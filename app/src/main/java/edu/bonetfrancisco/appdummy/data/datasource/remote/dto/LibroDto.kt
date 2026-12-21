package edu.bonetfrancisco.appdummy.data.datasource.remote.dto

import com.google.gson.annotations.SerializedName

data class LibroDto(
    val key: String?,
    val title: String?,
    @SerializedName("author_name") val autores: List<String>?,
    @SerializedName("first_publish_year") val year: Int?,
    @SerializedName("isbn") val isbns: List<String>?,
    @SerializedName("cover_i") val portada: Int?
)
