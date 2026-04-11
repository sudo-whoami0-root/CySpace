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
import androidx.activity.OnBackPressedCallback;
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
import com.example.app.HomeActivity;
import com.example.app.MainActivity;
import com.example.app.R;
import com.example.app.network.APIHandler;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

public class ProfileActivity extends AppCompatActivity {

    private Button editButton;
    private Button logoutButton;
    private Button deleteButton;
    private TextView usernameText;
    private TextView bioText;
    private TextView organizationsText;
    private TextView eventsText;
    private String username;
    private Button editBioButton;
    private Button saveBioButton;
    private EditText editBio;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.profile_activity);

        editButton = findViewById(R.id.btn_edit);
        logoutButton = findViewById(R.id.btn_logout);
        deleteButton = findViewById(R.id.btn_delete);
        usernameText = findViewById(R.id.text_username);
        bioText = findViewById(R.id.text_bio);
        editBioButton = findViewById(R.id.btn_edit_bio);
        saveBioButton = findViewById(R.id.btn_save_bio);
        editBio = findViewById(R.id.edit_bio);
        organizationsText = findViewById(R.id.text_organizations);
        eventsText = findViewById(R.id.text_events);
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        username = prefs.getString("username", "");
        usernameText.setText(username);

        int userId = prefs.getInt("userId", -1);
        APIHandler api = new APIHandler(this);
        api.createProfile(userId, createResponse -> {

            Log.d("PROFILE", "Profile ensured");

            api.getProfile(userId, userId, response -> {
                Log.d("PROFILE_RESPONSE", response.toString());

                try {
                    usernameText.setText(response.optString("username", "N/A"));
                    bioText.setText(response.optString("bio", "No bio"));
                    if (response.has("organizations") && !response.isNull("organizations")) {
                        JSONArray orgs = response.getJSONArray("organizations");
                        StringBuilder orgList = new StringBuilder();
                        for (int i = 0; i < orgs.length(); i++) {
                            JSONObject org = orgs.getJSONObject(i);
                            orgList.append("• ").append(org.getString("name")).append("\n");
                        }
                        organizationsText.setText(orgList.toString());
                    } else {
                        organizationsText.setText("No organizations");
                    }
                    if (response.has("createdEvents") && !response.isNull("createdEvents")) {
                        JSONArray events = response.getJSONArray("createdEvents");
                        StringBuilder eventList = new StringBuilder();
                        for (int i = 0; i < events.length(); i++) {
                            JSONObject obj = events.getJSONObject(i);
                            JSONObject event;
                            if (obj.has("event") && !obj.isNull("event")) {
                                event = obj.getJSONObject("event");
                            } else {
                                event = obj;
                            }

                            eventList.append("• ")
                                    .append(event.optString("title", "No Title"))
                                    .append("\n");
                        }
                        eventsText.setText(eventList.toString());
                    } else {
                        eventsText.setText("No events");
                    }
                } catch (Exception e) {
                    Log.e("PROFILE", "Parse error: " + e.getMessage());
                }

            }, error -> {
                Log.e("PROFILE", "Fetch error");
            });

        }, error -> {
            Log.e("PROFILE", "Create profile failed");
        });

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

        editBioButton.setOnClickListener(v -> {
            bioText.setVisibility(View.GONE);
            editBio.setVisibility(View.VISIBLE);
            saveBioButton.setVisibility(View.VISIBLE);

            editBio.setText(bioText.getText().toString());
        });

        saveBioButton.setOnClickListener(v -> {
            String newBio = editBio.getText().toString();

            try {
                JSONObject body = new JSONObject();
                body.put("bio", newBio);

                int studentId = getSharedPreferences("auth", MODE_PRIVATE).getInt("userId", -1);
                APIHandler apiBio = new APIHandler(this);

                apiBio.updateProfile(studentId, body, response -> {
                    Toast.makeText(this, "Bio updated!", Toast.LENGTH_SHORT).show();

                    // Update UI
                    bioText.setText(newBio);

                    // Switch back
                    editBio.setVisibility(View.GONE);
                    saveBioButton.setVisibility(View.GONE);
                    bioText.setVisibility(View.VISIBLE);

                }, error -> {
                    Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                    Log.e("BIO_UPDATE", "Error updating bio");
                });

            } catch (Exception e) {
                Log.e("BIO_UPDATE", "JSON error: " + e.getMessage());
            }
        });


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

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent(ProfileActivity.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });
    }

}