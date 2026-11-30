package com.medical.doglyad.ai.application.manager

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities

class ConnectionManager
constructor(
    context: Context,
) : ConnectionManagerInterface {
    private val connectivity =
        context.getSystemService(
            ConnectivityManager::class.java,
        )
    @Volatile private var isPathAvailable = false
    private var callback: ConnectivityManager.NetworkCallback? = null

    override val isConnected: Boolean
        get() = isPathAvailable

    @Synchronized
    override fun start() {
        if (callback != null) return
        isPathAvailable = hasActiveNetwork()
        val observation =
            object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(
                    network: Network,
                    capabilities: NetworkCapabilities,
                ) {

                    synchronized(
                        this@ConnectionManager,
                    ) {
                        if (callback !== this) return
                        isPathAvailable =
                            capabilities.hasCapability(
                                NetworkCapabilities
                                    .NET_CAPABILITY_INTERNET,
                            )
                    }
                }

                override fun onLost(
                    network: Network,
                ) {
                    synchronized(
                        this@ConnectionManager,
                    ) {
                        if (callback !== this) return
                        isPathAvailable = hasActiveNetwork()
                    }
                }
            }
        callback = observation
        connectivity.registerDefaultNetworkCallback(
            observation,
        )
    }

    @Synchronized
    override fun stop() {
        val observation = callback ?: return
        callback = null
        connectivity.unregisterNetworkCallback(
            observation,
        )
        isPathAvailable = false
    }

    private fun hasActiveNetwork(): Boolean =
        connectivity
            .getNetworkCapabilities(
                connectivity.activeNetwork,
            )
            ?.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_INTERNET,
            ) == true
}
