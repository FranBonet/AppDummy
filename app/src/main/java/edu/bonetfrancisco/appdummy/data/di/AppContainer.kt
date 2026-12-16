package edu.bonetfrancisco.appdummy.data.di

import android.content.Context
import edu.bonetfrancisco.appdummy.data.datasource.local.AppDatabase
import edu.bonetfrancisco.appdummy.data.datasource.local.LocalDataSource
import edu.bonetfrancisco.appdummy.data.repository.LibrosRepository

interface AppContainer {
    val librosRepository: LibrosRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val database by lazy { AppDatabase.getDatabase(context) }
    private val localDataSource by lazy { LocalDataSource(database) }
    override val librosRepository by lazy { LibrosRepository(localDataSource) }
}
