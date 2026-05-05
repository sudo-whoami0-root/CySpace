package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.libraries.places.api.Places;

public class MainActivity extends AppCompatActivity {

    private Button signupButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        new Thread(() -> {
            if (!Places.isInitialized()) {
                Places.initialize(getApplicationContext(), "AIzaSyA-sn4ZmKDQPoVXTiShmC6Q8qCrqb-xST0");
            }
        }).start();

        setContentView(R.layout.activity_main);

        // TODO: dev skip — remove before release
//        startActivity(new Intent(this, HomeActivity.class)); finish(); return;

        signupButton = findViewById(R.id.signupButton);

        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when login button is pressed, use intent to switch to Login Activity */
                Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
                startActivity(intent);
            }
        });

        Button loginBtn = findViewById(R.id.button);
        loginBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        });

        // DEV ONLY: skip login
        Button devHomeBtn = findViewById(R.id.devHomeButton);
        devHomeBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class));
        });
    }
}