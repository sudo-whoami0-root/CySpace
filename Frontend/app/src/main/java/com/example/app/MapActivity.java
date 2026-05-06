package com.example.app;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.location.Address;
import android.location.Geocoder;
import android.util.Log;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.TextView;
import com.example.app.network.APIHandler;
import org.json.JSONObject;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app.model.Event;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    // Default map center — update to your campus coordinates
    private static final LatLng DEFAULT_CENTER = new LatLng(42.0267, -93.6465);
    private static final float DEFAULT_ZOOM = 14f;

    private final List<Integer> rsvpedEventIds = new ArrayList<>();
    private APIHandler api;
    private GoogleMap googleMap;
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private final ExecutorService executor = Executors.newFixedThreadPool(4);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Keeps track of which markers belong to which events
    private final Map<Marker, Event> markerEventMap = new HashMap<>();

    private List<Event> allEvents = new ArrayList<>();
    private String activeFilter = "ALL"; // ALL, ACADEMIC, SOCIAL, RSVP

    // Bottom sheet views
    private TextView bsTitle, bsDate, bsTime, bsLocation, bsCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        setupBottomSheet();
        setupFilterTabs();

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
        api = new APIHandler(this);
        // Fetch events from your existing API/repository
        loadEvents();

        findViewById(R.id.btnCloseMap).setOnClickListener(v -> finish());
    }

    private void setupBottomSheet() {
        View bottomSheet = findViewById(R.id.bottomSheet);
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
        bottomSheetBehavior.setPeekHeight(300);

        // Add this
        HorizontalScrollView filterTabs = findViewById(R.id.filterTabsScrollView);
        bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {
                if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                    filterTabs.animate().alpha(1f).setDuration(200).start();
                    filterTabs.setVisibility(View.VISIBLE);
                } else {
                    filterTabs.animate().alpha(0f).setDuration(200).withEndAction(() ->
                            filterTabs.setVisibility(View.GONE)).start();
                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {}
        });

        // rest of your existing code
        bsTitle    = bottomSheet.findViewById(R.id.bsTitle);
        bsDate     = bottomSheet.findViewById(R.id.bsDate);
        bsTime     = bottomSheet.findViewById(R.id.bsTime);
        bsLocation = bottomSheet.findViewById(R.id.bsLocation);
        bsCategory = bottomSheet.findViewById(R.id.bsCategory);
    }

    private void setupFilterTabs() {
        TextView tabAll      = findViewById(R.id.tabAll);
        TextView tabAcademic = findViewById(R.id.tabAcademic);
        TextView tabSocial   = findViewById(R.id.tabSocial);
        TextView tabRsvp     = findViewById(R.id.tabRsvp);

        tabAll.setOnClickListener(v -> applyFilter("ALL", tabAll, tabAcademic, tabSocial, tabRsvp));
        tabAcademic.setOnClickListener(v -> applyFilter("ACADEMIC", tabAll, tabAcademic, tabSocial, tabRsvp));
        tabSocial.setOnClickListener(v -> applyFilter("SOCIAL", tabAll, tabAcademic, tabSocial, tabRsvp));
        tabRsvp.setOnClickListener(v -> applyFilter("RSVP", tabAll, tabAcademic, tabSocial, tabRsvp));
    }

    private void applyFilter(String filter, TextView... tabs) {
        activeFilter = filter;
        Log.d("MAP_FILTER", "Active filter set to: " + activeFilter);

        // Reset all tabs then highlight the active one
        for (TextView tab : tabs) tab.setAlpha(0.4f);
        switch (filter) {
            case "ALL":      tabs[0].setAlpha(1f); break;
            case "ACADEMIC": tabs[1].setAlpha(1f); break;
            case "SOCIAL":   tabs[2].setAlpha(1f); break;
            case "RSVP":     tabs[3].setAlpha(1f); break;
        }

        refreshMarkers();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(DEFAULT_CENTER, DEFAULT_ZOOM));
        googleMap.getUiSettings().setZoomControlsEnabled(true);

        googleMap.setOnMarkerClickListener(marker -> {
            Event event = markerEventMap.get(marker);
            if (event != null) showBottomSheet(event);
            return true;
        });

        // Close bottom sheet when tapping the map
        googleMap.setOnMapClickListener(latLng ->
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN));

        // Drop markers if events loaded before map was ready
        if (!allEvents.isEmpty()) refreshMarkers();
    }

    private void loadEvents() {
        int userId = getSharedPreferences("auth", MODE_PRIVATE).getInt("userId", -1);

        // Load all events for pins
        api.getEvents(
                response -> {
                    try {
                        allEvents.clear();
                        for (int i = 0; i < response.length(); i++) {
                            Event event = Event.fromJson(response.getJSONObject(i));
                            if (event != null) allEvents.add(event);
                        }
                        refreshMarkers();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> Log.e("MAP", "Failed to load events: " + error.toString())
        );

        // Load RSVPed event IDs for the RSVP filter
        if (userId == -1) return;
        api.getUserRsvps(userId,
                response -> {
                    try {
                        rsvpedEventIds.clear();
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            JSONObject eventObj = obj.has("event") ? obj.getJSONObject("event") : obj;
                            rsvpedEventIds.add(eventObj.optInt("eventId", -1));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> Log.e("MAP", "Failed to load RSVPs: " + error.toString())
        );
    }

    // Call this whenever new events arrive (e.g. from STOMP)
    public void onEventsUpdated(List<Event> events) {
        allEvents = events;
        mainHandler.post(this::refreshMarkers);
    }

    private void refreshMarkers() {
        if (googleMap == null) return;

        googleMap.clear();
        markerEventMap.clear();
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);

        List<Event> filtered = getFilteredEvents();

        for (Event event : filtered) {
            geocodeAndPlaceMarker(event);
        }
    }

    private List<Event> getFilteredEvents() {
        Log.d("MAP_FILTER", "Filtering with: " + activeFilter + ", total events: " + allEvents.size());
        List<Event> result = new ArrayList<>();
        for (Event event : allEvents) {
            Log.d("MAP_FILTER", "Event: " + event.getTitle() + " category: " + event.getCategory().name());
            switch (activeFilter) {
                case "ACADEMIC":
                    if (event.getCategory() == Event.Category.ACADEMIC) result.add(event);
                    break;
                case "SOCIAL":
                    if (event.getCategory() == Event.Category.SOCIAL) result.add(event);
                    break;
                case "RSVP":
                    if (rsvpedEventIds.contains(event.getEventId())) result.add(event);
                    break;
                case "ALL":
                default:
                    result.add(event);
                    break;
            }
        }
        Log.d("MAP_FILTER", "Filtered result count: " + result.size());
        return result;
    }

    private void geocodeAndPlaceMarker(Event event) {
        executor.execute(() -> {
            try {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocationName(event.getLocation(), 1);

                if (addresses != null && !addresses.isEmpty()) {
                    Address address = addresses.get(0);
                    LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());

                    mainHandler.post(() -> {
                        if (googleMap == null) return;

                        float markerColor = event.getCategory() == Event.Category.ACADEMIC
                                ? BitmapDescriptorFactory.HUE_RED
                                : BitmapDescriptorFactory.HUE_YELLOW;

                        MarkerOptions options = new MarkerOptions()
                                .position(latLng)
                                .title(event.getTitle())
                                .icon(BitmapDescriptorFactory.defaultMarker(markerColor));

                        Marker marker = googleMap.addMarker(options);
                        if (marker != null) markerEventMap.put(marker, event);
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void showBottomSheet(Event event) {
        bsTitle.setText(event.getTitle());
        bsDate.setText(event.getDate());
        bsTime.setText(event.getTime());
        bsLocation.setText(event.getLocation());
        bsCategory.setText(event.getCategory().name());

        // Color the category badge to match your existing style
        if (event.getCategory() == Event.Category.ACADEMIC) {
            bsCategory.setBackgroundColor(Color.parseColor("#C8102E")); // CycloneRed
            bsCategory.setTextColor(Color.WHITE);
        } else {
            bsCategory.setBackgroundColor(Color.parseColor("#F1BE48")); // ISU Gold
            bsCategory.setTextColor(Color.BLACK);
        }

        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    private String getCurrentUsername() {
        return getSharedPreferences("user_prefs", MODE_PRIVATE)
                .getString("username", "");
    }
}