package com.example.app.ui.organizations;

import android.app.Dialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

public class DeleteOrganizationDialogFragment extends DialogFragment {

    private OnOrganizationDeleteListener listener;
    private String orgId;
    private String orgName;

    public interface OnOrganizationDeleteListener {
        void onOrganizationDeleted(String orgId);
    }

    public void setOnOrganizationDeleteListener(OnOrganizationDeleteListener listener) {
        this.listener = listener;
    }

    public void setOrganization(String id, String name) {
        this.orgId = id;
        this.orgName = name;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        return new AlertDialog.Builder(requireContext())
                .setTitle("Delete Organization")
                .setMessage("Are you sure you want to delete \"" + orgName + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (listener != null && orgId != null) {
                        listener.onOrganizationDeleted(orgId);
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
    }
}