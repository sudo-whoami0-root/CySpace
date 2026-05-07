package com.example.app.ui.hangout;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app.R;
//import com.example.app.chat.ChatImageLoader;
import com.example.app.chat.ChatMessage;
import com.example.app.chat.EventInvitePayload;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnMessageLongClickListener {
        void onMessageLongClick(View anchor, ChatMessage message);
    }

    public interface OnInviteClickListener {
        void onInviteClick(EventInvitePayload payload);
    }

    private static final int VIEW_TYPE_OWN   = 1;
    private static final int VIEW_TYPE_OTHER = 0;
    private static final String IMG_PREFIX = "[img]";

    // Bubble tilt values (degrees) applied per message deterministically
    private static final float[] BUBBLE_TILTS = { 0.6f, -0.8f, 1.2f, -0.4f, 1.0f, -1.2f, 0.4f };
    // Avatar tilt values
    private static final float[] AVATAR_TILTS = { -4f, 3f, -2f, 5f, -3f, 2f, -1f };

    private final List<ChatMessage> messageList;
    private final Context context;
    private OnMessageLongClickListener longClickListener;
    private OnInviteClickListener inviteClickListener;

    public ChatAdapter(Context context, List<ChatMessage> messageList) {
        this.context = context;
        this.messageList = messageList;
    }

    public void setOnMessageLongClickListener(OnMessageLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void setOnInviteClickListener(OnInviteClickListener listener) {
        this.inviteClickListener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return messageList.get(position).isOwn() ? VIEW_TYPE_OWN : VIEW_TYPE_OTHER;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == VIEW_TYPE_OWN) {
            View view = inflater.inflate(R.layout.item_message_own, parent, false);
            return new OwnViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_message_other, parent, false);
            return new OtherViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage msg = messageList.get(position);
        String time = formatTimestamp(msg.getTimestamp());

        // Deterministic tilt from message position
        float bubbleTilt = BUBBLE_TILTS[position % BUBBLE_TILTS.length];
        float avatarTilt = AVATAR_TILTS[position % AVATAR_TILTS.length];

        if (holder instanceof OwnViewHolder) {
            OwnViewHolder h = (OwnViewHolder) holder;
            bindContent(h.content, h.image, h.inviteCard, msg.getContent());
            h.timestamp.setText(time);
            h.bubbleContainer.setRotation(bubbleTilt);
            h.avatar.setRotation(-avatarTilt);
            bindReactions(h.reactionsRow, msg, true);
            h.bubbleContainer.setOnLongClickListener(v -> {
                if (longClickListener != null) longClickListener.onMessageLongClick(v, msg);
                return true;
            });

        } else {
            OtherViewHolder h = (OtherViewHolder) holder;

            // Display name: firstName or fallback to username
            String displayName = msg.getSenderDisplayName();
            if (displayName == null || displayName.isEmpty()) displayName = msg.getSenderUsername();
            h.senderName.setText(displayName);
            h.timestamp.setText(time);
            bindContent(h.content, h.image, h.inviteCard, msg.getContent());

            // Avatar variant: pick by username char-sum parity (red vs gold Cy)
            int avatarRes = pickAvatarRes(msg.getSenderUsername());
            h.avatar.setImageDrawable(ContextCompat.getDrawable(context, avatarRes));
            h.avatar.setRotation(avatarTilt);

            h.bubbleContainer.setRotation(bubbleTilt);
            bindReactions(h.reactionsRow, msg, false);
            h.bubbleContainer.setOnLongClickListener(v -> {
                if (longClickListener != null) longClickListener.onMessageLongClick(v, msg);
                return true;
            });
        }
    }

    /** Routes a message to the text view, image view, or invite card. */
    private void bindContent(TextView text, ImageView image, View inviteCard, String content) {
        if (content == null) content = "";

        if (content.startsWith(EventInvitePayload.PREFIX)) {
            EventInvitePayload payload = EventInvitePayload.decode(content);
            if (payload != null) {
                text.setVisibility(View.GONE);
                image.setVisibility(View.GONE);
                image.setImageBitmap(null);
                image.setTag(null);
                inviteCard.setVisibility(View.VISIBLE);
                bindInviteCard(inviteCard, payload);
                return;
            }
        }

        if (content.startsWith(IMG_PREFIX)) {
            String url = content.substring(IMG_PREFIX.length()).trim();
            text.setVisibility(View.GONE);
            inviteCard.setVisibility(View.GONE);
            image.setVisibility(View.VISIBLE);
            //ChatImageLoader.load(url, image);
            return;
        }

        text.setVisibility(View.VISIBLE);
        text.setText(content);
        image.setVisibility(View.GONE);
        image.setImageBitmap(null);
        image.setTag(null);
        inviteCard.setVisibility(View.GONE);
    }

    private void bindInviteCard(View card, EventInvitePayload payload) {
        TextView title    = card.findViewById(R.id.inviteEventTitle);
        TextView date     = card.findViewById(R.id.inviteEventDate);
        TextView time     = card.findViewById(R.id.inviteEventTime);
        TextView location = card.findViewById(R.id.inviteEventLocation);

        title.setText(payload.title);
        date.setText(payload.date);
        time.setText(payload.time);
        location.setText(payload.location);

        card.setOnClickListener(v -> {
            if (inviteClickListener != null) inviteClickListener.onInviteClick(payload);
        });
    }

    /** Adds reaction chips and a "+" button to the given row. */
    private void bindReactions(LinearLayout row, ChatMessage msg, boolean ownMessage) {
        row.removeAllViews();

        List<ChatMessage.Reaction> reactions = msg.getReactions();
        if (reactions.isEmpty()) return;

        for (ChatMessage.Reaction r : reactions) {
            TextView chip = new TextView(context);
            chip.setText(r.getEmoji() + " " + r.getCount());
            chip.setTextColor(Color.WHITE);
            chip.setTextSize(11f);
            chip.setTypeface(null, Typeface.BOLD);
            chip.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_reaction_pill));
            chip.setPadding(dp(6), dp(3), dp(6), dp(3));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(dp(4));
            chip.setLayoutParams(lp);
            row.addView(chip);
        }

        // "+" add-reaction button
        TextView addBtn = new TextView(context);
        addBtn.setText("+");
        addBtn.setTextColor(Color.parseColor("#C8102E"));
        addBtn.setTextSize(11f);
        addBtn.setTypeface(null, Typeface.BOLD);
        addBtn.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_reaction_add));
        addBtn.setPadding(dp(7), dp(3), dp(7), dp(3));
        addBtn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(addBtn);
    }

    private int pickAvatarRes(String username) {
        if (username == null || username.isEmpty()) return R.drawable.ic_cy_red;
        int charSum = 0;
        for (char c : username.toCharArray()) charSum += c;
        return (charSum % 2 == 0) ? R.drawable.ic_cy_red : R.drawable.ic_cy_gold;
    }

    private int dp(int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density);
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    private String formatTimestamp(String iso8601) {
        if (iso8601 == null || iso8601.isEmpty()) return "";
        try {
            String cleaned = iso8601.replaceAll("\\.\\d+", "").replace("Z", "");
            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            Date date = parser.parse(cleaned);
            if (date == null) return "";
            long diffMs = System.currentTimeMillis() - date.getTime();
            long diffMin = diffMs / 60_000;
            if (diffMin < 1)  return "just now";
            if (diffMin < 60) return diffMin + " min ago";
            long diffHr = diffMin / 60;
            if (diffHr < 24)  return diffHr + "h ago";
            return new SimpleDateFormat("MMM d", Locale.US).format(date);
        } catch (ParseException e) {
            return "";
        }
    }

    // ── ViewHolders ───────────────────────────────────────────────────────────

    static class OtherViewHolder extends RecyclerView.ViewHolder {
        final ImageView avatar, image;
        final TextView senderName, content, timestamp;
        final LinearLayout bubbleContainer, reactionsRow;
        final View inviteCard;

        OtherViewHolder(@NonNull View itemView) {
            super(itemView);
            avatar          = itemView.findViewById(R.id.msgAvatar);
            image           = itemView.findViewById(R.id.msgImage);
            senderName      = itemView.findViewById(R.id.msgSender);
            content         = itemView.findViewById(R.id.msgContent);
            timestamp       = itemView.findViewById(R.id.msgTimestamp);
            bubbleContainer = itemView.findViewById(R.id.bubbleContainer);
            reactionsRow    = itemView.findViewById(R.id.reactionsRow);
            inviteCard      = itemView.findViewById(R.id.msgInviteCard);
        }
    }

    static class OwnViewHolder extends RecyclerView.ViewHolder {
        final ImageView avatar, image;
        final TextView content, timestamp;
        final LinearLayout bubbleContainer, reactionsRow;
        final View inviteCard;

        OwnViewHolder(@NonNull View itemView) {
            super(itemView);
            avatar          = itemView.findViewById(R.id.msgAvatar);
            image           = itemView.findViewById(R.id.msgImage);
            content         = itemView.findViewById(R.id.msgContent);
            timestamp       = itemView.findViewById(R.id.msgTimestamp);
            bubbleContainer = itemView.findViewById(R.id.bubbleContainer);
            reactionsRow    = itemView.findViewById(R.id.reactionsRow);
            inviteCard      = itemView.findViewById(R.id.msgInviteCard);
        }
    }
}
