package com.example.Cortex.manager;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import com.example.Cortex.listener.EdgeLightningListener;
import com.example.Cortex.components.core.EdgeLightningView;
import com.example.Cortex.Enum.Event;

import java.util.ArrayList;
import java.util.List;

public class EdgeLightningManager {

    private static final String PREFS = "cortex_prefs";
    private static final String KEY_ENABLED = "edge_lightning_enabled";

    private static EdgeLightningManager instance;

    private final SharedPreferences prefs;
    private final List<EdgeLightningListener> listeners = new ArrayList<>();
    private boolean enabled;

    private EdgeLightningManager(Context context) {
        this.prefs = context.getApplicationContext()
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        this.enabled = prefs.getBoolean(KEY_ENABLED, false);
    }

    public static synchronized EdgeLightningManager getInstance(Context context) {
        if (instance == null) {
            instance = new EdgeLightningManager(context);
        }
        return instance;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean on) {
        if (this.enabled == on) return;
        this.enabled = on;
        prefs.edit().putBoolean(KEY_ENABLED, on).apply();
        for (EdgeLightningListener l : new ArrayList<>(listeners)) {
            l.onEdgeLightningChanged(on);
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void addListener(EdgeLightningListener listener) {
        if (!listeners.contains(listener)) listeners.add(listener);
    }

    public void removeListener(EdgeLightningListener listener) {
        listeners.remove(listener);
    }
}