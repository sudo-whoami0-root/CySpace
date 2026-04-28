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

public class OrganizationsCreateDialogFragment extends DialogFragment {

    public interface OnOrganizationCreatedListener {
        void onOrganizationCreated(JSONObject org);
    }

    private OnOrganizationCreatedListener listener;

    public void setOnOrganizationCreatedListener(OnOrganizationCreatedListener listener) {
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
        TextView btnCancel = view.findViewById(R.id.btnCancelCreate);
        ImageView btnClose = view.findViewById(R.id.btnCloseCreate);

        titleBadge.setText(R.string.orgs_create_title);
        btnPost.setText(R.string.orgs_post);

        btnPost.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();

            if (name.isEmpty()) {
                nameInput.setError("Name required");
                return;
            }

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
            dismiss();
        });

        btnCancel.setOnClickListener(v -> dismiss());
        btnClose.setOnClickListener(v -> dismiss());
    }
}
