package com.example.app.ui.organizations;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app.HomeActivity;
import com.example.app.MainActivity;
import com.example.app.R;
import com.example.app.model.RoleResolver;
import com.example.app.network.APIHandler;

import org.json.JSONArray;
import org.json.JSONObject;

public class OrganizationsActivity extends AppCompatActivity {

    private LinearLayout container;
    private APIHandler api;
    private TextView btnAddOrganization;
    private ImageButton backButton;
    private EditText searchInput;

    private JSONArray allOrganizations = new JSONArray();
    private String searchQuery = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_organizations);

        container = findViewById(R.id.organizationsContainer);
        api = new APIHandler(this);
        btnAddOrganization = findViewById(R.id.addOrganization);
        backButton = findViewById(R.id.orgBackButton);
        searchInput = findViewById(R.id.orgSearchInput);
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);

        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                searchQuery = s.toString().trim().toLowerCase();
                renderOrganizations();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadOrganizations();

        btnAddOrganization.setOnClickListener(v -> {
            OrganizationsCreateDialogFragment dialog = new OrganizationsCreateDialogFragment();
            dialog.setOnOrganizationCreatedListener(org -> {
                try {
                    JSONObject body = new JSONObject();
                    body.put("name", org.getString("name"));
                    body.put("description", org.getString("description"));
                    body.put("creatorId", prefs.getInt("userId", -1));
                    api.createOrganization(body,
                            response -> loadOrganizations(),
                            error -> Toast.makeText(this, "Failed to create organization", Toast.LENGTH_SHORT).show()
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
                    allOrganizations = response;
                    renderOrganizations();
                },
                error -> error.printStackTrace()
        );
    }

    private void renderOrganizations() {
        container.removeAllViews();
        for (int i = 0; i < allOrganizations.length(); i++) {
            try {
                JSONObject org = allOrganizations.getJSONObject(i);
                if (matchesSearch(org)) {
                    addOrganizationCard(org);
                }
            } catch (Exception e) {
                Log.e("ORG_DEBUG", "render fail", e);
            }
        }
    }

    private boolean matchesSearch(JSONObject org) {
        if (searchQuery.isEmpty()) return true;
        String name = org.optString("name", "").toLowerCase();
        String desc = org.optString("description", "").toLowerCase();
        return name.contains(searchQuery) || desc.contains(searchQuery);
    }

    private void addOrganizationCard(JSONObject org) {
        View card = LayoutInflater.from(this)
                .inflate(R.layout.organizations_item_card, container, false);

        TextView name = card.findViewById(R.id.orgName);
        TextView description = card.findViewById(R.id.orgDescription);
        TextView members = card.findViewById(R.id.orgMembers);
        TextView hint = card.findViewById(R.id.orgHint);

        name.setText(org.optString("name", "No Name"));
        description.setText(org.optString("description", ""));

        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);
        boolean isAdmin = RoleResolver.isAdmin(prefs);

        boolean isMember = false;
        boolean isCreator = false;
        int memberCount = 0;

        try {
            JSONObject creator = org.optJSONObject("creator");
            if (creator != null && creator.optInt("id", -1) == userId) {
                isCreator = true;
                isMember = true;
            }

            JSONArray membersArr = org.optJSONArray("members");
            if (membersArr != null) {
                memberCount = membersArr.length();
                for (int i = 0; i < membersArr.length(); i++) {
                    JSONObject m = membersArr.getJSONObject(i);
                    if (m.optInt("id", -1) == userId) {
                        isMember = true;
                        break;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        members.setText(getString(R.string.orgs_members_count, memberCount));

        if (isCreator) {
            hint.setText(R.string.orgs_card_hint_edit);
        } else if (isMember) {
            hint.setText(R.string.orgs_card_hint_leave);
        } else {
            hint.setText(R.string.orgs_card_hint_join);
        }

        final boolean finalIsMember = isMember;
        final boolean finalIsCreator = isCreator;
        final boolean finalIsAdmin = isAdmin;

        if (finalIsCreator || finalIsAdmin) {
            hint.setText(R.string.orgs_card_hint_edit);
        }

        card.setOnClickListener(v -> {
            if (finalIsCreator || finalIsAdmin) {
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

        int requesterId = getSharedPreferences("auth", MODE_PRIVATE).getInt("userId", -1);

        dialog.setOnOrganizationActionListener(new EditOrganizationDialogFragment.OnOrganizationActionListener() {
            @Override
            public void onEdit(String id, JSONObject updatedOrg) {
                api.updateOrganization(id, requesterId, updatedOrg,
                        response -> loadOrganizations(),
                        error -> Toast.makeText(OrganizationsActivity.this,
                                "Failed to update organization",
                                Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onDelete(String id) {
                api.deleteOrganization(id, requesterId,
                        response -> loadOrganizations(),
                        error -> Toast.makeText(OrganizationsActivity.this,
                                "Failed to delete organization",
                                Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onManageStaff(String id) {
                long orgIdLong;
                try {
                    orgIdLong = Long.parseLong(id);
                } catch (NumberFormatException e) {
                    return;
                }
                OrganizationStaffDialogFragment staffDialog =
                        OrganizationStaffDialogFragment.newInstance(orgIdLong);
                staffDialog.show(getSupportFragmentManager(), "manage_staff");
            }
        });

        dialog.show(getSupportFragmentManager(), "edit_org");
    }
}
