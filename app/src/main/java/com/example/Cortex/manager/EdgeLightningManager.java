package com.example.Cortex.manager;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import com.example.Cortex.listener.EdgeLightningListener;
import com.example.Cortex.components.core.EdgeLightningView;
import com.example.Cortex.Enum.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Singleton manager that controls the Edge Lightning feature and persists
 * @author Natnael Yonas Weldetensae
 */
public class EdgeLightningManager {

    private static final String PREFS = "cortex_prefs";
    private static final String KEY_ENABLED = "edge_lightning_enabled";

    private static EdgeLightningManager instance;

    private final SharedPreferences prefs;
    private final List<EdgeLightningListener> listeners = new ArrayList<>();
    private boolean enabled;

    /**
     * Private constructor to enforce the singleton pattern.
     * Loads the persisted enabled state from {@link SharedPreferences}.
     *
     * @param context context used to access application-level preferences
     */
    private EdgeLightningManager(Context context) {
        this.prefs = context.getApplicationContext()
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        this.enabled = prefs.getBoolean(KEY_ENABLED, false);
    }

    /**
     * Returns the single shared instance, creating it on first access.
     * @param context context used to initialize the manager if needed
     * @return the singleton {@code EdgeLightningManager} instance
     */
    public static synchronized EdgeLightningManager getInstance(Context context) {
        if (instance == null) {
            instance = new EdgeLightningManager(context);
        }
        return instance;
    }

    /**
     * @return {@code true} if Edge Lightning is currently enabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Updates the enabled state, persists it, and notifies all listeners.
     * @param on {@code true} to enable Edge Lightning, {@code false} to disable
     */
    public void setEnabled(boolean on) {
        if (this.enabled == on) return;
        this.enabled = on;
        prefs.edit().putBoolean(KEY_ENABLED, on).apply();
        for (EdgeLightningListener l : new ArrayList<>(listeners)) {
            l.onEdgeLightningChanged(on);
        }
    }

    /**
     * Toggles the enabled state between on and off.
     */
    public void toggle() {
        setEnabled(!enabled);
    }

    /**
     * Registers a listener to be notified of state changes.
     * Duplicate listeners are ignored.
     *
     * @param listener the listener to add
     */
    public void addListener(EdgeLightningListener listener) {
        if (!listeners.contains(listener)) listeners.add(listener);
    }

    /**
     * Unregisters a previously added listener.
     * @param listener the listener to remove
     */
    public void removeListener(EdgeLightningListener listener) {
        listeners.remove(listener);
    }
}