package com.example.app.ui.home;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import android.os.Handler;
import android.os.Looper;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import com.example.app.HomeActivity;
import com.example.app.R;
import com.example.app.databinding.FragmentHomeBinding;
import com.example.app.network.APIHandler;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private ImageButton menuButton;
    private String username;
    private TrendingWebSocketManager wsManager;
    private TextView trendingTitleText;
    private TextView trendingDetailsText;
    private TextView trendingRankBadge;
    private LinearLayout trendingDots;
    private TextView eventsLiveCount;
    private TextView chirpsTodayCount;
    private List<JSONObject> trendingList = new ArrayList<>();
    private int currentIndex = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable rotateRunnable = new Runnable() {
        @Override
        public void run() {
            if (!trendingList.isEmpty()) {
                int index = currentIndex % trendingList.size();
                JSONObject event = trendingList.get(index);

                String title = event.optString("title");
                String location = event.optString("location");
                int attending = event.optInt("attending");

                int rank = index + 1;
                String badge;
                switch (rank) {
                    case 1: badge = "\uD83E\uDD47"; break; // 🥇
                    case 2: badge = "\uD83E\uDD48"; break; // 🥈
                    case 3: badge = "\uD83E\uDD49"; break; // 🥉
                    default: badge = "#" + rank;
                }

                trendingRankBadge.setText(badge);
                trendingTitleText.setText(title);
                trendingDetailsText.setText(location + "   " + attending + " going");

                updateDots(index);

                currentIndex++;
            }
            handler.postDelayed(this, 2500);
        }
    };

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", requireActivity().MODE_PRIVATE);
        username = prefs.getString("username", "");

        trendingTitleText = root.findViewById(R.id.trendingEventTitle);
        trendingDetailsText = root.findViewById(R.id.trendingEventDetails);
        trendingRankBadge = root.findViewById(R.id.trendingRankBadge);
        trendingDots = root.findViewById(R.id.trendingDots);
        eventsLiveCount = root.findViewById(R.id.eventsLiveCount);
        chirpsTodayCount = root.findViewById(R.id.chirpsTodayCount);

        APIHandler api = new APIHandler(getContext());
        wsManager = new TrendingWebSocketManager();

        api.getTrendingEvents(response -> {
            trendingList.clear();
            for (int i = 0; i < response.length(); i++) {
                trendingList.add(response.optJSONObject(i));
            }
            rebuildDots();
            currentIndex = 0;
            if (!trendingList.isEmpty()) {
                handler.removeCallbacks(rotateRunnable);
                handler.post(rotateRunnable);
            }
        }, error -> Log.e("TRENDING", "Failed initial load"));

        wsManager.connect(eventsArray -> requireActivity().runOnUiThread(() -> {
            trendingList.clear();
            for (int i = 0; i < eventsArray.length(); i++) {
                trendingList.add(eventsArray.optJSONObject(i));
            }
            rebuildDots();
            currentIndex = 0;
            if (!trendingList.isEmpty()) {
                handler.removeCallbacks(rotateRunnable);
                handler.post(rotateRunnable);
            }
        }));

        api.getEvents(events -> {
            eventsLiveCount.setText(String.valueOf(events.length()));
        }, error -> Log.e("HOME", "Failed to load events count"));

        api.getChatStatsToday(stats -> {
            long total = stats.optLong("total", 0);
            chirpsTodayCount.setText(formatChirpCount(total));
        }, error -> Log.e("HOME", "Failed to load chat stats"));

        menuButton = requireActivity().findViewById(R.id.menuButton);
        menuButton.setOnClickListener(v -> ((HomeActivity) requireActivity()).openDrawer());

        return root;
    }

    private String formatChirpCount(long n) {
        if (n >= 1_000_000) return String.format("%.1fM", n / 1_000_000.0);
        if (n >= 1_000)     return String.format("%.1fk", n / 1_000.0);
        return String.valueOf(n);
    }

    private void rebuildDots() {
        if (trendingDots == null) return;
        trendingDots.removeAllViews();
        int size = (int) (8 * getResources().getDisplayMetrics().density);
        int margin = (int) (3 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < trendingList.size(); i++) {
            View dot = new View(getContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMargins(margin, 0, margin, 0);
            dot.setLayoutParams(lp);
            dot.setBackgroundResource(R.drawable.dot_trending_inactive);
            trendingDots.addView(dot);
        }
    }

    private void updateDots(int activeIndex) {
        if (trendingDots == null) return;
        for (int i = 0; i < trendingDots.getChildCount(); i++) {
            View dot = trendingDots.getChildAt(i);
            dot.setBackgroundResource(i == activeIndex
                    ? R.drawable.dot_trending_active
                    : R.drawable.dot_trending_inactive);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (wsManager != null) wsManager.disconnect();
        handler.removeCallbacks(rotateRunnable);
        binding = null;
    }
}
