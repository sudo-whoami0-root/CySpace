package com.example.app.ui.home;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.app.DeleteActivity;
import com.example.app.HomeActivity;
import com.example.app.MainActivity;
import com.example.app.R;
import com.example.app.databinding.FragmentHomeBinding;
import com.example.app.network.APIHandler;
import com.example.app.EditActivity;
import com.example.app.ui.organizations.OrganizationsActivity;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private Button editButton;
    private Button organizationsButton;
    private ImageButton menuButton;
    private String username;
    private TrendingWebSocketManager wsManager;
    private TextView trendingTitleText;
    private TextView trendingDetailsText;
    private List<JSONObject> trendingList = new ArrayList<>();
    private int currentIndex = 0;
    private Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable rotateRunnable = new Runnable() {
        @Override
        public void run() {
            if (!trendingList.isEmpty()) {

                int index = currentIndex % trendingList.size();
                JSONObject event = trendingList.get(index);

                String title = event.optString("title");
                String location = event.optString("location");
                int attending = event.optInt("attending");

                int rank = index + 1; // 🔥 ranking (1–10)

                // Optional medals for top 3
                String prefix;
                switch (rank) {
                    case 1: prefix = "🥇 #1"; break;
                    case 2: prefix = "🥈 #2"; break;
                    case 3: prefix = "🥉 #3"; break;
                    default: prefix = "#" + rank;
                }

                trendingTitleText.setText(prefix + " " + title);
                trendingDetailsText.setText("📍 " + location + "   👥 " + attending);

                currentIndex++;
            }

            handler.postDelayed(this, 2500);
        }
    };

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        final TextView textView = binding.textHome;
        homeViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);

        int userId = requireActivity().getSharedPreferences("auth", requireActivity().MODE_PRIVATE)
                .getInt("userId", -1);
        organizationsButton = root.findViewById(R.id.organizationsBtn);
        ImageButton menuButton = requireActivity().findViewById(R.id.menuButton);
        APIHandler api = new APIHandler(getContext());
        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", requireActivity().MODE_PRIVATE);
        username = prefs.getString("username", "");
        organizationsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(requireContext(), OrganizationsActivity.class);
                startActivity(intent);
            }
        });

        trendingTitleText = root.findViewById(R.id.trendingEventTitle);
        trendingDetailsText = root.findViewById(R.id.trendingEventDetails);

        wsManager = new TrendingWebSocketManager();

        api.getTrendingEvents(response -> {
            trendingList.clear();

            for (int i = 0; i < response.length(); i++) {
                trendingList.add(response.optJSONObject(i));
            }

            currentIndex = 0;

            if (!trendingList.isEmpty()) {
                handler.removeCallbacks(rotateRunnable);
                handler.post(rotateRunnable);
            }

        }, error -> {
            Log.e("TRENDING", "Failed initial load");
        });

        wsManager.connect(eventsArray -> {
            requireActivity().runOnUiThread(() -> {

                trendingList.clear();

                for (int i = 0; i < eventsArray.length(); i++) {
                    trendingList.add(eventsArray.optJSONObject(i));
                }

                currentIndex = 0;

                if (!trendingList.isEmpty()) {
                    handler.removeCallbacks(rotateRunnable);
                    handler.post(rotateRunnable);
                }
            });
        });

        menuButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((HomeActivity) requireActivity()).openDrawer();
            }
        });

        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        if (wsManager != null) wsManager.disconnect();
        handler.removeCallbacks(rotateRunnable);

        binding = null;
    }
}