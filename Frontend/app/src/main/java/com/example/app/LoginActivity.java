package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app.network.APIHandler;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText usernameField = findViewById(R.id.username_edit);
        EditText passwordField = findViewById(R.id.password_edit);
        Button loginBtn = findViewById(R.id.loginBtn);
        Button backBtn = findViewById(R.id.backBtn);

        loginBtn.setOnClickListener(v -> {
            String username = usernameField.getText().toString().trim();
            String password = passwordField.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
                return;
            }
            APIHandler api = new APIHandler(this);
            api.login(username, password,
                    response -> {
                        try {
                            int userId = response.getInt("id");
                            String savedUsername = response.getString("username");
                            //String savedPassword = response.getString("password");
                            Log.d("LOGIN", "userId saved: " + userId);
                            android.content.SharedPreferences.Editor ed = getSharedPreferences("auth", MODE_PRIVATE)
                                    .edit()
                                    .putInt("userId", userId)
                                    .putString("username", savedUsername)
                                    .putString("firstName", response.getString("firstName"))
                                    .putString("lastName", response.getString("lastName"))
                                    .putString("email", response.getString("email"))
                                    .putString("role", response.optString("role", "USER"));
                            String major = response.optString("major", null);
                            if (major != null && !major.isEmpty()) ed.putString("major", major);
                            ed.apply();
                            Log.d("LOGIN CHECK", savedUsername);
                        } catch (Exception e) {
                            Log.e("LOGIN", "Failed to get id: " + e.getMessage());
                        }
                        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, HomeActivity.class));
                    },
                    error -> {
                        Toast.makeText(this, "Error: " + error.toString(), Toast.LENGTH_LONG).show();
                    });
        });

        backBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
        });
    }
}