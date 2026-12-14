package com.mmdparsadev.cheghad.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import java.util.Collections

enum class ConnectivityStatus {
    Available, Unavailable, Losing, Lost
}

class NetworkConnectivityObserver(context: Context) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun observe(): Flow<ConnectivityStatus> {
        return callbackFlow {
            val activeNetworks = Collections.synchronizedSet(mutableSetOf<Network>())

            fun hasValidatedInternet(): Boolean {
                val network = connectivityManager.activeNetwork ?: return false
                val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
                return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            }

            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    activeNetworks.add(network)
                    trySend(ConnectivityStatus.Available)
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities
                ) {
                    val hasNet =
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    if (hasNet) {
                        activeNetworks.add(network)
                        trySend(ConnectivityStatus.Available)
                    }
                }

                override fun onLosing(network: Network, maxMsToLive: Int) {
                    if (activeNetworks.size <= 1) {
                        trySend(ConnectivityStatus.Losing)
                    }
                }

                override fun onLost(network: Network) {
                    activeNetworks.remove(network)
                    if (activeNetworks.isEmpty() && !hasValidatedInternet()) {
                        trySend(ConnectivityStatus.Lost)
                    }
                }

                override fun onUnavailable() {
                    if (activeNetworks.isEmpty() && !hasValidatedInternet()) {
                        trySend(ConnectivityStatus.Unavailable)
                    }
                }
            }

            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()

            try {
                connectivityManager.registerNetworkCallback(request, callback)
            } catch (_: Exception) {
                trySend(if (hasValidatedInternet()) ConnectivityStatus.Available else ConnectivityStatus.Unavailable)
            }

            if (!hasValidatedInternet()) {
                val fallbackActive =
                    connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
                        ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
                trySend(if (fallbackActive) ConnectivityStatus.Available else ConnectivityStatus.Unavailable)
            } else {
                trySend(ConnectivityStatus.Available)
            }

            awaitClose {
                try {
                    connectivityManager.unregisterNetworkCallback(callback)
                } catch (_: Exception) {
                }
            }
        }.distinctUntilChanged()
    }
}
