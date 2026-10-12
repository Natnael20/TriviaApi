package com.example.Cortex.listener;

/**
 * Callback interface for asynchronous operation results.
 * @author Natnael Yonas Weldetensae
 */
public interface Callback {
    
    /**
     * Called when the operation completes successfully.
     * @param json the success payload as a JSON string
     */
    void onSuccess(String json);

    /**
     * Called when the operation fails.
     * @param error the error message or details
     */
    void onError(String error);
}
