package com.example.app.ui.events;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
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
        private final List<JSONObject> isuEvents = new ArrayList<>();
        private final java.util.Map<Long, String> orgIdToName = new java.util.HashMap<>();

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

            binding.tabIsu.setOnClickListener(v -> {
                selectedTab = "isu";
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

                        int userId = requireContext()
                                .getSharedPreferences("auth", android.content.Context.MODE_PRIVATE)
                                .getInt("userId", -1);
                        if (userId == -1) return;

                        JSONObject body = new JSONObject();
                        body.put("title", event.getTitle());
                        body.put("description", event.getDescription());
                        body.put("date", event.getDate());
                        body.put("time", event.getTime());
                        body.put("location", event.getLocation());
                        body.put("category", event.getCategory().name());
                        body.put("visibility", "PUBLIC");
                        body.put("attending", 0);
                        if (event.getOrganizationId() != null) {
                            body.put("organizationId", event.getOrganizationId());
                        }

                        api.createEvent(userId, body,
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
                    int userId = requireContext()
                            .getSharedPreferences("auth", android.content.Context.MODE_PRIVATE)
                            .getInt("userId", -1);
                    if (userId == -1) return;
                    api.removeRsvp(userId, eventId,
                            response -> attendingEvents.removeIf(e -> e.getEventId() == eventId),
                            error -> attendingEvents.removeIf(e -> e.getEventId() == eventId)
                    );
                });
                dialog.show(getParentFragmentManager(), "attending");
            });

            updateTabs();
            loadOrgNames();
            loadEventsFromBackend();
            loadAttendingFromBackend();
            loadIsuEvents();
        }

        private void loadOrgNames() {
            api.getOrganizations(orgs -> {
                orgIdToName.clear();
                for (int i = 0; i < orgs.length(); i++) {
                    JSONObject org = orgs.optJSONObject(i);
                    if (org == null) continue;
                    long id = org.optLong("id", -1);
                    String name = org.optString("name", "");
                    if (id != -1 && !name.isEmpty()) orgIdToName.put(id, name);
                }
                refreshEvents();
            }, err -> {});
        }

        private void loadAttendingFromBackend() {
            int userId = requireContext()
                    .getSharedPreferences("auth", android.content.Context.MODE_PRIVATE)
                    .getInt("userId", -1);

            if (userId == -1) return;

            api.getUserRsvps(userId,
                    response -> {
                        attendingEvents.clear();

                        int total = response.length();
                        if (total == 0) return;

                        final int[] completed = {0}; // track async calls

                        for (int i = 0; i < total; i++) {
                            try {
                                JSONObject obj = response.getJSONObject(i);
                                int eventId;
                                if (obj.has("event")) {
                                    JSONObject eventObj = obj.getJSONObject("event");
                                    eventId = eventObj.optInt("eventId", 0);
                                } else {
                                    eventId = obj.optInt("eventId", 0);
                                }
                                api.getEvent(eventId,
                                        eventResponse -> {
                                            Event event = Event.fromJson(eventResponse);
                                            if (event != null) {
                                                attendingEvents.add(event);
                                            }
                                            completed[0]++;
                                            if (completed[0] == total) {
                                                requireActivity().runOnUiThread(() -> {
                                                });
                                            }
                                        },
                                        error -> {
                                            completed[0]++;
                                        }
                                );

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    },
                    error -> {}
            );
        }

        private void loadEventsFromBackend() {
            api.getEvents(
                    response -> {
                        try {
                            backendEvents.clear();
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject raw = response.getJSONObject(i);
                                Event event = Event.fromJson(raw);
                                if (event != null) {
                                    backendEvents.add(event);
                                } else {
                                    Log.e("EVENT_PARSE", "Failed to parse: " + raw.toString());
                                }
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
            binding.tabAcademic.setBackgroundResource(R.drawable.bg_tab_inactive);
            binding.tabAcademic.setTextColor(Color.BLACK);
            binding.tabSocial.setBackgroundResource(R.drawable.bg_tab_inactive);
            binding.tabSocial.setTextColor(Color.BLACK);
            binding.tabIsu.setBackgroundResource(R.drawable.bg_tab_inactive);
            binding.tabIsu.setTextColor(Color.BLACK);

            switch (selectedTab) {
                case "academic":
                    binding.tabAcademic.setBackgroundResource(R.drawable.bg_tab_academic_active);
                    binding.tabAcademic.setTextColor(Color.WHITE);
                    break;
                case "social":
                    binding.tabSocial.setBackgroundResource(R.drawable.bg_tab_social_active);
                    binding.tabSocial.setTextColor(Color.BLACK);
                    break;
                case "isu":
                    binding.tabIsu.setBackgroundResource(R.drawable.bg_tab_academic_active);
                    binding.tabIsu.setTextColor(Color.WHITE);
                    break;
            }
        }

        private void refreshEvents() {
            binding.eventsContainer.removeAllViews();

            if (selectedTab.equals("isu")) {
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
                for (JSONObject obj : isuEvents) {
                    String title = obj.optString("title", "");
                    if (title.equalsIgnoreCase("University Holiday")) continue;

                    String start = obj.optString("start", "");
                    String date = start.contains("T") ? start.split("T")[0] : start;
                    if (date.compareTo(today) < 0) continue;

                    addIsuEventCard(obj);
                }
                return;
            }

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

        private void loadIsuEvents() {
            api.getIsuEvents(
                response -> {
                    isuEvents.clear();
                    JSONArray events = response.optJSONArray("events");
                    if (events != null) {
                        for (int i = 0; i < events.length(); i++) {
                            JSONObject obj = events.optJSONObject(i);
                            if (obj != null) isuEvents.add(obj);
                        }
                    }
                    if (selectedTab.equals("isu")) refreshEvents();
                },
                error -> { /* silently fail — ISU API unavailable */ }
            );
        }

        private void addIsuEventCard(JSONObject obj) {
            View card = LayoutInflater.from(requireContext())
                    .inflate(R.layout.events_item_card, binding.eventsContainer, false);

            String start = obj.optString("start", "");
            String date = start.contains("T") ? start.split("T")[0] : start;
            String timeFull = start.contains("T") ? start.split("T")[1] : "";
            String time = timeFull.length() >= 5 ? timeFull.substring(0, 5) : timeFull;

            String title    = obj.optString("title", "");
            String desc     = obj.optString("description", "");
            String location = obj.optString("location", "");
            String url      = obj.optString("url", "");

            int eventId;
            try { eventId = Integer.parseInt(obj.optString("groupId", "0")); }
            catch (Exception e) { eventId = 0; }

            ((TextView) card.findViewById(R.id.eventTitle)).setText(title);
            ((TextView) card.findViewById(R.id.eventDescription)).setText(desc);
            ((TextView) card.findViewById(R.id.eventDate)).setText(date);
            ((TextView) card.findViewById(R.id.eventTime)).setText(time);
            card.findViewById(R.id.eventCreatorRow).setVisibility(View.GONE);

            final int finalEventId = eventId;
            card.setOnClickListener(v -> {
                IsuEventDialogFragment dialog = IsuEventDialogFragment.newInstance(
                        finalEventId, title, desc, date, time, location, url);
                dialog.setOnRsvpConfirmedListener(confirmedEvent -> {
                    if (!isAlreadyAttending(confirmedEvent.getEventId())) {
                        int userId = requireContext()
                                .getSharedPreferences("auth", android.content.Context.MODE_PRIVATE)
                                .getInt("userId", -1);
                        if (userId == -1) return;
                        try {
                            JSONObject body = new JSONObject();
                            body.put("title", title);
                            body.put("description", desc);
                            body.put("date", date);
                            body.put("time", time);
                            body.put("location", location);
                            api.rsvpToIsuEvent(userId, body,
                                    response -> attendingEvents.add(confirmedEvent),
                                    error -> {}
                            );
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
                dialog.show(getParentFragmentManager(), "isu_event");
            });

            binding.eventsContainer.addView(card);
        }

        private void addEventCard(Event event) {
            View card = LayoutInflater.from(requireContext())
                    .inflate(R.layout.events_item_card, binding.eventsContainer, false);

            TextView title = card.findViewById(R.id.eventTitle);
            TextView desc = card.findViewById(R.id.eventDescription);
            TextView date = card.findViewById(R.id.eventDate);
            TextView time = card.findViewById(R.id.eventTime);
            TextView creatorName = card.findViewById(R.id.eventCreatorName);
            View creatorRow = card.findViewById(R.id.eventCreatorRow);

            title.setText(event.getTitle());
            desc.setText(event.getDescription());
            date.setText(event.getDate());
            time.setText(event.getTime());

            String creator = event.getCreator();
            if (creator != null && !creator.trim().isEmpty()) {
                creatorName.setText(creator);
                creatorRow.setVisibility(View.VISIBLE);
            } else {
                creatorRow.setVisibility(View.GONE);
            }

            TextView orgBadge = card.findViewById(R.id.eventOrgBadge);
            Long orgId = event.getOrganizationId();
            String orgName = orgId != null ? orgIdToName.get(orgId) : null;
            if (orgName != null && !orgName.isEmpty()) {
                orgBadge.setText("REPPING: " + orgName.toUpperCase());
                orgBadge.setVisibility(View.VISIBLE);
            } else {
                orgBadge.setVisibility(View.GONE);
            }

            card.setOnClickListener(v -> {
                EventsRsvpDialogFragment dialog =
                        EventsRsvpDialogFragment.newInstance(event);

                dialog.setOnRsvpConfirmedListener(confirmedEvent -> {
                    if (!isAlreadyAttending(confirmedEvent.getEventId())) {
                        int userId = requireContext()
                                .getSharedPreferences("auth", android.content.Context.MODE_PRIVATE)
                                .getInt("userId", -1);
                        if (userId == -1) return;
                        api.rsvpToEvent(userId, confirmedEvent.getEventId(),
                                response -> {
                                    attendingEvents.add(confirmedEvent);
                                    promptAddToCalendar(confirmedEvent);
                                },
                                error -> {}
                        );
                    }
                });

                dialog.setOnEventDeletedListener(eventId -> {
                    // The dialog's id was captured when the card was clicked. If the
                    // backend reassigned the id during a prior PUT, that captured id
                    // can be stale. Re-resolve by title+date against the freshest
                    // backendEvents before issuing the DELETE.
                    int idToDelete = eventId;
                    for (Event e : backendEvents) {
                        if (e.getTitle().equals(event.getTitle())
                                && e.getDate().equals(event.getDate())) {
                            idToDelete = e.getEventId();
                            break;
                        }
                    }
                    int delRequesterId = requireContext()
                            .getSharedPreferences("auth", android.content.Context.MODE_PRIVATE)
                            .getInt("userId", -1);
                    android.util.Log.d("DELETE", "Deleting event: " + idToDelete
                            + " (dialog id was " + eventId + ")");
                    api.deleteEvent(idToDelete, delRequesterId,
                            response -> loadEventsFromBackend(),
                            error -> loadEventsFromBackend()
                    );
                });

                dialog.setOnEventEditedListener((eventId, currentEvent) -> {
                    String existingOrgName = currentEvent.getOrganizationId() != null
                            ? orgIdToName.get(currentEvent.getOrganizationId())
                            : null;
                    EventsCreateDialogFragment editDialog =
                            EventsCreateDialogFragment.newInstanceForEdit(currentEvent, existingOrgName);
                    editDialog.setOnEventCreatedListener(updatedEvent -> {
                        try {
                            // Backend Events entity has creator as User and attendees
                            // as List<User>; sending creator as a String or attendees
                            // as an empty array makes Jackson reject the body with 400
                            // and the update silently fails. Match the CREATE shape
                            // (which only sends primitives) so the partial-update path
                            // in EventService.updateEvent runs cleanly.
                            JSONObject body = new JSONObject();
                            body.put("title", updatedEvent.getTitle());
                            body.put("description", updatedEvent.getDescription());
                            body.put("date", updatedEvent.getDate());
                            body.put("time", updatedEvent.getTime());
                            body.put("location", updatedEvent.getLocation());
                            body.put("category", updatedEvent.getCategory().name());
                            body.put("visibility", "PUBLIC");
                            body.put("attending", 0);
                            if (updatedEvent.getOrganizationId() != null) {
                                body.put("organizationId", updatedEvent.getOrganizationId());
                            }
                            int updRequesterId = requireContext()
                                    .getSharedPreferences("auth", android.content.Context.MODE_PRIVATE)
                                    .getInt("userId", -1);
                            api.updateEvent(eventId, updRequesterId, body,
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