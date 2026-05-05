package com.example.app.ui.cyborg;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app.R;
import com.example.app.network.APIHandler;

import java.util.ArrayList;
import java.util.List;

public class CyBorgActivity extends AppCompatActivity {

    private CyBorgAdapter adapter;
    private final List<CyBorgAdapter.Message> messages = new ArrayList<>();
    private RecyclerView recyclerView;
    private EditText input;
    private ImageButton sendBtn;
    private TextView emptyText;
    private TextView thinkingIndicator;
    private APIHandler api;
    private int studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cyborg);

        SharedPreferences prefs = getSharedPreferences("auth", Context.MODE_PRIVATE);
        studentId = prefs.getInt("userId", 0);

        api = new APIHandler(this);

        recyclerView = findViewById(R.id.cyborgRecyclerView);
        input = findViewById(R.id.cyborgInput);
        sendBtn = findViewById(R.id.cyborgSendButton);
        emptyText = findViewById(R.id.cyborgEmpty);
        thinkingIndicator = findViewById(R.id.cyborgThinking);
        ImageButton backBtn = findViewById(R.id.cyborgBackButton);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CyBorgAdapter(this, messages);
        recyclerView.setAdapter(adapter);

        sendBtn.setOnClickListener(v -> sendMessage());
        backBtn.setOnClickListener(v -> finish());

        updateEmptyState();
    }

    private void sendMessage() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        if (studentId == 0) {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        messages.add(new CyBorgAdapter.Message(text, true));
        adapter.notifyItemInserted(messages.size() - 1);
        input.setText("");
        scrollToBottom();
        updateEmptyState();
        showThinking(true);

        api.cyborgChat(text, studentId,
                response -> {
                    showThinking(false);
                    String reply = response != null ? response.trim() : "";
                    if (reply.isEmpty()) reply = "(no response)";
                    messages.add(new CyBorgAdapter.Message(reply, false));
                    adapter.notifyItemInserted(messages.size() - 1);
                    scrollToBottom();
                },
                error -> {
                    showThinking(false);
                    int status = error.networkResponse != null ? error.networkResponse.statusCode : -1;
                    String msg = status == -1 ? "Network error" : "CyBorg error (" + status + ")";
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                });
    }

    private void scrollToBottom() {
        if (!messages.isEmpty()) {
            recyclerView.scrollToPosition(messages.size() - 1);
        }
    }

    private void updateEmptyState() {
        emptyText.setVisibility(messages.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showThinking(boolean show) {
        thinkingIndicator.setVisibility(show ? View.VISIBLE : View.GONE);
        sendBtn.setEnabled(!show);
    }
}
