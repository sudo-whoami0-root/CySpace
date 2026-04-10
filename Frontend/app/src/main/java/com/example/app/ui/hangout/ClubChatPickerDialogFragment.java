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

import java.util.ArrayList;
import java.util.List;

public class ClubChatPickerDialogFragment extends DialogFragment {

    public static class ClubItem {
        public final long id;
        public final String name;
        public final String description;

        public ClubItem(long id, String name, String description) {
            this.id = id;
            this.name = name;
            this.description = description != null ? description : "";
        }
    }

    public interface OnClubSelectedListener {
        void onClubSelected(long clubId, String clubName);
    }

    private List<ClubItem> clubs = new ArrayList<>();
    private OnClubSelectedListener listener;

    public void setClubs(List<ClubItem> clubs) {
        this.clubs = new ArrayList<>(clubs);
    }

    public void setOnClubSelectedListener(OnClubSelectedListener listener) {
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

        badge.setText("CLUB CHATS");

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

        if (clubs.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            emptyText.setText("No clubs available.");
            container.setVisibility(View.GONE);
            return;
        }

        emptyText.setVisibility(View.GONE);
        container.setVisibility(View.VISIBLE);

        for (ClubItem club : clubs) {
            View card = LayoutInflater.from(requireContext())
                    .inflate(R.layout.events_item_card, container, false);

            ((TextView) card.findViewById(R.id.eventTitle)).setText(club.name);
            ((TextView) card.findViewById(R.id.eventDescription)).setText(club.description);

            // Hide date/time row — clubs don't have those
            LinearLayout cardContent = (LinearLayout) ((FrameLayout) card).getChildAt(1);
            cardContent.getChildAt(2).setVisibility(View.GONE); // date+time row

            // Swap hint to "ENTER CHAT"
            TextView hint = (TextView) cardContent.getChildAt(cardContent.getChildCount() - 1);
            hint.setText("ENTER CHAT");
            hint.setTextColor(Color.parseColor("#7a0c1e"));

            card.setOnClickListener(v -> {
                if (listener != null) listener.onClubSelected(club.id, club.name);
                dismiss();
            });

            container.addView(card);
        }
    }
}
