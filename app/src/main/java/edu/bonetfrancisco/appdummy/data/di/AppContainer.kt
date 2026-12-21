package edu.bonetfrancisco.appdummy.data.di

import android.content.Context
import edu.bonetfrancisco.appdummy.data.datasource.local.AppDatabase
import edu.bonetfrancisco.appdummy.data.datasource.local.LocalDataSource
import edu.bonetfrancisco.appdummy.data.datasource.remote.RemoteDataSource
import edu.bonetfrancisco.appdummy.data.datasource.remote.RetrofitClient
import edu.bonetfrancisco.appdummy.data.repository.LibrosRepository
import okhttp3.OkHttpClient

interface AppContainer {
    val librosRepository: LibrosRepository
    val okHttpClient: OkHttpClient
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val database by lazy { AppDatabase.getDatabase(context) }
    private val localDataSource by lazy { LocalDataSource(database) }
    private val remoteDataSource by lazy { RemoteDataSource(RetrofitClient.servicio) }
    override val okHttpClient by lazy { RetrofitClient.okHttpClient }
    override val librosRepository by lazy { LibrosRepository(localDataSource, remoteDataSource) }
}
