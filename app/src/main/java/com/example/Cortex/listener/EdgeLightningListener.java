package com.example.Cortex.listener;

/**
 * Listener interface for changes to the edge lightning state.
 * @author Natnael Yonas Weldetensae
 */
public interface EdgeLightningListener {
    
    /**
     * Called when the edge lightning state changes.
     * @param on true when the edge lightning is enabled, false otherwise
     */
    void onEdgeLightningChanged(boolean on);
}