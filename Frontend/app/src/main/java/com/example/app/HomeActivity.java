package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;


import com.example.app.ui.ProfileActivity;
import com.google.android.material.navigation.NavigationView;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityHomeBinding binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        drawerLayout = binding.drawerLayout;
        NavigationView navigationView = binding.navigationView;

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_home);
        assert navHostFragment != null;
        NavController navController = navHostFragment.getNavController();

        // Navigation Config
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_hangout, R.id.nav_events, R.id.nav_settings)
                .setOpenableLayout(binding.drawerLayout)
                .build();

        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_profile) {
                Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            } else if (id == R.id.nav_settings) {
                //TODO: open settings
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Dynamic title
        TextView navTitle = findViewById(R.id.navTitle);
        com.example.app.ui.NavController customNav = new com.example.app.ui.NavController(navTitle);
        customNav.setPage("home"); // start destination
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            if (destination.getId() == R.id.nav_home)    customNav.setPage("home");
            else if (destination.getId() == R.id.nav_hangout) customNav.setPage("hangout");
            else if (destination.getId() == R.id.nav_events)  customNav.setPage("events");
        });


        // Bottom Nav
        LinearLayout tabHangout = findViewById(R.id.tabHangout);
        LinearLayout tabHome    = findViewById(R.id.tabHome);
        LinearLayout tabEvents  = findViewById(R.id.tabEvents);

        FrameLayout containerHangout = findViewById(R.id.iconContainerHangout);
        FrameLayout containerHome    = findViewById(R.id.iconContainerHome);
        FrameLayout containerEvents  = findViewById(R.id.iconContainerEvents);

        View activeBgHangout = findViewById(R.id.activeBgHangout);
        View activeBgHome    = findViewById(R.id.activeBgHome);
        View activeBgEvents  = findViewById(R.id.activeBgEvents);

        ImageView iconHangout = findViewById(R.id.iconHangout);
        ImageView iconHome    = findViewById(R.id.iconHome);
        ImageView iconEvents  = findViewById(R.id.iconEvents);

        TextView labelHangout = findViewById(R.id.labelHangout);
        TextView labelHome    = findViewById(R.id.labelHome);
        TextView labelEvents  = findViewById(R.id.labelEvents);

        // Home is the start destination
        activateTab(tabHome, containerHome, activeBgHome, iconHome, labelHome);

        tabHangout.setOnClickListener(v -> {
            navController.navigate(R.id.nav_hangout);
            resetTab(tabHome,    containerHome,    activeBgHome,    iconHome,    labelHome);
            resetTab(tabEvents,  containerEvents,  activeBgEvents,  iconEvents,  labelEvents);
            activateTab(tabHangout, containerHangout, activeBgHangout, iconHangout, labelHangout);
        });

        tabHome.setOnClickListener(v -> {
            navController.navigate(R.id.nav_home);
            resetTab(tabHangout, containerHangout, activeBgHangout, iconHangout, labelHangout);
            resetTab(tabEvents,  containerEvents,  activeBgEvents,  iconEvents,  labelEvents);
            activateTab(tabHome, containerHome, activeBgHome, iconHome, labelHome);
        });

        tabEvents.setOnClickListener(v -> {
            navController.navigate(R.id.nav_events);
            resetTab(tabHangout, containerHangout, activeBgHangout, iconHangout, labelHangout);
            resetTab(tabHome,    containerHome,    activeBgHome,    iconHome,    labelHome);
            activateTab(tabEvents, containerEvents, activeBgEvents, iconEvents, labelEvents);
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
    public boolean onCreateOptionsMenu(Menu menu) {
        if (findViewById(R.id.nav_view) == null) {
            getMenuInflater().inflate(R.menu.overflow, menu);
        }
        return true;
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