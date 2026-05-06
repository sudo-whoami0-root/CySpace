package com.example.app.model;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class Event {
    private int eventId;
    private String title;
    private String description;
    private String date;
    private String time;
    private String location;
    public enum Visibility {
        PUBLIC, PRIVATE
    }
    private Visibility visibility;
    private String creator;
    private List<String> attendees;
    private int attending;
    public enum Category {
        SOCIAL, ACADEMIC, ISU
    }
    private Category category;
    private Long organizationId;

    // Constructors

    public Event(int eventId, String title, String description, String date,
                 String time, String location, Visibility visibility, String creator,
                 List<String> attendees, int attending, Category category)
    {
        this.eventId = eventId;
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.location = location;
        this.visibility = visibility;
        this.creator = creator;
        this.attending = attending;
        this.category = category;
        this.attendees = attendees;
    }

    // Simplified constructor (for RSVP dialog, mock data, etc.)
    public Event(int eventId, String title, String description, String date,
                 String time, String location, int attending, Category category) {
        this.eventId = eventId;
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.location = location;
        this.attending = attending;
        this.visibility = Visibility.PUBLIC;
        this.creator = "";
        this.attendees = new ArrayList<>();
        this.category = category;
    }

    // Getters and setters
    public int getEventId() {
        return eventId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getLocation() {
        return location;
    }

    public Visibility getVisibility() {
        return visibility;
    }

    public String getCreator() {
        return creator;
    }

    public int getAttending() {
        return attending;
    }

    public Category getCategory() {
        return category;
    }

    public List<String> getAttendees() {
        return attendees;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }

    public void setAttendees(List<String> attendees) {
        this.attendees = attendees;
    }

    public String getShortLocation() {
        int comma = location.indexOf(',');
        return (comma > 0) ? location.substring(0, comma) : location;
    }

    public boolean isRsvped(String username) {
        if (attendees == null) return false;
        return attendees.contains(username);
    }

    public static Event fromJson(JSONObject obj) {
        try {
            if (obj.has("event")) {
                obj = obj.getJSONObject("event");
            }
            List<String> attendeeList = new ArrayList<>();
            JSONArray arr = obj.optJSONArray("attendees");
            if (arr != null) {
                for (int j = 0; j < arr.length(); j++) {
                    attendeeList.add(arr.getString(j));
                }
            }
            Visibility visibility = Visibility.PUBLIC;
            try {
                visibility = Visibility.valueOf(obj.optString("visibility", "PUBLIC"));
            } catch (Exception ignored) {}
            Category category = Category.SOCIAL;
            try {
                category = Category.valueOf(obj.optString("category", "SOCIAL"));
            } catch (Exception ignored) {}
            JSONObject creatorObj = obj.optJSONObject("creator");
            String creatorName = (creatorObj != null)
                    ? creatorObj.optString("username", "")
                    : obj.optString("creator", "");
            Event event = new Event(
                    obj.optInt("eventId", 0),
                    obj.optString("title", ""),
                    obj.optString("description", ""),
                    obj.optString("date", ""),
                    obj.optString("time", ""),
                    obj.optString("location", ""),
                    visibility,
                    creatorName,
                    attendeeList,
                    obj.optInt("attending", 0),
                    category
            );
            if (obj.has("organizationId") && !obj.isNull("organizationId")) {
                event.setOrganizationId(obj.optLong("organizationId"));
            }
            return event;
        } catch (Exception e) {
            e.printStackTrace(); // 🔥 ADD THIS FOR DEBUGGING
            return null;
        }
    }
}
