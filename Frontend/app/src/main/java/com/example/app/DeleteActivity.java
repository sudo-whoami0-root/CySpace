package com.example.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app.network.APIHandler;

public class DeleteActivity extends AppCompatActivity {

    private EditText enterUsername;
    private EditText enterCode;
    private Button deleteButton;
    private Button backButton;
    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete);

        enterUsername = findViewById(R.id.delete_enter_username);
        enterCode = findViewById(R.id.delete_enter_code);
        deleteButton = findViewById(R.id.deleteButton);
        backButton = findViewById(R.id.deleteBackBtn);

        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        enterUsername.setText(prefs.getString("username", ""));

        APIHandler api = new APIHandler(getApplicationContext());

        deleteButton.setOnClickListener(v -> {
            token = enterCode.getText().toString();
            new AlertDialog.Builder(DeleteActivity.this)
                    .setTitle("Delete Account")
                    .setMessage("Are you sure you want to delete your account?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        api.deleteConfirmByCredentials(token,
                                response -> {
                                    Toast.makeText(getApplicationContext(), "Account deleted", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(getApplicationContext(), MainActivity.class));
                                },
                                error -> {
                                    Toast.makeText(getApplicationContext(), "Failed to delete account", Toast.LENGTH_SHORT).show();
                                });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        backButton.setOnClickListener(v -> finish());
    }
}
