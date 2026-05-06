package com.example.app.ui.hangout;

import android.os.Bundle;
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
import com.example.app.chat.ChatMessage;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HangoutPinnedDialogFragment extends DialogFragment {

    public interface OnUnpinListener {
        void onUnpin(long chatId);
    }

    private List<ChatMessage> pinned = new ArrayList<>();
    private OnUnpinListener listener;

    public void setPinnedMessages(List<ChatMessage> messages) {
        this.pinned = new ArrayList<>(messages);
    }

    public void setOnUnpinListener(OnUnpinListener listener) {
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
        return inflater.inflate(R.layout.hangout_dialog_pinned, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayout container = view.findViewById(R.id.pinnedContainer);
        TextView emptyText = view.findViewById(R.id.pinnedEmpty);
        ImageView btnClose = view.findViewById(R.id.btnClosePinned);
        TextView btnCloseBottom = view.findViewById(R.id.btnClosePinnedBottom);

        btnClose.setOnClickListener(v -> dismiss());
        btnCloseBottom.setOnClickListener(v -> dismiss());
        view.setOnClickListener(v -> dismiss());

        refreshList(container, emptyText);

        View popup = view.findViewById(R.id.pinnedPopupContainer);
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

        if (pinned.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            container.setVisibility(View.GONE);
            return;
        }

        emptyText.setVisibility(View.GONE);
        container.setVisibility(View.VISIBLE);

        for (ChatMessage msg : pinned) {
            View card = LayoutInflater.from(requireContext())
                    .inflate(R.layout.hangout_item_pinned_card, container, false);

            TextView sender = card.findViewById(R.id.pinnedSender);
            TextView time = card.findViewById(R.id.pinnedTime);
            TextView content = card.findViewById(R.id.pinnedContent);
            TextView unpin = card.findViewById(R.id.pinnedUnpinBtn);

            String displayName = msg.getSenderDisplayName();
            if (displayName == null || displayName.isEmpty()) displayName = msg.getSenderUsername();
            sender.setText(displayName);
            time.setText(formatTimestamp(msg.getTimestamp()));
            content.setText(msg.getContent());

            unpin.setOnClickListener(v -> {
                pinned.remove(msg);
                if (listener != null) listener.onUnpin(msg.getChatId());
                refreshList(container, emptyText);
            });

            container.addView(card);
        }
    }

    private String formatTimestamp(String iso8601) {
        if (iso8601 == null || iso8601.isEmpty()) return "";
        try {
            String cleaned = iso8601.replaceAll("\\.\\d+", "").replace("Z", "");
            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            Date date = parser.parse(cleaned);
            if (date == null) return "";
            return new SimpleDateFormat("MMM d, h:mm a", Locale.US).format(date);
        } catch (ParseException e) {
            return "";
        }
    }
}
