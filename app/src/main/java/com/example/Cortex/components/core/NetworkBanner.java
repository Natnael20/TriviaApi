package com.example.Cortex.components.core;

import android.app.Activity;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.util.Log;
import android.view.View;

import com.example.Cortex.R;
import com.example.Cortex.util.ConnectionChecker;

/**
 * Real-time network banner.
 * Uses a NetworkCallback for instant updates + polling as a fallback.
 * @author Natnael Yonas Weldetensae
 */
public class NetworkBanner {

    private static final long POLL_INTERVAL_MS = 1000L;

    private final Activity activity;
    private final View banner;
    private final ConnectivityManager connectivityManager;
    private boolean registered = false;

    private final ConnectivityManager.NetworkCallback networkCallback =
        new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                activity.runOnUiThread(NetworkBanner.this::refresh);
            }

            @Override
            public void onLost(Network network) {
                activity.runOnUiThread(NetworkBanner.this::refresh);
            }
        };

    /** Poll connectivity as a fallback when 
     * callbacks are unreliable. 
    */
    private final Runnable poller = new Runnable() {
        @Override
        public void run() {
            refresh();
            banner.postDelayed(this, POLL_INTERVAL_MS);
        }
    };

    /**
     * Creates a network banner bound to the provided activity.
     *
     * @param activity the activity hosting the banner view and connectivity services
     */
    public NetworkBanner(Activity activity) {
        this.activity = activity;
        this.banner = activity.findViewById(R.id.networkBannerInclude);
        this.connectivityManager =
            (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    /**
     * Starts listening. Call from onResume().
     */
    public void start() {
        refresh();
        if (connectivityManager != null && !registered) {
            try {
                connectivityManager.registerDefaultNetworkCallback(networkCallback);
                registered = true;
            } catch (Exception e) {
            }
        }
        if (banner != null) {
            banner.post(poller);
        }
    }

    /**
     * Stops listening. Call from onPause()
     */
    public void stop() {
        if (connectivityManager != null && registered) {
            try {
                connectivityManager.unregisterNetworkCallback(networkCallback);
            } catch (Exception ignored) { }
            registered = false;
        }
        if (banner != null) {
            banner.removeCallbacks(poller);
        }
    }

    /**
     * Refreshes the banner visibility.
     */
    public void refresh() {
        if (banner == null) return;
        boolean connected = ConnectionChecker.isConnected(activity);
        banner.setVisibility(connected ? View.GONE : View.VISIBLE);
    }
}