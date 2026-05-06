package com.example.app.ui.events;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.app.R;
import com.example.app.model.RoleResolver.OrgRef;

import java.util.ArrayList;

public class OrgPickerDialogFragment extends DialogFragment {

    public interface OnOrgPickedListener {
        void onOrgPicked(long orgId, String orgName);
    }

    private static final String ARG_ORGS = "orgs";

    private OnOrgPickedListener listener;

    public static OrgPickerDialogFragment newInstance(ArrayList<OrgRef> orgs) {
        OrgPickerDialogFragment frag = new OrgPickerDialogFragment();
        Bundle args = new Bundle();
        args.putParcelableArrayList(ARG_ORGS, orgs);
        frag.setArguments(args);
        return frag;
    }

    public void setOnOrgPickedListener(OnOrgPickedListener listener) {
        this.listener = listener;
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
        return inflater.inflate(R.layout.events_org_picker_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View closeBtn = view.findViewById(R.id.btnCloseOrgPicker);
        closeBtn.setOnClickListener(v -> dismiss());

        LinearLayout container = view.findViewById(R.id.orgPickerContainer);
        ArrayList<OrgRef> orgs = getArguments() != null
                ? getArguments().getParcelableArrayList(ARG_ORGS)
                : new ArrayList<>();
        if (orgs == null) orgs = new ArrayList<>();

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (OrgRef org : orgs) {
            View card = inflater.inflate(R.layout.events_org_picker_item, container, false);
            TextView name = card.findViewById(R.id.orgPickerName);
            name.setText(org.name);
            card.setOnClickListener(v -> {
                if (listener != null) listener.onOrgPicked(org.id, org.name);
                dismiss();
            });
            container.addView(card);
        }
    }
}
