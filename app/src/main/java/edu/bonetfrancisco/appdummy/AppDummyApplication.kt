package edu.bonetfrancisco.appdummy

import android.app.Application
import edu.bonetfrancisco.appdummy.data.di.AppContainer
import edu.bonetfrancisco.appdummy.data.di.DefaultAppContainer

class AppDummyApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
