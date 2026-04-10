package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.app.network.APIHandler;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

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
                            getSharedPreferences("auth", MODE_PRIVATE)
                                    .edit()
                                    .putInt("userId", userId)
                                    .putString("username", savedUsername)
                                    //.putString("password", savedPassword)
                                    .putString("firstName", response.getString("firstName"))
                                    .putString("lastName", response.getString("lastName"))
                                    .putString("email", response.getString("email"))
                                    .apply();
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