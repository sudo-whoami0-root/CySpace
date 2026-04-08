package com.example.app.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.app.DeleteActivity;
import com.example.app.EditActivity;
import com.example.app.MainActivity;
import com.example.app.R;
import com.example.app.network.APIHandler;
import android.util.Log;
import org.json.JSONObject;

public class ProfileActivity extends AppCompatActivity {

    private Button editButton;
    private Button logoutButton;
    private Button deleteButton;
    private TextView usernameText;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.profile_activity);

        editButton = findViewById(R.id.btn_edit);
        logoutButton = findViewById(R.id.btn_logout);
        deleteButton = findViewById(R.id.btn_delete);
        usernameText = findViewById(R.id.text_username);
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        String username = prefs.getString("username", "");
        Log.d("LOGIN_RESPONSE", username);
        usernameText.setText(prefs.getString("username", ""));

        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), EditActivity.class);
                startActivity(intent);
            }
        });

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
            }
        });
        APIHandler api = new APIHandler(getApplicationContext());
        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                api.deleteRequestByCredentials(username,
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Intent intent = new Intent(getApplicationContext(), DeleteActivity.class);
                                startActivity(intent);
                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                Log.e("VOLLEY", "Error class: " + error.getClass().getSimpleName());

                                if (error.networkResponse != null) {
                                    Log.e("VOLLEY", "Status code: " + error.networkResponse.statusCode);
                                    Log.e("VOLLEY", "Body: " + new String(error.networkResponse.data));
                                } else {
                                    Log.e("VOLLEY", "No network response (timeout or connection issue)");
                                }
                            }

                        }
                );

            }
        });
    }
}