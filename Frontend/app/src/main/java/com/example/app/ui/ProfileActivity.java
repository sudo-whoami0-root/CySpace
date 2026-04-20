package com.example.app.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app.EditActivity;
import com.example.app.HomeActivity;
import com.example.app.R;
import com.example.app.network.APIHandler;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

public class ProfileActivity extends AppCompatActivity {

    public static final String EXTRA_NAV_TARGET = "nav_target";
    public static final String NAV_HANGOUT = "hangout";
    public static final String NAV_HOME = "home";
    public static final String NAV_EVENTS = "events";

    private Button editButton;
    private TextView usernameText;
    private TextView bioText;
    private LinearLayout orgListContainer;
    private LinearLayout hostingListContainer;
    private String username;
    private Button editBioButton;
    private Button saveBioButton;
    private EditText editBio;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profile_activity);

        editButton = findViewById(R.id.btn_edit);
        usernameText = findViewById(R.id.text_username);
        bioText = findViewById(R.id.text_bio);
        editBioButton = findViewById(R.id.btn_edit_bio);
        saveBioButton = findViewById(R.id.btn_save_bio);
        editBio = findViewById(R.id.edit_bio);
        orgListContainer = findViewById(R.id.orgListContainer);
        hostingListContainer = findViewById(R.id.hostingListContainer);

        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        username = prefs.getString("username", "");
        usernameText.setText(username);

        // Top bar hamburger → return to Home
        ImageButton backBtn = findViewById(R.id.profileMenuBackButton);
        backBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class)
                    .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
            finish();
        });

        wireBottomNav();

        int userId = prefs.getInt("userId", -1);
        APIHandler api = new APIHandler(this);
        api.createProfile(userId, createResponse -> {
            Log.d("PROFILE", "Profile ensured");

            api.getProfile(userId, userId, response -> {
                Log.d("PROFILE_RESPONSE", response.toString());

                try {
                    usernameText.setText(response.optString("username", "N/A"));
                    bioText.setText(response.optString("bio", "No bio"));

                    orgListContainer.removeAllViews();
                    if (response.has("organizations") && !response.isNull("organizations")) {
                        JSONArray orgs = response.getJSONArray("organizations");
                        LayoutInflater inflater = LayoutInflater.from(this);
                        for (int i = 0; i < orgs.length(); i++) {
                            JSONObject org = orgs.getJSONObject(i);
                            View row = inflater.inflate(R.layout.include_profile_org_item, orgListContainer, false);
                            ((TextView) row.findViewById(R.id.orgName)).setText(org.optString("name", ""));
                            ((TextView) row.findViewById(R.id.orgRole)).setText(org.optString("role", "Member"));
                            orgListContainer.addView(row);
                        }
                        if (orgs.length() == 0) addEmptyState(orgListContainer, "No organizations");
                    } else {
                        addEmptyState(orgListContainer, "No organizations");
                    }

                    hostingListContainer.removeAllViews();
                    if (response.has("createdEvents") && !response.isNull("createdEvents")) {
                        JSONArray events = response.getJSONArray("createdEvents");
                        LayoutInflater inflater = LayoutInflater.from(this);
                        for (int i = 0; i < events.length(); i++) {
                            JSONObject obj = events.getJSONObject(i);
                            JSONObject event = (obj.has("event") && !obj.isNull("event"))
                                    ? obj.getJSONObject("event") : obj;
                            View row = inflater.inflate(R.layout.include_profile_hosting_item, hostingListContainer, false);
                            ((TextView) row.findViewById(R.id.hostTitle)).setText(event.optString("title", "No Title"));
                            ((TextView) row.findViewById(R.id.hostDate)).setText(event.optString("date", ""));
                            int rsvps = event.optInt("attendees", event.optInt("rsvps", 0));
                            ((TextView) row.findViewById(R.id.hostRsvps)).setText(rsvps + " RSVPs");
                            hostingListContainer.addView(row);
                        }
                        if (events.length() == 0) addEmptyState(hostingListContainer, "No events");
                    } else {
                        addEmptyState(hostingListContainer, "No events");
                    }
                } catch (Exception e) {
                    Log.e("PROFILE", "Parse error: " + e.getMessage());
                }

            }, error -> Log.e("PROFILE", "Fetch error"));

        }, error -> Log.e("PROFILE", "Create profile failed"));

        editButton.setOnClickListener(v ->
                startActivity(new Intent(getApplicationContext(), EditActivity.class)));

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
                    bioText.setText(newBio);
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

    private void addEmptyState(LinearLayout container, String message) {
        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setTextColor(0xFF6B7280);
        tv.setTextSize(13);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int pad = (int) (6 * getResources().getDisplayMetrics().density);
        lp.setMargins(pad, pad, pad, pad);
        tv.setLayoutParams(lp);
        container.addView(tv);
    }

    private void wireBottomNav() {
        LinearLayout tabHangout = findViewById(R.id.tabHangout);
        LinearLayout tabHome = findViewById(R.id.tabHome);
        LinearLayout tabEvents = findViewById(R.id.tabEvents);

        tabHangout.setOnClickListener(v -> openHomeWithTab(NAV_HANGOUT));
        tabHome.setOnClickListener(v -> openHomeWithTab(NAV_HOME));
        tabEvents.setOnClickListener(v -> openHomeWithTab(NAV_EVENTS));
    }

    private void openHomeWithTab(String target) {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra(EXTRA_NAV_TARGET, target);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
