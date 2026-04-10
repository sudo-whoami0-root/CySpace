package com.example.app.ui.events;

import android.content.Intent;
import android.net.Uri;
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

public class IsuEventDialogFragment extends DialogFragment {

    private static final String ARG_ID       = "id";
    private static final String ARG_TITLE    = "title";
    private static final String ARG_DESC     = "desc";
    private static final String ARG_DATE     = "date";
    private static final String ARG_TIME     = "time";
    private static final String ARG_LOCATION = "location";
    private static final String ARG_URL      = "url";

    public interface OnRsvpConfirmedListener {
        void onRsvpConfirmed(Event event);
    }

    private OnRsvpConfirmedListener rsvpListener;

    public void setOnRsvpConfirmedListener(OnRsvpConfirmedListener listener) {
        this.rsvpListener = listener;
    }

    public static IsuEventDialogFragment newInstance(int eventId, String title, String desc,
                                                      String date, String time,
                                                      String location, String url) {
        IsuEventDialogFragment frag = new IsuEventDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_ID, eventId);
        args.putString(ARG_TITLE, title);
        args.putString(ARG_DESC, desc);
        args.putString(ARG_DATE, date);
        args.putString(ARG_TIME, time);
        args.putString(ARG_LOCATION, location);
        args.putString(ARG_URL, url);
        frag.setArguments(args);
        return frag;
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

        int id         = args.getInt(ARG_ID, -1);
        String title   = args.getString(ARG_TITLE, "");
        String desc    = args.getString(ARG_DESC, "");
        String date    = args.getString(ARG_DATE, "");
        String time    = args.getString(ARG_TIME, "");
        String location = args.getString(ARG_LOCATION, "");
        String url     = args.getString(ARG_URL, "");

        LinearLayout detailView   = view.findViewById(R.id.detailView);
        LinearLayout successView  = view.findViewById(R.id.successView);
        TextView successLocation  = view.findViewById(R.id.successLocation);
        TextView dialogTitle      = view.findViewById(R.id.dialogTitle);
        TextView dialogDesc       = view.findViewById(R.id.dialogDescription);
        TextView dialogDateTime   = view.findViewById(R.id.dialogDateTime);
        TextView dialogLoc        = view.findViewById(R.id.dialogLocation);
        TextView btnLockIn        = view.findViewById(R.id.btnLockIn);
        TextView btnCloseSecondary = view.findViewById(R.id.btnCloseSecondary);
        TextView btnIsuPage       = view.findViewById(R.id.btnIsuPage);
        ImageView btnClose        = view.findViewById(R.id.btnClose);

        // Hide edit/delete — ISU events are read-only
        view.findViewById(R.id.btnDeleteEvent).setVisibility(View.GONE);
        view.findViewById(R.id.btnEditEvent).setVisibility(View.GONE);

        // Show ISU Page button
        btnIsuPage.setVisibility(View.VISIBLE);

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

        btnIsuPage.setOnClickListener(v -> {
            if (!url.isEmpty()) startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        });

        btnLockIn.setOnClickListener(v -> {
            if (rsvpListener != null) {
                Event event = new Event(id, title, desc, date, time, location,
                        0, Event.Category.ACADEMIC);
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
