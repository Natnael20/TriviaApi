package com.example.Cortex.components.core.toggle;

import android.app.Activity;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.Cortex.R;
import com.example.Cortex.listener.EdgeLightningListener;
import com.example.Cortex.manager.EdgeLightningManager;

/**
 * A switch row for the Edge Lightning toggle.
 * Owns the switch widget and keeps it in sync with the manager.
 * @author Natnael Yonas Weldetensae
 */
public class EdgeLightningSwitch implements EdgeLightningListener {

    private final Activity activity;
    private final EdgeLightningManager edgeManager;

    private Switch toggleSwitch;

    public EdgeLightningSwitch(Activity activity) {
        this.activity = activity;
        this.edgeManager = EdgeLightningManager.getInstance(activity);
        this.edgeManager.addListener(this);
    }

    /**
     * Builds and returns the row containing the label and switch.
     *
     * @param title The label to display beside the switch
     * @return The assembled row view
     */
    public LinearLayout createRow(String title) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 140));
        row.setPadding(12, 0, 12, 0);

        TextView label = new TextView(activity);
        label.setText(title);
        label.setTextColor(ContextCompat.getColor(activity, R.color.text_primary));
        label.setTextSize(16f);
        label.setLayoutParams(new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        toggleSwitch = new Switch(activity);
        toggleSwitch.setChecked(edgeManager.isEnabled());
        toggleSwitch.setOnCheckedChangeListener((btn, checked) ->
            edgeManager.setEnabled(checked));

        row.addView(label);
        row.addView(toggleSwitch);
        row.setOnClickListener(v -> edgeManager.toggle());

        return row;
    }

    @Override
    public void onEdgeLightningChanged(boolean on) {
        if (toggleSwitch != null) toggleSwitch.setChecked(on);
    }

    /**
     * Unregisters this listener from the manager. Call from the host's onDestroy.
     */
    public void shutdown() {
        edgeManager.removeListener(this);
    }
}