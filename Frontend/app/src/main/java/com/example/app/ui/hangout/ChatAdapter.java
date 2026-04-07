package com.example.app.ui.hangout;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app.R;
import com.example.app.chat.ChatMessage;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_OWN   = 1;
    private static final int VIEW_TYPE_OTHER = 0;

    private final List<ChatMessage> messageList;
    private final Context context;

    public ChatAdapter(Context context, List<ChatMessage> messageList) {
        this.context = context;
        this.messageList = messageList;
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

        if (holder instanceof OwnViewHolder) {
            OwnViewHolder h = (OwnViewHolder) holder;
            h.content.setText(msg.getContent());
            h.timestamp.setText(time);
        } else {
            OtherViewHolder h = (OtherViewHolder) holder;
            String displayName = msg.getSenderDisplayName() != null
                    && !msg.getSenderDisplayName().isEmpty()
                    ? msg.getSenderDisplayName()
                    : msg.getSenderUsername();
            h.senderName.setText(displayName);
            h.content.setText(msg.getContent());
            h.timestamp.setText(time);
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    private String formatTimestamp(String iso8601) {
        if (iso8601 == null || iso8601.isEmpty()) return "";
        try {
            // Handle optional milliseconds and timezone offset
            String cleaned = iso8601.replaceAll("\\.\\d+", "").replace("Z", "");
            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            Date date = parser.parse(cleaned);
            if (date == null) return "";
            return new SimpleDateFormat("h:mm a", Locale.US).format(date);
        } catch (ParseException e) {
            return "";
        }
    }

    static class OwnViewHolder extends RecyclerView.ViewHolder {
        final TextView content, timestamp;
        OwnViewHolder(@NonNull View itemView) {
            super(itemView);
            content   = itemView.findViewById(R.id.msgContent);
            timestamp = itemView.findViewById(R.id.msgTimestamp);
        }
    }

    static class OtherViewHolder extends RecyclerView.ViewHolder {
        final TextView senderName, content, timestamp;
        OtherViewHolder(@NonNull View itemView) {
            super(itemView);
            senderName = itemView.findViewById(R.id.msgSender);
            content    = itemView.findViewById(R.id.msgContent);
            timestamp  = itemView.findViewById(R.id.msgTimestamp);
        }
    }
}
