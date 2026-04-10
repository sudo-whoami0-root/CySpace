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
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.content.Intent;
import android.provider.CalendarContract;

import java.util.Calendar;
import com.example.app.R;
import com.example.app.databinding.FragmentEventsBinding;
import com.example.app.model.Event;
import com.example.app.model.EventData;
import com.example.app.network.APIHandler;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

    public class EventsFragment extends Fragment {

        private FragmentEventsBinding binding;
        private APIHandler api;
        private String selectedTab = "academic";
        private String searchQuery = "";
        private final List<Event> backendEvents = new ArrayList<>();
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

            api = new APIHandler(requireContext());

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
                    // Send to backend
                    try {

                        String username = requireContext()
                                .getSharedPreferences("auth",
                                        android.content.Context.MODE_PRIVATE)
                                .getString("username", "");
                        if (username.isEmpty()) return;

                        JSONObject body = new JSONObject();
                        body.put("title", event.getTitle());
                        body.put("description", event.getDescription());
                        body.put("date", event.getDate());
                        body.put("time", event.getTime());
                        body.put("location", event.getLocation());
                        body.put("category", event.getCategory().name());
                        body.put("visibility", "PUBLIC");
                        body.put("creator", username);
                        body.put("attending", 0);
                        body.put("attendees", new JSONArray());

                        api.createEvent(body,
                                response -> {
                                    loadEventsFromBackend();
                                    promptAddToCalendar(event);
                                },
                                error -> {
                                    backendEvents.add(event);
                                    refreshEvents();
                                    promptAddToCalendar(event);
                                }
                        );
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
                dialog.show(getParentFragmentManager(), "create");
            });

            binding.btnViewAttending.setOnClickListener(v -> {
                EventsAttendingDialogFragment dialog = new EventsAttendingDialogFragment();
                dialog.setAttendingEvents(attendingEvents);
                dialog.setOnRsvpRemovedListener(eventId -> {
                    api.removeRsvp(eventId,
                            response -> attendingEvents.removeIf(e -> e.getEventId() ==
                                    eventId),
                            error -> attendingEvents.removeIf(e -> e.getEventId() == eventId)
                    );
                });
                dialog.show(getParentFragmentManager(), "attending");
            });

            updateTabs();
            loadEventsFromBackend();
        }

        private void loadEventsFromBackend() {
            api.getEvents(
                    response -> {
                        try {
                            backendEvents.clear();
                            for (int i = 0; i < response.length(); i++) {
                                Event event =
                                        Event.fromJson(response.getJSONObject(i));
                                if (event != null) backendEvents.add(event);
                            }
                            refreshEvents();
                        } catch (Exception e) {
                            e.printStackTrace();
                            fallbackToMock();
                        }
                    },
                    error -> fallbackToMock()
            );
        }

        private void fallbackToMock() {
            backendEvents.clear();
            backendEvents.addAll(EventData.getMockEvents());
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

            for (Event event : backendEvents) {
                if (!event.getCategory().name().equalsIgnoreCase(selectedTab)) continue;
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
                EventsRsvpDialogFragment dialog =
                        EventsRsvpDialogFragment.newInstance(event);

                dialog.setOnRsvpConfirmedListener(confirmedEvent -> {
                    if (!isAlreadyAttending(confirmedEvent.getEventId())) {
                        api.rsvpToEvent(confirmedEvent.getEventId(),
                                response -> {
                                    attendingEvents.add(confirmedEvent);
                                    promptAddToCalendar(confirmedEvent);
                                },
                                error -> {
                                    attendingEvents.add(confirmedEvent);
                                    promptAddToCalendar(confirmedEvent);
                                }
                        );
                    }
                });

                dialog.setOnEventDeletedListener(eventId -> {
                    android.util.Log.d("DELETE", "Deleting event: " + eventId);
                    api.deleteEvent(eventId,
                            response -> loadEventsFromBackend(),
                            error -> loadEventsFromBackend()
                    );
                });

                dialog.setOnEventEditedListener((eventId, currentEvent) -> {
                    EventsCreateDialogFragment editDialog =
                            EventsCreateDialogFragment.newInstanceForEdit(currentEvent);
                    editDialog.setOnEventCreatedListener(updatedEvent -> {
                        try {
                            String username = requireContext()
                                    .getSharedPreferences("auth",
                                            android.content.Context.MODE_PRIVATE)
                                    .getString("username", "");
                            JSONObject body = new JSONObject();
                            body.put("title", updatedEvent.getTitle());
                            body.put("description", updatedEvent.getDescription());
                            body.put("date", updatedEvent.getDate());
                            body.put("time", updatedEvent.getTime());
                            body.put("location", updatedEvent.getLocation());
                            body.put("category", updatedEvent.getCategory().name());
                            body.put("visibility", "PUBLIC");
                            body.put("creator", username);
                            body.put("attending", 0);
                            body.put("attendees", new JSONArray());
                            api.updateEvent(eventId, body,
                                    response -> loadEventsFromBackend(),
                                    error -> loadEventsFromBackend()
                            );
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                    editDialog.show(getParentFragmentManager(), "edit");
                });

                dialog.show(getParentFragmentManager(), "rsvp");
            });

            binding.eventsContainer.addView(card);
        }

        private void promptAddToCalendar(Event event) {
            if (getContext() == null) return;
            new AlertDialog.Builder(requireContext())
                    .setTitle("Add to Google Calendar?")
                    .setMessage(event.getTitle())
                    .setPositiveButton("ADD", (d, w) -> {
                        try {
                            String[] dateParts = event.getDate().split("-");
                            String[] timeParts = event.getTime().split(":");
                            Calendar start = Calendar.getInstance();
                            start.set(
                                    Integer.parseInt(dateParts[0]),
                                    Integer.parseInt(dateParts[1]) - 1,
                                    Integer.parseInt(dateParts[2]),
                                    Integer.parseInt(timeParts[0]),
                                    Integer.parseInt(timeParts[1]),
                                    0
                            );
                            long startMs = start.getTimeInMillis();
                            long endMs   = startMs + 60 * 60 * 1000; // +1 hour

                            Intent intent = new Intent(Intent.ACTION_INSERT)
                                    .setData(CalendarContract.Events.CONTENT_URI)
                                    .putExtra(CalendarContract.Events.TITLE, event.getTitle())
                                    .putExtra(CalendarContract.Events.DESCRIPTION, event.getDescription())
                                    .putExtra(CalendarContract.Events.EVENT_LOCATION, event.getLocation())
                                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMs)
                                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMs);
                            startActivity(intent);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    })
                    .setNegativeButton("SKIP", null)
                    .show();
        }

        private boolean isAlreadyAttending(int eventId) {
            for (Event e : attendingEvents) {
                if (e.getEventId() == eventId) return true;
            }
            return false;
        }

        @Override
        public void onDestroyView() {
            super.onDestroyView();
            binding = null;
        }
    }
