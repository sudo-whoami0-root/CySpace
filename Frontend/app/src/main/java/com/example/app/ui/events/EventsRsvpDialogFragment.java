package com.example.app.ui.events;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.app.R;
import com.example.app.model.Event;

public class EventsRsvpDialogFragment extends DialogFragment {

    private static final String ARG_ID = "id";
    private static final String ARG_TITLE = "title";
    private static final String ARG_DESC = "description";
    private static final String ARG_DATE = "date";
    private static final String ARG_TIME = "time";
    private static final String ARG_LOCATION = "location";
    private static final String ARG_CATEGORY = "category";

    public interface OnRsvpConfirmedListener {
        void onRsvpConfirmed(Event event);
    }

    private OnRsvpConfirmedListener rsvpListener;

    public void setOnRsvpConfirmedListener(OnRsvpConfirmedListener listener) {
        this.rsvpListener = listener;
    }

    public static EventsRsvpDialogFragment newInstance(Event event) {
        EventsRsvpDialogFragment frag = new EventsRsvpDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_ID, event.getEventId());
        args.putString(ARG_TITLE, event.getTitle());
        args.putString(ARG_DESC, event.getDescription());
        args.putString(ARG_DATE, event.getDate());
        args.putString(ARG_TIME, event.getTime());
        args.putString(ARG_LOCATION, event.getLocation());
        args.putString(ARG_CATEGORY, event.getCategory().name());        frag.setArguments(args);
        return frag;
    }

    public interface OnEventDeletedListener {
        void onEventDeleted(int eventId);
    }
    private OnEventDeletedListener deleteListener;

    public void setOnEventDeletedListener(OnEventDeletedListener listener) {
        this.deleteListener = listener;
    }

    public interface OnEventEditedListener {
        void onEventEdited(int eventId, Event updatedEvent);
    }
    private OnEventEditedListener editListener;

    public void setOnEventEditedListener(OnEventEditedListener listener) {
        this.editListener = listener;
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
        return inflater.inflate(R.layout.events_dialog_rsvp, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        if (args == null) { dismiss(); return; }

        int id = args.getInt(ARG_ID, -1);
        String title = args.getString(ARG_TITLE, "");
        String desc = args.getString(ARG_DESC, "");
        String date = args.getString(ARG_DATE, "");
        String time = args.getString(ARG_TIME, "");
        String location = args.getString(ARG_LOCATION, "");
        String category = args.getString(ARG_CATEGORY, "");

        LinearLayout detailView = view.findViewById(R.id.detailView);
        LinearLayout successView = view.findViewById(R.id.successView);
        TextView successLocation = view.findViewById(R.id.successLocation);

        TextView dialogTitle = view.findViewById(R.id.dialogTitle);
        TextView dialogDesc = view.findViewById(R.id.dialogDescription);
        TextView dialogDateTime = view.findViewById(R.id.dialogDateTime);
        TextView dialogLoc = view.findViewById(R.id.dialogLocation);
        TextView btnLockIn = view.findViewById(R.id.btnLockIn);
        TextView btnCloseSecondary = view.findViewById(R.id.btnCloseSecondary);
        ImageView btnClose = view.findViewById(R.id.btnClose);
        TextView btnDelete = view.findViewById(R.id.btnDeleteEvent);
        btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onEventDeleted(id);
            dismiss();
        });
        TextView btnEdit = view.findViewById(R.id.btnEditEvent);
        btnEdit.setOnClickListener(v -> {
            dismiss();
            if (editListener != null) {
                // rebuild event from args to pass back
                Event current = new Event(id, title, desc, date, time, location,
                        0,
                        Event.Category.valueOf(category));
                editListener.onEventEdited(id, current);
            }
        });

        dialogTitle.setText(title);
        dialogDesc.setText("\"" + desc + "\"");
        dialogDateTime.setText(date + " @ " + time);
        dialogLoc.setText(location);

        String shortLoc = location.contains(",")
                ? location.substring(0, location.indexOf(","))
                : location;
        successLocation.setText("SEE YOU AT " + shortLoc.toUpperCase() + "!");
        btnClose.setOnClickListener(v -> dismiss());
        btnCloseSecondary.setOnClickListener(v -> dismiss());
        view.setOnClickListener(v -> dismiss());

        btnLockIn.setOnClickListener(v -> {
            // Notify fragment
            if (rsvpListener != null) {
                Event event = new Event(id, title, desc, date, time, location, 0, Event.Category.valueOf(category));
                rsvpListener.onRsvpConfirmed(event);
            }

            detailView.setVisibility(View.GONE);
            successView.setVisibility(View.VISIBLE);

            successView.setScaleX(0.8f);
            successView.setScaleY(0.8f);
            successView.setRotation(-10f);
            successView.animate()
                    .scaleX(1f).scaleY(1f).rotation(0f)
                    .setDuration(300)
                    .setInterpolator(new OvershootInterpolator(1f))
                    .start();

            new Handler(Looper.getMainLooper()).postDelayed(this::dismiss, 2000);
        });

        // Entrance animation
        View popup = view.findViewById(R.id.popupContainer);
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
}