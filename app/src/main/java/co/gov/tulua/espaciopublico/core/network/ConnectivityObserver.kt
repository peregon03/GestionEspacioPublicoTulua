package co.gov.tulua.espaciopublico.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

enum class ConnectionStatus { AVAILABLE, LOST }

@Singleton
class ConnectivityObserver @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    val status: Flow<ConnectionStatus> = callbackFlow {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(ConnectionStatus.AVAILABLE)
            }

            override fun onLost(network: Network) {
                trySend(ConnectionStatus.LOST)
            }

            override fun onCapabilitiesChanged(
                network: Network,
                capabilities: NetworkCapabilities,
            ) {
                val hasInternet = capabilities.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_INTERNET,
                )
                trySend(
                    if (hasInternet) ConnectionStatus.AVAILABLE
                    else ConnectionStatus.LOST,
                )
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        manager.registerNetworkCallback(request, callback)

        // Initial state
        val activeNetwork = manager.activeNetworkInfo
        trySend(
            if (activeNetwork?.isConnected == true) ConnectionStatus.AVAILABLE
            else ConnectionStatus.LOST,
        )

        awaitClose { manager.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()
}
