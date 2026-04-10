package com.example.app.ui.events;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.app.R;
import com.example.app.model.Event;
//this is the eventsCreatedialogFragment class
public class EventsCreateDialogFragment extends DialogFragment {

    private static final String ARG_EVENT_ID = "eventId";
    private static final String ARG_TITLE = "title";
    private static final String ARG_DESC = "desc";
    private static final String ARG_DATE = "date";
    private static final String ARG_TIME = "time";
    private static final String ARG_LOCATION = "location";
    private static final String ARG_CATEGORY = "category";




    public interface OnEventCreatedListener {
        void onEventCreated(Event event);
    }

    private OnEventCreatedListener listener;
    private String selectedCategory = "academic";

    public void setOnEventCreatedListener(OnEventCreatedListener listener) {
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
        return inflater.inflate(R.layout.events_create_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EditText inputTitle = view.findViewById(R.id.inputTitle);
        EditText inputDesc = view.findViewById(R.id.inputDescription);
        EditText inputDate = view.findViewById(R.id.inputDate);
        EditText inputTime = view.findViewById(R.id.inputTime);
        EditText inputLocation = view.findViewById(R.id.inputLocation);
        TextView tabAcademic = view.findViewById(R.id.createTabAcademic);
        TextView tabSocial = view.findViewById(R.id.createTabSocial);
        TextView btnPost = view.findViewById(R.id.btnPostEvent);
        TextView btnCancel = view.findViewById(R.id.btnCancelCreate);
        ImageView btnClose = view.findViewById(R.id.btnCloseCreate);

        Bundle args = getArguments();
        if (args != null) {
            inputTitle.setText(args.getString(ARG_TITLE, ""));
            inputDesc.setText(args.getString(ARG_DESC, ""));
            inputDate.setText(args.getString(ARG_DATE, ""));
            inputTime.setText(args.getString(ARG_TIME, ""));
            inputLocation.setText(args.getString(ARG_LOCATION, ""));
            selectedCategory = args.getString(ARG_CATEGORY,
                    "ACADEMIC").toLowerCase();
            btnPost.setText("SAVE CHANGES");
        }

        // Category tab switching
        tabAcademic.setOnClickListener(v -> {
            selectedCategory = "academic";
            tabAcademic.setBackgroundResource(R.drawable.bg_tab_academic_active);
            tabAcademic.setTextColor(Color.WHITE);
            tabSocial.setBackgroundResource(R.drawable.bg_tab_inactive);
            tabSocial.setTextColor(Color.BLACK);
        });

        tabSocial.setOnClickListener(v -> {
            selectedCategory = "social";
            tabSocial.setBackgroundResource(R.drawable.bg_tab_social_active);
            tabSocial.setTextColor(Color.BLACK);
            tabAcademic.setBackgroundResource(R.drawable.bg_tab_inactive);
            tabAcademic.setTextColor(Color.BLACK);
        });

        // Close / Cancel
        btnClose.setOnClickListener(v -> dismiss());
        btnCancel.setOnClickListener(v -> dismiss());
        view.setOnClickListener(v -> dismiss());

        // POST IT
        btnPost.setOnClickListener(v -> {
            String title = inputTitle.getText().toString().trim();
            String desc = inputDesc.getText().toString().trim();
            String date = inputDate.getText().toString().trim();
            String time = inputTime.getText().toString().trim();
            String location = inputLocation.getText().toString().trim();

            if (title.isEmpty()) {
                inputTitle.setHintTextColor(Color.parseColor("#C8102E"));
                return;
            }

            Event event = new Event(
                    -1,
                    title,
                    desc.isEmpty() ? "No description." : desc,
                    date.isEmpty() ? "TBD" : date,
                    time.isEmpty() ? "TBD" : time,
                    location.isEmpty() ? "TBD" : location,
                    0,
                    Event.Category.valueOf(selectedCategory.toUpperCase())            );

            if (listener != null) {
                listener.onEventCreated(event);
            }
            dismiss();
        });

        // Entrance animation
        View popup = view.findViewById(R.id.createPopupContainer);
        popup.setScaleX(0.8f);
        popup.setScaleY(0.8f);
        popup.setAlpha(0f);
        popup.setRotation(-8f);
        popup.animate()
                .scaleX(1f).scaleY(1f)
                .alpha(1f).rotation(0f)
                .setDuration(300)
                .setInterpolator(new OvershootInterpolator(0.8f))
                .start();
    }

    //EDIT Events
    public static EventsCreateDialogFragment newInstanceForEdit(Event event) {
        EventsCreateDialogFragment frag = new EventsCreateDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_EVENT_ID, event.getEventId());
        args.putString(ARG_TITLE, event.getTitle());
        args.putString(ARG_DESC, event.getDescription());
        args.putString(ARG_DATE, event.getDate());
        args.putString(ARG_TIME, event.getTime());
        args.putString(ARG_LOCATION, event.getLocation());
        args.putString(ARG_CATEGORY, event.getCategory().name());
        frag.setArguments(args);
        return frag;
    }
}