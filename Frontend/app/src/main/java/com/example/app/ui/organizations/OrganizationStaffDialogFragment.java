package com.example.app.ui.organizations;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.app.R;
import com.example.app.network.APIHandler;

import org.json.JSONArray;
import org.json.JSONObject;

public class OrganizationStaffDialogFragment extends DialogFragment {

    private static final String ARG_ORG_ID = "orgId";

    private long orgId;
    private int requesterId;
    private APIHandler api;
    private LinearLayout staffListContainer;
    private TextView staffEmpty;
    private LinearLayout membersListContainer;
    private TextView membersEmpty;

    public static OrganizationStaffDialogFragment newInstance(long orgId) {
        OrganizationStaffDialogFragment frag = new OrganizationStaffDialogFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_ORG_ID, orgId);
        frag.setArguments(args);
        return frag;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_FRAME, android.R.style.Theme_Translucent_NoTitleBar);
        if (getArguments() != null) {
            orgId = getArguments().getLong(ARG_ORG_ID, -1);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            Window window = getDialog().getWindow();
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.organizations_staff_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        api = new APIHandler(requireContext());
        SharedPreferences auth = requireContext().getSharedPreferences("auth", Context.MODE_PRIVATE);
        requesterId = auth.getInt("userId", -1);

        View closeBtn = view.findViewById(R.id.btnCloseStaff);
        closeBtn.setOnClickListener(v -> dismiss());

        EditText usernameInput = view.findViewById(R.id.staffUsernameInput);
        TextView btnAdd = view.findViewById(R.id.btnAddStaff);
        staffListContainer = view.findViewById(R.id.staffListContainer);
        staffEmpty = view.findViewById(R.id.staffEmpty);
        membersListContainer = view.findViewById(R.id.membersListContainer);
        membersEmpty = view.findViewById(R.id.membersEmpty);

        loadStaff();

        btnAdd.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            if (username.isEmpty()) return;

            api.getAllUsers(users -> {
                Integer foundId = null;
                for (int i = 0; i < users.length(); i++) {
                    JSONObject u = users.optJSONObject(i);
                    if (u == null) continue;
                    if (username.equalsIgnoreCase(u.optString("username", ""))) {
                        foundId = u.optInt("id", -1);
                        break;
                    }
                }
                if (foundId == null || foundId == -1) {
                    Toast.makeText(requireContext(), "User not found", Toast.LENGTH_SHORT).show();
                    return;
                }

                final int staffUserId = foundId;
                api.joinOrganization(String.valueOf(orgId), staffUserId,
                        joinResp -> promoteToStaff(staffUserId, usernameInput),
                        joinErr -> promoteToStaff(staffUserId, usernameInput));
            }, err -> Toast.makeText(requireContext(), "Failed to look up user", Toast.LENGTH_SHORT).show());
        });
    }

    private void promoteToStaff(int staffUserId, EditText usernameInput) {
        api.addOrgStaff(orgId, requesterId, staffUserId,
                resp -> {
                    Toast.makeText(requireContext(), "Staff added", Toast.LENGTH_SHORT).show();
                    usernameInput.setText("");
                    loadStaff();
                },
                err -> Toast.makeText(requireContext(), "Failed to add staff", Toast.LENGTH_SHORT).show());
    }

    private void loadStaff() {
        api.getOrganizationRoles(orgId, roles -> {
            staffListContainer.removeAllViews();
            membersListContainer.removeAllViews();
            int staffCount = 0;
            int memberCount = 0;
            LayoutInflater inflater = LayoutInflater.from(requireContext());

            for (int i = 0; i < roles.length(); i++) {
                JSONObject entry = roles.optJSONObject(i);
                if (entry == null) continue;
                String role = entry.optString("role", "MEMBER").toUpperCase();

                JSONObject user = entry.optJSONObject("user");
                if (user == null) continue;
                final int rowUserId = user.optInt("id", -1);
                String username = user.optString("username", "");
                if (rowUserId == -1) continue;

                if ("STAFF".equals(role)) {
                    View row = inflater.inflate(R.layout.organizations_staff_row, staffListContainer, false);
                    ((TextView) row.findViewById(R.id.staffName)).setText(username);
                    row.findViewById(R.id.btnRemoveStaff).setOnClickListener(v ->
                            api.removeOrgStaff(orgId, rowUserId, requesterId,
                                    resp -> {
                                        Toast.makeText(requireContext(), "Staff removed", Toast.LENGTH_SHORT).show();
                                        loadStaff();
                                    },
                                    err -> Toast.makeText(requireContext(), "Failed to remove staff", Toast.LENGTH_SHORT).show()));
                    staffListContainer.addView(row);
                    staffCount++;
                } else if ("MEMBER".equals(role)) {
                    View row = inflater.inflate(R.layout.organizations_member_row, membersListContainer, false);
                    ((TextView) row.findViewById(R.id.memberName)).setText(username);
                    row.findViewById(R.id.btnPromoteMember).setOnClickListener(v ->
                            api.addOrgStaff(orgId, requesterId, rowUserId,
                                    resp -> {
                                        Toast.makeText(requireContext(), "Promoted to staff", Toast.LENGTH_SHORT).show();
                                        loadStaff();
                                    },
                                    err -> Toast.makeText(requireContext(), "Failed to promote", Toast.LENGTH_SHORT).show()));
                    membersListContainer.addView(row);
                    memberCount++;
                }
            }

            staffEmpty.setVisibility(staffCount == 0 ? View.VISIBLE : View.GONE);
            membersEmpty.setVisibility(memberCount == 0 ? View.VISIBLE : View.GONE);
        }, err -> {
            staffEmpty.setVisibility(View.VISIBLE);
            membersEmpty.setVisibility(View.VISIBLE);
        });
    }
}
