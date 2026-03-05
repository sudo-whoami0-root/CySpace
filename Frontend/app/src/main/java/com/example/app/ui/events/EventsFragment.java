package com.example.app.ui.events;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.app.R;
import com.example.app.databinding.FragmentEventsBinding;
import com.example.app.model.Event;
import com.example.app.model.EventData;

import java.util.ArrayList;
import java.util.List;

public class EventsFragment extends Fragment {

    private FragmentEventsBinding binding;
    private String selectedTab = "academic";
    private String searchQuery = "";
    private final List<Event> userEvents = new ArrayList<>();
    private final List<Event> attendingEvents = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentEventsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tabAcademic.setOnClickListener(v -> {
            selectedTab = "academic";
            updateTabs();
            refreshEvents();
        });

        binding.tabSocial.setOnClickListener(v -> {
            selectedTab = "social";
            updateTabs();
            refreshEvents();
        });

        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                searchQuery = s.toString();
                refreshEvents();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.btnCreateEvent.setOnClickListener(v -> {
            EventsCreateDialogFragment dialog = new EventsCreateDialogFragment();
            dialog.setOnEventCreatedListener(event -> {
                userEvents.add(event);
                refreshEvents();
            });
            dialog.show(getParentFragmentManager(), "create");
        });

        binding.btnViewAttending.setOnClickListener(v -> {
            EventsAttendingDialogFragment dialog = new EventsAttendingDialogFragment();
            dialog.setAttendingEvents(attendingEvents);
            dialog.setOnRsvpRemovedListener(eventId -> {
                attendingEvents.removeIf(e -> e.getId().equals(eventId));
            });
            dialog.show(getParentFragmentManager(), "attending");
        });

        updateTabs();
        refreshEvents();
    }

    private void updateTabs() {
        if (selectedTab.equals("academic")) {
            binding.tabAcademic.setBackgroundResource(R.drawable.bg_tab_academic_active);
            binding.tabAcademic.setTextColor(Color.WHITE);
            binding.tabSocial.setBackgroundResource(R.drawable.bg_tab_inactive);
            binding.tabSocial.setTextColor(Color.BLACK);
        } else {
            binding.tabSocial.setBackgroundResource(R.drawable.bg_tab_social_active);
            binding.tabSocial.setTextColor(Color.BLACK);
            binding.tabAcademic.setBackgroundResource(R.drawable.bg_tab_inactive);
            binding.tabAcademic.setTextColor(Color.BLACK);
        }
    }

    private void refreshEvents() {
        binding.eventsContainer.removeAllViews();
        String query = searchQuery.toLowerCase().trim();

        List<Event> allEvents = new ArrayList<>(EventData.getMockEvents());
        allEvents.addAll(userEvents);

        for (Event event : allEvents) {
            if (!event.getCategory().equals(selectedTab)) continue;
            if (!query.isEmpty()) {
                boolean matchesTitle = event.getTitle().toLowerCase().contains(query);
                boolean matchesDesc = event.getDescription().toLowerCase().contains(query);
                if (!matchesTitle && !matchesDesc) continue;
            }
            addEventCard(event);
        }
    }

    private void addEventCard(Event event) {
        View card = LayoutInflater.from(requireContext())
                .inflate(R.layout.events_item_card, binding.eventsContainer, false);

        TextView title = card.findViewById(R.id.eventTitle);
        TextView desc = card.findViewById(R.id.eventDescription);
        TextView date = card.findViewById(R.id.eventDate);
        TextView time = card.findViewById(R.id.eventTime);

        title.setText(event.getTitle());
        desc.setText(event.getDescription());
        date.setText(event.getDate());
        time.setText(event.getTime());

        card.setOnClickListener(v -> {
            EventsRsvpDialogFragment dialog = EventsRsvpDialogFragment.newInstance(event);
            dialog.setOnRsvpConfirmedListener(confirmedEvent -> {
                if (!isAlreadyAttending(confirmedEvent.getId())) {
                    attendingEvents.add(confirmedEvent);
                }
            });
            dialog.show(getParentFragmentManager(), "rsvp");
        });

        binding.eventsContainer.addView(card);
    }

    private boolean isAlreadyAttending(String eventId) {
        for (Event e : attendingEvents) {
            if (e.getId().equals(eventId)) return true;
        }
        return false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}