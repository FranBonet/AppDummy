package edu.bonetfrancisco.appdummy.data.datasource.local

import androidx.room.TypeConverter
import java.util.Date

class Converters {
    @TypeConverter
    fun aFecha(milisegundos: Long?): Date? = milisegundos?.let(::Date)

    @TypeConverter
    fun desdeFecha(fecha: Date?): Long? = fecha?.time
}
