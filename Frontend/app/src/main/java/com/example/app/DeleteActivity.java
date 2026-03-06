package com.example.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.Button;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.app.network.APIHandler;

import org.json.JSONObject;

public class DeleteActivity extends AppCompatActivity {

    private EditText enterUsername;
    private EditText enterCode;
    private String username;
    private Button deleteButton;
    private String token;


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_delete);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.signup), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        enterUsername = findViewById(R.id.delete_enter_username);
        enterCode = findViewById(R.id.delete_enter_code);
        deleteButton = findViewById(R.id.deleteButton);
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        enterUsername.setText(prefs.getString("username", ""));
        username = enterUsername.getText().toString();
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

    }


}