package edu.bonetfrancisco.appdummy.data.repository

data class ResultadoSincronizacion(
    val actualizados: Int,
    val sinCoincidencia: Int,
    val errores: Int,
    val detalleError: String?
)
