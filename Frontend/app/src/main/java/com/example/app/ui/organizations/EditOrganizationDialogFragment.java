package com.example.app.ui.organizations;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.app.R;

import org.json.JSONException;
import org.json.JSONObject;

public class EditOrganizationDialogFragment extends DialogFragment {

    private JSONObject organization;
    private OnOrganizationActionListener listener;

    public interface OnOrganizationActionListener {
        void onEdit(String id, JSONObject updatedOrg);
        void onDelete(String id);
        default void onManageStaff(String id) {}
    }

    public void setOrganization(JSONObject org) {
        this.organization = org;
    }

    public void setOnOrganizationActionListener(OnOrganizationActionListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_FRAME, android.R.style.Theme_Translucent_NoTitleBar);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_create_organization, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EditText nameInput = view.findViewById(R.id.org_name_input);
        EditText descriptionInput = view.findViewById(R.id.org_description_input);
        TextView titleBadge = view.findViewById(R.id.dialogTitleBadge);
        TextView btnPost = view.findViewById(R.id.btnPostOrg);
        TextView btnDelete = view.findViewById(R.id.btnDeleteOrg);
        TextView btnManageStaff = view.findViewById(R.id.btnManageStaff);
        TextView btnCancel = view.findViewById(R.id.btnCancelCreate);
        ImageView btnClose = view.findViewById(R.id.btnCloseCreate);

        titleBadge.setText(R.string.orgs_edit_title);
        btnPost.setText(R.string.orgs_save);
        btnDelete.setVisibility(View.VISIBLE);
        btnManageStaff.setVisibility(View.VISIBLE);

        if (organization != null) {
            nameInput.setText(organization.optString("name", ""));
            descriptionInput.setText(organization.optString("description", ""));
        }

        btnPost.setOnClickListener(v -> {
            if (organization == null) {
                dismiss();
                return;
            }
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
            dismiss();
        });

        btnDelete.setOnClickListener(v -> {
            if (organization == null) {
                dismiss();
                return;
            }
            try {
                if (listener != null) {
                    listener.onDelete(organization.getString("id"));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
            dismiss();
        });

        btnManageStaff.setOnClickListener(v -> {
            if (organization == null) {
                dismiss();
                return;
            }
            try {
                if (listener != null) {
                    listener.onManageStaff(organization.getString("id"));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
            dismiss();
        });

        btnCancel.setOnClickListener(v -> dismiss());
        btnClose.setOnClickListener(v -> dismiss());
    }
}
