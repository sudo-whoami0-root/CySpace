package com.example.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.libraries.places.api.Places;
import com.android.volley.VolleyError;
import com.example.app.network.APIHandler;
import com.example.app.ui.ProfileActivity;
import com.example.app.ui.organizations.OrganizationsActivity;

import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app.databinding.ActivityHomeBinding;

public class HomeActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private DrawerLayout drawerLayout;
    private NavController navController;

    private LinearLayout tabHangout;
    private LinearLayout tabHome;
    private LinearLayout tabEvents;
    private FrameLayout containerHangout, containerHome, containerEvents;
    private View activeBgHangout, activeBgHome, activeBgEvents;
    private ImageView iconHangout, iconHome, iconEvents;
    private TextView labelHangout, labelHome, labelEvents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityHomeBinding binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        drawerLayout = binding.drawerLayout;

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_home);
        assert navHostFragment != null;
        navController = navHostFragment.getNavController();

        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_hangout, R.id.nav_events, R.id.nav_settings)
                .setOpenableLayout(binding.drawerLayout)
                .build();

        wireDrawer();

        // Dynamic title
        TextView navTitle = findViewById(R.id.navTitle);
        com.example.app.ui.NavController customNav = new com.example.app.ui.NavController(navTitle);
        customNav.setPage("home");
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            if (destination.getId() == R.id.nav_home) customNav.setPage("home");
            else if (destination.getId() == R.id.nav_hangout) customNav.setPage("hangout");
            else if (destination.getId() == R.id.nav_events) customNav.setPage("events");
        });

        // Bottom Nav
        tabHangout = findViewById(R.id.tabHangout);
        tabHome = findViewById(R.id.tabHome);
        tabEvents = findViewById(R.id.tabEvents);

        containerHangout = findViewById(R.id.iconContainerHangout);
        containerHome = findViewById(R.id.iconContainerHome);
        containerEvents = findViewById(R.id.iconContainerEvents);

        activeBgHangout = findViewById(R.id.activeBgHangout);
        activeBgHome = findViewById(R.id.activeBgHome);
        activeBgEvents = findViewById(R.id.activeBgEvents);

        iconHangout = findViewById(R.id.iconHangout);
        iconHome = findViewById(R.id.iconHome);
        iconEvents = findViewById(R.id.iconEvents);

        labelHangout = findViewById(R.id.labelHangout);
        labelHome = findViewById(R.id.labelHome);
        labelEvents = findViewById(R.id.labelEvents);

        activateTab(tabHome, containerHome, activeBgHome, iconHome, labelHome);

        tabHangout.setOnClickListener(v -> {
            navController.navigate(R.id.nav_hangout);
            resetTab(tabHome, containerHome, activeBgHome, iconHome, labelHome);
            resetTab(tabEvents, containerEvents, activeBgEvents, iconEvents, labelEvents);
            activateTab(tabHangout, containerHangout, activeBgHangout, iconHangout, labelHangout);
        });

        tabHome.setOnClickListener(v -> {
            navController.navigate(R.id.nav_home);
            resetTab(tabHangout, containerHangout, activeBgHangout, iconHangout, labelHangout);
            resetTab(tabEvents, containerEvents, activeBgEvents, iconEvents, labelEvents);
            activateTab(tabHome, containerHome, activeBgHome, iconHome, labelHome);
        });

        tabEvents.setOnClickListener(v -> {
            navController.navigate(R.id.nav_events);
            resetTab(tabHangout, containerHangout, activeBgHangout, iconHangout, labelHangout);
            resetTab(tabHome, containerHome, activeBgHome, iconHome, labelHome);
            activateTab(tabEvents, containerEvents, activeBgEvents, iconEvents, labelEvents);
        });

        handleNavIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleNavIntent(intent);
    }

    private void handleNavIntent(Intent intent) {
        if (intent == null) return;
        String target = intent.getStringExtra(ProfileActivity.EXTRA_NAV_TARGET);
        if (target == null) return;
        switch (target) {
            case ProfileActivity.NAV_HANGOUT: tabHangout.performClick(); break;
            case ProfileActivity.NAV_EVENTS: tabEvents.performClick(); break;
            case ProfileActivity.NAV_HOME: tabHome.performClick(); break;
        }
        intent.removeExtra(ProfileActivity.EXTRA_NAV_TARGET);
    }

    private void wireDrawer() {
        ImageButton closeBtn = findViewById(R.id.drawerCloseButton);
        LinearLayout profileItem = findViewById(R.id.drawerItemProfile);
        LinearLayout clubsItem = findViewById(R.id.drawerItemClubs);
        LinearLayout mapItem = findViewById(R.id.drawerItemMap);
        LinearLayout cyborgItem = findViewById(R.id.drawerItemCyborg);
        LinearLayout adminItem = findViewById(R.id.drawerItemAdmin);
        LinearLayout settingsItem = findViewById(R.id.drawerItemSettings);
        LinearLayout deleteItem = findViewById(R.id.drawerItemDelete);
        LinearLayout logoutItem = findViewById(R.id.drawerItemLogout);

        closeBtn.setOnClickListener(v -> closeDrawer());

        cyborgItem.setOnClickListener(v -> {
            closeDrawer();
            startActivity(new Intent(getApplicationContext(),
                    com.example.app.ui.cyborg.CyBorgActivity.class));
        });

        profileItem.setOnClickListener(v -> {
            closeDrawer();
            Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        clubsItem.setOnClickListener(v -> {
            closeDrawer();
            startActivity(new Intent(getApplicationContext(), OrganizationsActivity.class));
        });

        mapItem.setOnClickListener(v -> {
            closeDrawer();
            startActivity(new Intent(getApplicationContext(), MapActivity.class));
        });

        adminItem.setOnClickListener(v -> {
            closeDrawer();
            startActivity(new Intent(getApplicationContext(),
                    com.example.app.ui.admin.AdminPanelActivity.class));
        });

        settingsItem.setOnClickListener(v -> {
            Toast.makeText(this, "Settings coming soon", Toast.LENGTH_SHORT).show();
            closeDrawer();
        });

        deleteItem.setOnClickListener(v -> {
            closeDrawer();
            SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
            String username = prefs.getString("username", "");
            if (username.isEmpty()) {
                Toast.makeText(this, "Not logged in — please log in again", Toast.LENGTH_LONG).show();
                return;
            }
            APIHandler api = new APIHandler(this);
            api.deleteRequestByCredentials(username,
                    response -> startActivity(new Intent(this, DeleteActivity.class)),
                    (VolleyError error) -> {
                        int status = error.networkResponse != null ? error.networkResponse.statusCode : -1;
                        String body = "";
                        if (error.networkResponse != null && error.networkResponse.data != null) {
                            body = new String(error.networkResponse.data);
                        }
                        Log.e("DELETE", "Request failed status=" + status + " body=" + body, error);
                        String msg = status == 404 ? "Account not found"
                                : status == -1 ? "Network error — check connection"
                                : status >= 500 ? "Server error (" + status + ") — email service may be down"
                                : "Delete request failed (" + status + ")";
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    });
        });

        logoutItem.setOnClickListener(v -> {
            closeDrawer();
            getSharedPreferences("auth", MODE_PRIVATE).edit().clear().apply();
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        });
    }

    private void activateTab(LinearLayout tab, FrameLayout container, View bg, ImageView icon, TextView label) {
        int size = dpToPx(64);
        ViewGroup.LayoutParams params = container.getLayoutParams();
        params.width = size;
        params.height = size;
        container.setLayoutParams(params);
        container.setRotation(-2f);
        bg.setVisibility(View.VISIBLE);
        icon.setSelected(true);
        label.setVisibility(View.GONE);
        tab.setTranslationY(-dpToPx(8));
    }

    private void resetTab(LinearLayout tab, FrameLayout container, View bg, ImageView icon, TextView label) {
        int size = dpToPx(32);
        ViewGroup.LayoutParams params = container.getLayoutParams();
        params.width = size;
        params.height = size;
        container.setLayoutParams(params);
        container.setRotation(0f);
        bg.setVisibility(View.GONE);
        icon.setSelected(false);
        label.setVisibility(View.VISIBLE);
        tab.setTranslationY(0);
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

@Override
    public boolean onSupportNavigateUp() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_home);
        NavController navController = navHostFragment.getNavController();
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    public void openDrawer() {
        drawerLayout.openDrawer(GravityCompat.START);
    }

    public void closeDrawer() {
        drawerLayout.closeDrawer(GravityCompat.START);
    }
}
