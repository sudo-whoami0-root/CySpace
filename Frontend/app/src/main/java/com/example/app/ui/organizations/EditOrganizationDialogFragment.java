package com.example.app.ui.organizations;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.app.R;

import org.json.JSONObject;
import org.json.JSONException;

public class EditOrganizationDialogFragment extends DialogFragment {

    private JSONObject organization;
    private OnOrganizationActionListener listener;

    public interface OnOrganizationActionListener {
        void onEdit(String id, JSONObject updatedOrg);
        void onDelete(String id);
    }

    public void setOrganization(JSONObject org) {
        this.organization = org;
    }

    public void setOnOrganizationActionListener(OnOrganizationActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        View view = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_create_organization, null);

        EditText nameInput = view.findViewById(R.id.org_name_input);
        EditText descriptionInput = view.findViewById(R.id.org_description_input);

        try {
            nameInput.setText(organization.getString("name"));
            descriptionInput.setText(organization.getString("description"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new AlertDialog.Builder(requireContext())
                .setTitle("Edit Organization")
                .setView(view)

                // EDIT BUTTON
                .setPositiveButton("Edit", (dialog, which) -> {
                    try {
                        JSONObject updated = new JSONObject();
                        updated.put("name", nameInput.getText().toString().trim());
                        updated.put("description", descriptionInput.getText().toString().trim());

                        if (listener != null) {
                            listener.onEdit(organization.getString("id"), updated);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                })

                // DELETE BUTTON
                .setNeutralButton("Delete", (dialog, which) -> {
                    try {
                        if (listener != null) {
                            listener.onDelete(organization.getString("id"));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                })

                // CANCEL
                .setNegativeButton("Cancel", null)

                .create();
    }
}