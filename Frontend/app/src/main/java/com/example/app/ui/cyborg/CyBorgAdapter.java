package com.example.app.ui.cyborg;

import android.content.Context;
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

import java.util.List;

import io.noties.markwon.Markwon;

public class CyBorgAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static class Message {
        public final String text;
        public final boolean isUser;
        public Message(String text, boolean isUser) {
            this.text = text;
            this.isUser = isUser;
        }
    }

    private static final int VIEW_TYPE_USER = 1;
    private static final int VIEW_TYPE_BOT  = 0;

    private static final float[] BUBBLE_TILTS = { 0.6f, -0.8f, 1.2f, -0.4f, 1.0f, -1.2f, 0.4f };
    private static final float[] AVATAR_TILTS = { -4f, 3f, -2f, 5f, -3f, 2f, -1f };

    private final Context context;
    private final List<Message> messages;
    private final Markwon markwon;

    public CyBorgAdapter(Context context, List<Message> messages) {
        this.context = context;
        this.messages = messages;
        this.markwon = Markwon.create(context);
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).isUser ? VIEW_TYPE_USER : VIEW_TYPE_BOT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == VIEW_TYPE_USER) {
            return new UserVH(inflater.inflate(R.layout.item_message_own, parent, false));
        } else {
            return new BotVH(inflater.inflate(R.layout.item_message_other, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message msg = messages.get(position);
        float bubbleTilt = BUBBLE_TILTS[position % BUBBLE_TILTS.length];
        float avatarTilt = AVATAR_TILTS[position % AVATAR_TILTS.length];

        if (holder instanceof UserVH) {
            UserVH h = (UserVH) holder;
            h.content.setText(msg.text);
            h.timestamp.setText("");
            h.bubbleContainer.setRotation(bubbleTilt);
            h.avatar.setRotation(-avatarTilt);
            h.avatar.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_cy_red));
            if (h.reactionsRow != null) h.reactionsRow.removeAllViews();
        } else {
            BotVH h = (BotVH) holder;
            h.senderName.setText("CyBorg");
            h.timestamp.setText("");
            markwon.setMarkdown(h.content, msg.text);
            h.avatar.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_cyborg));
            h.avatar.setRotation(avatarTilt);
            h.bubbleContainer.setRotation(bubbleTilt);
            if (h.reactionsRow != null) h.reactionsRow.removeAllViews();
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class BotVH extends RecyclerView.ViewHolder {
        final ImageView avatar;
        final TextView senderName, content, timestamp;
        final LinearLayout bubbleContainer, reactionsRow;
        BotVH(@NonNull View itemView) {
            super(itemView);
            avatar          = itemView.findViewById(R.id.msgAvatar);
            senderName      = itemView.findViewById(R.id.msgSender);
            content         = itemView.findViewById(R.id.msgContent);
            timestamp       = itemView.findViewById(R.id.msgTimestamp);
            bubbleContainer = itemView.findViewById(R.id.bubbleContainer);
            reactionsRow    = itemView.findViewById(R.id.reactionsRow);
        }
    }

    static class UserVH extends RecyclerView.ViewHolder {
        final ImageView avatar;
        final TextView content, timestamp;
        final LinearLayout bubbleContainer, reactionsRow;
        UserVH(@NonNull View itemView) {
            super(itemView);
            avatar          = itemView.findViewById(R.id.msgAvatar);
            content         = itemView.findViewById(R.id.msgContent);
            timestamp       = itemView.findViewById(R.id.msgTimestamp);
            bubbleContainer = itemView.findViewById(R.id.bubbleContainer);
            reactionsRow    = itemView.findViewById(R.id.reactionsRow);
        }
    }
}
