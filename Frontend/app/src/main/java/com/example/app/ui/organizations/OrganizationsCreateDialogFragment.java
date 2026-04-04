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

public class OrganizationsCreateDialogFragment extends DialogFragment {

    private OnOrganizationCreatedListener listener;
    public interface OnOrganizationCreatedListener {
        void onOrganizationCreated(JSONObject org);
    }
    public void setOnOrganizationCreatedListener(OnOrganizationCreatedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_create_organization, null);

        EditText nameInput = view.findViewById(R.id.org_name_input);
        EditText descriptionInput = view.findViewById(R.id.org_description_input);

        return new AlertDialog.Builder(requireContext())
                .setTitle("Create Organization")
                .setView(view)
                .setPositiveButton("Create", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    String description = descriptionInput.getText().toString().trim();

                    if (listener != null) {
                        JSONObject org = new JSONObject();
                        try {
                            org.put("name", name);
                            org.put("description", description);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        listener.onOrganizationCreated(org);
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
    }
}