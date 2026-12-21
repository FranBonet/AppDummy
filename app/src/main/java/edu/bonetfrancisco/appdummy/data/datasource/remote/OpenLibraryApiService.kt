package edu.bonetfrancisco.appdummy.data.datasource.remote

import edu.bonetfrancisco.appdummy.data.datasource.remote.dto.BusquedaResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApiService {
    @GET("search.json")
    suspend fun buscarPorTitulo(
        @Query("title") titulo: String,
        @Query("limit") limite: Int = 10,
        @Query("fields") campos: String = OpenLibrary.CAMPOS
    ): BusquedaResponseDto

    @GET("search.json")
    suspend fun buscarPorIsbn(
        @Query("q") consulta: String,
        @Query("limit") limite: Int = 1,
        @Query("fields") campos: String = OpenLibrary.CAMPOS
    ): BusquedaResponseDto
}
