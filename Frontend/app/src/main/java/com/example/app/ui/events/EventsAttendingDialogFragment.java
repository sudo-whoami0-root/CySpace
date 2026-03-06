package com.example.app.ui.events;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.app.R;
import com.example.app.model.Event;

import java.util.ArrayList;
import java.util.List;

public class EventsAttendingDialogFragment extends DialogFragment {

    public interface OnRsvpRemovedListener {
        void onRsvpRemoved(int eventId);
    }

    private List<Event> attendingEvents = new ArrayList<>();
    private OnRsvpRemovedListener listener;

    public void setAttendingEvents(List<Event> events) {
        this.attendingEvents = new ArrayList<>(events);
    }

    public void setOnRsvpRemovedListener(OnRsvpRemovedListener listener) {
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
        return inflater.inflate(R.layout.events_dialog_attending, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayout container = view.findViewById(R.id.attendingContainer);
        TextView emptyText = view.findViewById(R.id.attendingEmpty);
        ImageView btnClose = view.findViewById(R.id.btnCloseAttending);
        TextView btnCloseBottom = view.findViewById(R.id.btnCloseAttendingBottom);

        btnClose.setOnClickListener(v -> dismiss());
        btnCloseBottom.setOnClickListener(v -> dismiss());
        view.setOnClickListener(v -> dismiss());

        refreshList(container, emptyText);

        // Entrance animation
        View popup = view.findViewById(R.id.attendingPopupContainer);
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

    private void refreshList(LinearLayout container, TextView emptyText) {
        container.removeAllViews();

        if (attendingEvents.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            container.setVisibility(View.GONE);
            return;
        }

        emptyText.setVisibility(View.GONE);
        container.setVisibility(View.VISIBLE);

        for (Event event : attendingEvents) {
            View card = LayoutInflater.from(requireContext())
                    .inflate(R.layout.events_item_card, container, false);

            TextView title = card.findViewById(R.id.eventTitle);
            TextView desc = card.findViewById(R.id.eventDescription);
            TextView date = card.findViewById(R.id.eventDate);
            TextView time = card.findViewById(R.id.eventTime);

            title.setText(event.getTitle());
            desc.setText(event.getDescription());
            date.setText(event.getDate());
            time.setText(event.getTime());

            // Swap the hint into a REMOVE button
            LinearLayout cardContent = (LinearLayout) ((FrameLayout) card).getChildAt(1);
            int lastIndex = cardContent.getChildCount() - 1;
            TextView hint = (TextView) cardContent.getChildAt(lastIndex);
            hint.setText("REMOVE");
            hint.setTextColor(Color.parseColor("#C8102E"));
            hint.setOnClickListener(v -> {
                attendingEvents.remove(event);
                if (listener != null) {
                    listener.onRsvpRemoved(event.getEventId());
                }
                refreshList(container, emptyText);
            });

            container.addView(card);
        }
    }
}