package com.example.app.ui.organizations;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Response;
import com.example.app.R;
import com.example.app.network.APIHandler;

import org.json.JSONArray;
import org.json.JSONObject;

public class OrganizationsActivity extends AppCompatActivity {

    private LinearLayout container;
    private APIHandler api;
    private Button btnAddOrganization;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_organizations);

        container = findViewById(R.id.organizationsContainer);
        api = new APIHandler(this);
        btnAddOrganization = findViewById(R.id.addOrganization);
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        loadOrganizations();
        btnAddOrganization.setOnClickListener(v -> {
            OrganizationsCreateDialogFragment dialog = new OrganizationsCreateDialogFragment();
            dialog.setOnOrganizationCreatedListener(org -> {
                // Send to backend
                try {
                    JSONObject body = new JSONObject();
                    body.put("name", org.getString("name"));
                    body.put("description", org.getString("description"));
                    body.put("creatorId", prefs.getInt("userId", -1));
                    api.createOrganization(body,
                            response -> loadOrganizations(),
                            error -> {
                                Toast.makeText(this, "Failed to create organization", Toast.LENGTH_SHORT).show();
                            }
                    );
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            dialog.show(getSupportFragmentManager(), "create_org");
        });
    }

    private void loadOrganizations() {
        api.getOrganizations(
                response -> {
                    try {
                        container.removeAllViews();
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject org = response.getJSONObject(i);
                            Log.d("ORG_DEBUG", "Org: " + org.toString());
                            addOrganizationCard(org);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> error.printStackTrace()
        );
    }

    private void addOrganizationCard(JSONObject org) {
        View card = LayoutInflater.from(this)
                .inflate(R.layout.organizations_item_card, container, false);

        TextView name = card.findViewById(R.id.orgName);
        TextView description = card.findViewById(R.id.orgDescription);

        name.setText(org.optString("name", "No Name"));
        description.setText(org.optString("description", ""));

        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);

        boolean isMember = false;
        boolean isCreator = false;

        try {
            JSONObject creator = org.getJSONObject("creator");
            if (creator.getInt("id") == userId) {
                isCreator = true;
                isMember = true;
            }

            JSONArray members = org.optJSONArray("members");
            if (members != null) {
                for (int i = 0; i < members.length(); i++) {
                    JSONObject m = members.getJSONObject(i);
                    if (m.getInt("id") == userId) {
                        isMember = true;
                        break;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        final boolean finalIsMember = isMember;
        final boolean finalIsCreator = isCreator;

        card.setOnClickListener(v -> {

            if (finalIsCreator) {
                openEditDialog(org);

            } else if (finalIsMember) {
                api.leaveOrganization(org.optString("id"), userId,
                        response -> {
                            Toast.makeText(this, "Left organization", Toast.LENGTH_SHORT).show();
                            loadOrganizations();
                        },
                        error -> Toast.makeText(this, "Failed to leave", Toast.LENGTH_SHORT).show()
                );

            } else {
                api.joinOrganization(org.optString("id"), userId,
                        response -> {
                            Toast.makeText(this, "Joined organization", Toast.LENGTH_SHORT).show();
                            loadOrganizations();
                        },
                        error -> Toast.makeText(this, "Failed to join", Toast.LENGTH_SHORT).show()
                );
            }
        });

        container.addView(card);
    }
    private void openEditDialog(JSONObject org) {
        EditOrganizationDialogFragment dialog = new EditOrganizationDialogFragment();
        dialog.setOrganization(org);

        dialog.setOnOrganizationActionListener(new EditOrganizationDialogFragment.OnOrganizationActionListener() {

            @Override
            public void onEdit(String id, JSONObject updatedOrg) {
                api.updateOrganization(id, updatedOrg,
                        response -> loadOrganizations(),
                        error -> Toast.makeText(OrganizationsActivity.this,
                                "Failed to update organization",
                                Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onDelete(String id) {
                api.deleteOrganization(id,
                        response -> loadOrganizations(),
                        error -> Toast.makeText(OrganizationsActivity.this,
                                "Failed to delete organization",
                                Toast.LENGTH_SHORT).show());
            }
        });

        dialog.show(getSupportFragmentManager(), "edit_org");
    }
}