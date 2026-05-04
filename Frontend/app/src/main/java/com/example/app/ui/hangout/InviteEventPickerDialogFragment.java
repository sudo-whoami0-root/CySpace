package com.example.app.ui.hangout;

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

/**
 * Picker shown when the user taps the "invite" pill. Lists the events the
 * caller is attending; selection returns the full Event so the caller can
 * encode and broadcast it as a chat invite.
 */
public class InviteEventPickerDialogFragment extends DialogFragment {

    public interface OnEventSelectedListener {
        void onEventSelected(Event event);
    }

    private List<Event> events = new ArrayList<>();
    private OnEventSelectedListener listener;

    public void setEvents(List<Event> events) {
        this.events = new ArrayList<>(events);
    }

    public void setOnEventSelectedListener(OnEventSelectedListener listener) {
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

        LinearLayout container  = view.findViewById(R.id.attendingContainer);
        TextView emptyText      = view.findViewById(R.id.attendingEmpty);
        TextView badge          = view.findViewById(R.id.attendingBadge);
        ImageView btnClose      = view.findViewById(R.id.btnCloseAttending);
        TextView btnCloseBottom = view.findViewById(R.id.btnCloseAttendingBottom);

        badge.setText("INVITE A FRIEND");

        btnClose.setOnClickListener(v -> dismiss());
        btnCloseBottom.setOnClickListener(v -> dismiss());
        view.setOnClickListener(v -> dismiss());

        populateCards(container, emptyText);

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

    private void populateCards(LinearLayout container, TextView emptyText) {
        container.removeAllViews();

        if (events.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            emptyText.setText("RSVP to an event before inviting others.");
            container.setVisibility(View.GONE);
            return;
        }

        emptyText.setVisibility(View.GONE);
        container.setVisibility(View.VISIBLE);

        for (Event event : events) {
            View card = LayoutInflater.from(requireContext())
                    .inflate(R.layout.events_item_card, container, false);

            ((TextView) card.findViewById(R.id.eventTitle)).setText(event.getTitle());
            ((TextView) card.findViewById(R.id.eventDescription)).setText(event.getDescription());
            ((TextView) card.findViewById(R.id.eventDate)).setText(event.getDate());
            ((TextView) card.findViewById(R.id.eventTime)).setText(event.getTime());

            LinearLayout cardContent = (LinearLayout) ((FrameLayout) card).getChildAt(1);
            TextView hint = (TextView) cardContent.getChildAt(cardContent.getChildCount() - 1);
            hint.setText("SHARE INVITE");
            hint.setTextColor(Color.parseColor("#7a0c1e"));

            card.setOnClickListener(v -> {
                if (listener != null) listener.onEventSelected(event);
                dismiss();
            });

            container.addView(card);
        }
    }
}
