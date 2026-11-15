package com.shayanalejandra.nouri.data.remote;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import androidx.annotation.NonNull;

/**
 * Asks Android whether the phone is online. Used after a request got no response, to tell
 * "the phone is offline" apart from "our server is down or unreachable".
 */
public class NetworkStatus {

    private final ConnectivityManager connectivity;

    public NetworkStatus(@NonNull Context context) {
        connectivity = context.getSystemService(ConnectivityManager.class);
    }

    /**
     * True if the phone has a working internet connection. VALIDATED means Android checked
     * that the network really reaches the internet (not just Wi-Fi with no internet behind it).
     */
    public boolean isOnline() {
        Network network = connectivity.getActiveNetwork();
        if (network == null) return false;
        NetworkCapabilities capabilities = connectivity.getNetworkCapabilities(network);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }
}
