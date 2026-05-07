package com.example.app.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app.R;
import com.example.app.network.APIHandler;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminPanelActivity extends AppCompatActivity {

    private TextView usersCount;
    private TextView adminsCount;
    private TextView eventsCount;
    private TextView clubsCount;
    private TextView chatsTodayCount;
    private TextView pinnedTodayCount;
    private TextView lastUpdated;
    private TextView refreshButton;

    private APIHandler api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_panel);

        api = new APIHandler(this);

        usersCount = findViewById(R.id.adminUsersCount);
        adminsCount = findViewById(R.id.adminAdminsCount);
        eventsCount = findViewById(R.id.adminEventsCount);
        clubsCount = findViewById(R.id.adminClubsCount);
        chatsTodayCount = findViewById(R.id.adminChatsTodayCount);
        pinnedTodayCount = findViewById(R.id.adminPinnedTodayCount);
        lastUpdated = findViewById(R.id.adminLastUpdated);
        refreshButton = findViewById(R.id.adminRefreshButton);

        ImageButton backBtn = findViewById(R.id.adminBackButton);
        backBtn.setOnClickListener(v -> finish());

        refreshButton.setOnClickListener(v -> loadStats());

        loadStats();
    }

    private void loadStats() {
        api.getAllUsers(response -> {
            int total = response.length();
            int admins = 0;
            for (int i = 0; i < response.length(); i++) {
                JSONObject u = response.optJSONObject(i);
                if (u != null && "ADMIN".equalsIgnoreCase(u.optString("role", ""))) {
                    admins++;
                }
            }
            usersCount.setText(String.valueOf(total));
            adminsCount.setText(String.valueOf(admins));
        }, error -> {
            usersCount.setText("?");
            adminsCount.setText("?");
        });

        api.getEvents(response -> eventsCount.setText(String.valueOf(response.length())),
                error -> eventsCount.setText("?"));

        api.getOrganizations(response -> clubsCount.setText(String.valueOf(response.length())),
                error -> clubsCount.setText("?"));

        api.getChatStatsToday(response -> {
            chatsTodayCount.setText(String.valueOf(response.optLong("total", 0)));
            pinnedTodayCount.setText(String.valueOf(response.optLong("pinned", 0)));
        }, error -> {
            chatsTodayCount.setText("?");
            pinnedTodayCount.setText("?");
        });

        String stamp = new SimpleDateFormat("MMM d • h:mm a", Locale.US).format(new Date());
        lastUpdated.setText("UPDATED " + stamp);
    }
}
