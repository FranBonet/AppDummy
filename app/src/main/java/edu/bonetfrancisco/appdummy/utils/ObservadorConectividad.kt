package edu.bonetfrancisco.appdummy.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class ObservadorConectividad(context: Context) {
    private val manager = checkNotNull(context.getSystemService(ConnectivityManager::class.java))

    val hayConexion = callbackFlow {
        fun emitirEstado() {
            val capacidades = manager.getNetworkCapabilities(manager.activeNetwork)
            trySend(capacidades?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true)
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                if (network == manager.activeNetwork) {
                    trySend(capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
                }
            }

            override fun onLost(network: Network) {
                emitirEstado()
            }
        }
        manager.registerDefaultNetworkCallback(callback)
        emitirEstado()
        awaitClose { manager.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()
}
