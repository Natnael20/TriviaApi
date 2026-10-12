package com.example.Cortex.components.core;

import android.app.Activity;
import android.view.Gravity;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.view.menu.MenuBuilder;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.example.Cortex.components.core.toggle.EdgeLightningSwitch;
import com.example.Cortex.R;

/**
 * Reusable drawer menu component.
 * @author Natnael Yonas Weldetensae
 */
public class Menu {

    private final Activity activity;
    private final DrawerLayout drawerLayout;
    private final LinearLayout drawerItemsContainer;
    private final EdgeLightningSwitch edgeLightningSwitch;

    public Menu(Activity activity) {
        this.activity = activity;
        this.drawerLayout = activity.findViewById(R.id.drawerLayout);
        this.drawerItemsContainer = activity.findViewById(R.id.drawerItemsContainer);
        this.edgeLightningSwitch = new EdgeLightningSwitch(activity);
    }

    /**
     * Wires the menu button and builds the drawer items.
     * @param menuButton the button that opens the drawer
     */
    public void initialize(ImageView menuButton) {
        menuButton.setOnClickListener(v ->
            drawerLayout.openDrawer(activity.findViewById(R.id.drawerPanel)));
        buildDrawerMenu();
    }

    /**
     * Unregisters listeners. Call when the host is destroyed.
     */
    public void shutdown() {
        edgeLightningSwitch.shutdown();
    }

    /**
     * Builds the drawer contents from the app 
     * menu resources and adds each item or custom control.
     */
    private void buildDrawerMenu() {
        if (drawerItemsContainer == null) return;
        drawerItemsContainer.removeAllViews();

        MenuBuilder menuBuilder = new MenuBuilder(activity);
        activity.getMenuInflater().inflate(R.menu.menu_main, menuBuilder);

        for (int i = 0; i < menuBuilder.size(); i++) {
            MenuItem item = menuBuilder.getItem(i);
            int itemId = item.getItemId();

            if (itemId == R.id.action_edge_lightning) {
                drawerItemsContainer.addView(
                    edgeLightningSwitch.createRow(item.getTitle().toString()));
            } else {
                TextView itemView = createMenuItemView(item.getTitle().toString());
                itemView.setOnClickListener(v -> handleMenuItemClick(itemId));
                drawerItemsContainer.addView(itemView);
            }
        }
    }

    /**
     * Creates a styled text row for a menu item.
     * @param title the visible text shown in the drawer
     * @return a configured TextView for the menu row
     */
    private TextView createMenuItemView(String title) {
        TextView tv = new TextView(activity);
        tv.setText(title);
        tv.setTextColor(ContextCompat.getColor(activity, R.color.text_primary));
        tv.setTextSize(16f);
        tv.setPadding(12, 0, 12, 0);
        tv.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 140));
        tv.setGravity(Gravity.CENTER_VERTICAL);
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    /**
     * Handles a selected drawer item by performing the action and closing the drawer.
     * @param itemId the selected menu item identifier
     */
    private void handleMenuItemClick(int itemId) {
        if (itemId == R.id.action_high_scores) {
            activity.moveTaskToBack(true);
        }
        drawerLayout.closeDrawer(activity.findViewById(R.id.drawerPanel));
    }
}