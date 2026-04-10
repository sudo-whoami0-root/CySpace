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
import com.example.app.chat.MockChatData;
import com.android.volley.toolbox.Volley;
import com.example.app.R;
import com.example.app.chat.ChatMessage;
import com.example.app.chat.ChatMessageDTO;
import com.example.app.chat.ChatScope;
import com.example.app.chat.SubChannel;
import com.example.app.ui.hangout.ClubChatPickerDialogFragment;
import com.example.app.ui.hangout.EventChatPickerDialogFragment;
import com.example.app.chat.WebSocketManager;
import com.example.app.databinding.FragmentHangoutBinding;
import com.example.app.model.Event;
import com.example.app.network.AppConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class HangoutFragment extends Fragment {

    private FragmentHangoutBinding binding;
    private ChatAdapter chatAdapter;
    private final List<ChatMessage> messageList = new ArrayList<>();
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(ChatMessage.class, (JsonDeserializer<ChatMessage>) (json, typeOfT, ctx) -> {
                JsonObject obj = json.getAsJsonObject();
                ChatMessage msg = new ChatMessage();
                if (obj.has("chatId"))  msg.setChatId(obj.get("chatId").getAsLong());
                if (obj.has("message")) msg.setMessage(obj.get("message").getAsString());
                if (obj.has("roomType") && !obj.get("roomType").isJsonNull())
                    msg.setRoomType(obj.get("roomType").getAsString());
                if (obj.has("roomId") && !obj.get("roomId").isJsonNull())
                    msg.setRoomId(obj.get("roomId").getAsLong());
                if (obj.has("pinned"))  msg.setPinned(obj.get("pinned").getAsBoolean());
                // timeStamp may arrive as [year,month,day,hour,min,sec] array or ISO string
                if (obj.has("timeStamp")) {
                    JsonElement ts = obj.get("timeStamp");
                    if (ts.isJsonArray()) {
                        JsonArray a = ts.getAsJsonArray();
                        if (a.size() >= 5) {
                            msg.setTimeStamp(String.format("%04d-%02d-%02dT%02d:%02d:%02d",
                                    a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt(),
                                    a.get(3).getAsInt(), a.get(4).getAsInt(),
                                    a.size() > 5 ? a.get(5).getAsInt() : 0));
                        }
                    } else if (ts.isJsonPrimitive()) {
                        msg.setTimeStamp(ts.getAsString());
                    }
                }
                if (obj.has("sender") && obj.get("sender").isJsonObject()) {
                    JsonObject s = obj.getAsJsonObject("sender");
                    ChatMessage.Sender sender = new ChatMessage.Sender();
                    if (s.has("id"))        sender.setId(s.get("id").getAsInt());
                    if (s.has("username"))  sender.setUsername(s.get("username").getAsString());
                    if (s.has("firstName")) sender.setFirstName(s.get("firstName").getAsString());
                    if (s.has("lastName"))  sender.setLastName(s.get("lastName").getAsString());
                    msg.setSender(sender);
                }
                return msg;
            })
            .create();

    private ChatScope currentScope = ChatScope.GLOBAL;
    private Long currentScopeId = null;
    private String currentTopic = "/topic/chat.global";
    private String currentUsername = "";
    private int currentUserId = 0;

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
        currentUserId   = prefs.getInt("userId", 0);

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
            if (binding == null) return;
            binding.reconnectingBanner.setVisibility(View.VISIBLE);
            if (messageList.isEmpty()) {
                loadMockData();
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
            case EVENT: return "/topic/chat.event." + scopeId;
            case CLUB:  return "/topic/chat.org."   + scopeId;
            default:    return "/topic/chat.global";
        }
    }

    private void subscribeToCurrentScope() {
        switchRoom(currentScope, currentScopeId);
    }

    // ── Sub-channels ──────────────────────────────────────────────────────────

    private void fetchEventSubChannels() {
        String url = AppConfig.CHAT_BASE_URL + "/rsvp/user/" + currentUserId;
        JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET,
                url, null,
                response -> {
                    List<Event> attending = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            org.json.JSONObject obj = response.getJSONObject(i);
                            int eventId      = (int) obj.optLong("eventId", 0);
                            String title     = obj.optString("eventName", "Event");
                            String date      = obj.optString("eventDate", "");
                            String time      = obj.optString("eventTime", "");
                            String location  = obj.optString("eventLocation", "");
                            attending.add(new Event(eventId, title, "", date, time, location,
                                    0, Event.Category.SOCIAL));
                        } catch (Exception ignored) {}
                    }
                    showEventChatPicker(attending);
                },
                error -> showEventChatPicker(new ArrayList<>())
        );
        Volley.newRequestQueue(requireContext()).add(req);
    }

    private void showEventChatPicker(List<Event> events) {
        if (getChildFragmentManager().findFragmentByTag("event_chat_picker") != null) return;
        EventChatPickerDialogFragment dialog = new EventChatPickerDialogFragment();
        dialog.setEvents(events);
        dialog.setOnEventSelectedListener((eventId, name) -> {
            currentScopeId = eventId;
            switchRoom(ChatScope.EVENT, eventId);
        });
        dialog.show(getChildFragmentManager(), "event_chat_picker");
    }

    private void fetchClubSubChannels() {
        JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET,
                AppConfig.ORGANIZATIONS_URL, null,
                response -> {
                    List<ClubChatPickerDialogFragment.ClubItem> clubs = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            org.json.JSONObject obj = response.getJSONObject(i);
                            long id     = obj.optLong("id", obj.optLong("orgId", i));
                            String name = obj.optString("name", obj.optString("orgName", "Club"));
                            String desc = obj.optString("description", "");

                            org.json.JSONArray members = obj.optJSONArray("members");
                            boolean isMember = false;
                            if (members != null) {
                                for (int k = 0; k < members.length(); k++) {
                                    org.json.JSONObject m = members.optJSONObject(k);
                                    if (m != null && currentUsername.equals(m.optString("username", ""))) {
                                        isMember = true;
                                        break;
                                    }
                                }
                            }
                            if (isMember) clubs.add(new ClubChatPickerDialogFragment.ClubItem(id, name, desc));
                        } catch (Exception ignored) {}
                    }
                    showClubChatPicker(clubs);
                },
                error -> showClubChatPicker(new ArrayList<>())
        );
        Volley.newRequestQueue(requireContext()).add(req);
    }

    private void showClubChatPicker(List<ClubChatPickerDialogFragment.ClubItem> clubs) {
        if (getChildFragmentManager().findFragmentByTag("club_chat_picker") != null) return;
        ClubChatPickerDialogFragment dialog = new ClubChatPickerDialogFragment();
        dialog.setClubs(clubs);
        dialog.setOnClubSelectedListener((clubId, name) -> {
            currentScopeId = clubId;
            switchRoom(ChatScope.CLUB, clubId);
        });
        dialog.show(getChildFragmentManager(), "club_chat_picker");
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

        String roomType = currentScope == ChatScope.EVENT ? "EVENT"
                        : currentScope == ChatScope.CLUB  ? "ORG"
                        : "GLOBAL";
        ChatMessageDTO dto = new ChatMessageDTO(currentUserId, content, roomType, currentScopeId);
        WebSocketManager.getInstance().send("/app/chat.send", gson.toJson(dto));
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
                    // history is already oldest-first (ORDER BY timeStamp ASC)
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
        String base = AppConfig.CHAT_BASE_URL + "/chat/history?roomType=";
        switch (scope) {
            case EVENT: return base + "EVENT&roomId=" + scopeId;
            case CLUB:  return base + "ORG&roomId="   + scopeId;
            default:    return base + "GLOBAL";
        }
    }

    // ── Mock / demo data ──────────────────────────────────────────────────────

    /** Populates the list with offline demo messages matching the current scope. */
    private void loadMockData() {
        List<ChatMessage> mock;
        if (currentScope == ChatScope.EVENT) {
            mock = MockChatData.getEventMessages("the event");
        } else if (currentScope == ChatScope.CLUB) {
            mock = MockChatData.getClubMessages("your club");
        } else {
            mock = MockChatData.getGlobalMessages();
        }
        messageList.addAll(mock);
        chatAdapter.notifyDataSetChanged();
        updateEmptyState();
        if (!messageList.isEmpty()) {
            binding.chatRecyclerView.scrollToPosition(messageList.size() - 1);
        }
    }

    // ── UI helpers ────────────────────────────────────────────────────────────

    private void updateScopeTabStyles(ChatScope selected) {
        if (binding == null) return;
        TextView[] tabs    = { binding.scopeGlobal, binding.scopeEvents, binding.scopeClubs };
        ChatScope[] scopes = { ChatScope.GLOBAL,     ChatScope.EVENT,     ChatScope.CLUB };

        for (int i = 0; i < tabs.length; i++) {
            if (scopes[i] == selected) {
                tabs[i].setTextColor(Color.parseColor("#7a0c1e"));   // dark crimson text
                tabs[i].setTypeface(null, Typeface.BOLD);
                tabs[i].setBackground(
                        ContextCompat.getDrawable(requireContext(), R.drawable.bg_scope_selected));
                tabs[i].setRotation((i % 2 == 0) ? -0.8f : 0.8f);  // slight Y2K tilt
            } else {
                tabs[i].setTextColor(Color.parseColor("#C8102E"));   // red but lighter
                tabs[i].setTypeface(null, Typeface.BOLD);
                tabs[i].setBackground(null);
                tabs[i].setRotation(0f);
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
