package com.example.app.ui.hangout;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.example.app.R;
import com.example.app.chat.ChatMessage;
import com.example.app.chat.ChatMessageDTO;
import com.example.app.chat.ChatScope;
import com.example.app.chat.SubChannel;
import com.example.app.chat.WebSocketManager;
import com.example.app.databinding.FragmentHangoutBinding;
import com.example.app.model.Event;
import com.example.app.network.AppConfig;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HangoutFragment extends Fragment {

    private FragmentHangoutBinding binding;
    private ChatAdapter chatAdapter;
    private final List<ChatMessage> messageList = new ArrayList<>();
    private final Gson gson = new Gson();

    private ChatScope currentScope = ChatScope.GLOBAL;
    private Long currentScopeId = null;
    private String currentTopic = "/topic/global";
    private String currentUsername = "";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHangoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireContext().getSharedPreferences("auth", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("username", "");

        // RecyclerView
        LinearLayoutManager lm = new LinearLayoutManager(requireContext());
        binding.chatRecyclerView.setLayoutManager(lm);
        chatAdapter = new ChatAdapter(requireContext(), messageList);
        binding.chatRecyclerView.setAdapter(chatAdapter);

        // Scope tabs
        binding.scopeGlobal.setOnClickListener(v -> switchScope(ChatScope.GLOBAL));
        binding.scopeEvents.setOnClickListener(v -> switchScope(ChatScope.EVENT));
        binding.scopeClubs.setOnClickListener(v -> switchScope(ChatScope.CLUB));

        // Send
        binding.sendButton.setOnClickListener(v -> sendMessage());

        // New messages button
        binding.newMessagesButton.setOnClickListener(v -> {
            if (!messageList.isEmpty()) {
                binding.chatRecyclerView.scrollToPosition(messageList.size() - 1);
            }
            binding.newMessagesButton.setVisibility(View.GONE);
        });

        // Character counter
        binding.messageInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                int len = s.length();
                if (len > 400) {
                    binding.charCounter.setVisibility(View.VISIBLE);
                    binding.charCounter.setText(len + "/500");
                    binding.charCounter.setTextColor(
                            len > 500 ? Color.parseColor("#C8102E") : Color.parseColor("#999999"));
                } else {
                    binding.charCounter.setVisibility(View.GONE);
                }
            }
        });

        // WebSocket callbacks
        WebSocketManager.getInstance().setReconnectCallback(this::subscribeToCurrentScope);
        WebSocketManager.getInstance().setDisconnectedCallback(() -> {
            if (binding != null) {
                binding.reconnectingBanner.setVisibility(View.VISIBLE);
            }
        });

        updateScopeTabStyles(ChatScope.GLOBAL);
        updateEmptyState();
    }

    @Override
    public void onResume() {
        super.onResume();
        WebSocketManager.getInstance().connect(AppConfig.CHAT_HOST, () -> {
            if (binding != null) {
                binding.reconnectingBanner.setVisibility(View.GONE);
            }
            subscribeToCurrentScope();
        });
    }

    @Override
    public void onPause() {
        super.onPause();
        WebSocketManager.getInstance().disconnect();
    }

    // ── Scope switching ───────────────────────────────────────────────────────

    private void switchScope(ChatScope scope) {
        currentScope = scope;
        currentScopeId = null;
        updateScopeTabStyles(scope);

        if (scope == ChatScope.GLOBAL) {
            binding.subChannelScrollView.setVisibility(View.GONE);
            switchRoom(ChatScope.GLOBAL, null);
        } else if (scope == ChatScope.EVENT) {
            fetchEventSubChannels();
        } else {
            fetchClubSubChannels();
        }
    }

    private void switchRoom(ChatScope scope, Long scopeId) {
        WebSocketManager.getInstance().unsubscribe(currentTopic);
        messageList.clear();
        chatAdapter.notifyDataSetChanged();
        updateEmptyState();

        currentTopic = buildTopic(scope, scopeId);
        fetchHistory(scope, scopeId);

        WebSocketManager.getInstance().subscribe(currentTopic, stompMessage -> {
            ChatMessage msg = gson.fromJson(stompMessage.getPayload(), ChatMessage.class);
            msg.setOwn(msg.getSenderUsername() != null
                    && msg.getSenderUsername().equals(currentUsername));
            messageList.add(msg);
            updateEmptyState();
            chatAdapter.notifyItemInserted(messageList.size() - 1);
            maybeScrollToBottom();
        });
    }

    private String buildTopic(ChatScope scope, Long scopeId) {
        switch (scope) {
            case EVENT: return "/topic/event/" + scopeId;
            case CLUB:  return "/topic/club/"  + scopeId;
            default:    return "/topic/global";
        }
    }

    private String buildSendDestination(ChatScope scope, Long scopeId) {
        switch (scope) {
            case EVENT: return "/app/chat/event/" + scopeId;
            case CLUB:  return "/app/chat/club/"  + scopeId;
            default:    return "/app/chat/global";
        }
    }

    private void subscribeToCurrentScope() {
        switchRoom(currentScope, currentScopeId);
    }

    // ── Sub-channels ──────────────────────────────────────────────────────────

    private void fetchEventSubChannels() {
        JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET,
                AppConfig.EVENTS_URL, null,
                response -> {
                    List<SubChannel> channels = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            Event event = Event.fromJson(response.getJSONObject(i));
                            if (event != null
                                    && event.getAttendees() != null
                                    && event.getAttendees().contains(currentUsername)) {
                                channels.add(new SubChannel(event.getEventId(), event.getTitle()));
                            }
                        } catch (Exception ignored) {}
                    }
                    populateSubChannels(channels);
                },
                error -> populateSubChannels(new ArrayList<>())
        );
        Volley.newRequestQueue(requireContext()).add(req);
    }

    private void fetchClubSubChannels() {
        JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET,
                AppConfig.ORGANIZATIONS_URL, null,
                response -> {
                    List<SubChannel> channels = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            // TODO: confirm org JSON field names with backend
                            long id = response.getJSONObject(i)
                                    .optLong("id", response.getJSONObject(i).optLong("orgId", i));
                            String name = response.getJSONObject(i)
                                    .optString("name", response.getJSONObject(i).optString("orgName", "Club"));
                            channels.add(new SubChannel(id, name));
                        } catch (Exception ignored) {}
                    }
                    populateSubChannels(channels);
                },
                error -> populateSubChannels(new ArrayList<>())
        );
        Volley.newRequestQueue(requireContext()).add(req);
    }

    private void populateSubChannels(List<SubChannel> items) {
        if (binding == null) return;
        binding.subChannelContainer.removeAllViews();
        binding.subChannelScrollView.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);

        for (SubChannel item : items) {
            TextView chip = new TextView(requireContext());
            chip.setText(item.getName());
            chip.setTextSize(12f);
            chip.setPadding(24, 12, 24, 12);
            chip.setTextColor(Color.WHITE);
            chip.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.bg_chip));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.setMarginEnd(8);
            chip.setLayoutParams(params);

            chip.setOnClickListener(v -> onSubChannelSelected(item));
            binding.subChannelContainer.addView(chip);
        }
    }

    private void onSubChannelSelected(SubChannel item) {
        currentScopeId = item.getId();
        switchRoom(currentScope, currentScopeId);
    }

    // ── Messaging ─────────────────────────────────────────────────────────────

    private void sendMessage() {
        String content = binding.messageInput.getText().toString().trim();
        if (content.isEmpty()) return;
        if (content.length() > 500) {
            Toast.makeText(requireContext(), "Max 500 characters", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentScope != ChatScope.GLOBAL && currentScopeId == null) {
            Toast.makeText(requireContext(), "Select a room first", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!WebSocketManager.getInstance().isConnected()) {
            Toast.makeText(requireContext(), "Not connected — please wait", Toast.LENGTH_SHORT).show();
            return;
        }

        String destination = buildSendDestination(currentScope, currentScopeId);
        WebSocketManager.getInstance().send(destination, gson.toJson(new ChatMessageDTO(content)));
        binding.messageInput.setText("");
        // Don't optimistically add — wait for server echo so all clients stay in sync
    }

    private void fetchHistory(ChatScope scope, Long scopeId) {
        String url = buildHistoryUrl(scope, scopeId);
        JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    List<ChatMessage> history = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            ChatMessage msg = gson.fromJson(
                                    response.getJSONObject(i).toString(), ChatMessage.class);
                            msg.setOwn(msg.getSenderUsername() != null
                                    && msg.getSenderUsername().equals(currentUsername));
                            history.add(msg);
                        } catch (Exception ignored) {}
                    }
                    Collections.reverse(history); // API returns newest-first; we want oldest-first
                    messageList.addAll(0, history);
                    updateEmptyState();
                    chatAdapter.notifyDataSetChanged();
                    if (!messageList.isEmpty()) {
                        binding.chatRecyclerView.scrollToPosition(messageList.size() - 1);
                    }
                },
                error -> {} // Silently fail — live messages still work without history
        );
        Volley.newRequestQueue(requireContext()).add(req);
    }

    private String buildHistoryUrl(ChatScope scope, Long scopeId) {
        String base = AppConfig.CHAT_BASE_URL + "/api/chat/history/";
        switch (scope) {
            case EVENT: return base + "event/" + scopeId + "?page=0&size=50";
            case CLUB:  return base + "club/"  + scopeId + "?page=0&size=50";
            default:    return base + "global?page=0&size=50";
        }
    }

    // ── UI helpers ────────────────────────────────────────────────────────────

    private void updateScopeTabStyles(ChatScope selected) {
        if (binding == null) return;
        TextView[] tabs   = { binding.scopeGlobal, binding.scopeEvents, binding.scopeClubs };
        ChatScope[] scopes = { ChatScope.GLOBAL,    ChatScope.EVENT,     ChatScope.CLUB };

        for (int i = 0; i < tabs.length; i++) {
            if (scopes[i] == selected) {
                tabs[i].setTextColor(Color.parseColor("#C8102E"));
                tabs[i].setTypeface(null, Typeface.BOLD);
                tabs[i].setBackground(
                        ContextCompat.getDrawable(requireContext(), R.drawable.bg_scope_selected));
            } else {
                tabs[i].setTextColor(Color.parseColor("#999999"));
                tabs[i].setTypeface(null, Typeface.NORMAL);
                tabs[i].setBackground(null);
            }
        }
    }

    private void updateEmptyState() {
        if (binding == null) return;
        binding.emptyStateText.setVisibility(messageList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void maybeScrollToBottom() {
        if (binding == null) return;
        LinearLayoutManager lm =
                (LinearLayoutManager) binding.chatRecyclerView.getLayoutManager();
        if (lm == null || messageList.isEmpty()) return;
        int lastVisible = lm.findLastCompletelyVisibleItemPosition();
        int lastItem    = messageList.size() - 1;
        if (lastVisible >= lastItem - 1) {
            binding.chatRecyclerView.scrollToPosition(lastItem);
        } else {
            binding.newMessagesButton.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
