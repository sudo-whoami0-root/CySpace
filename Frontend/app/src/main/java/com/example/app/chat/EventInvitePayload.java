package com.example.app.chat;

import org.json.JSONObject;

/**
 * Compact wire-format for an event invite posted in chat. Encoded into the
 * chatMessage.message field with the [event] prefix so it travels through the
 * existing STOMP pipeline unchanged.
 */
public class EventInvitePayload {
    public static final String PREFIX = "[event]";

    public final int id;
    public final String title;
    public final String description;
    public final String date;
    public final String time;
    public final String location;
    public final String category;

    public EventInvitePayload(int id, String title, String description,
                              String date, String time, String location, String category) {
        this.id = id;
        this.title = title == null ? "" : title;
        this.description = description == null ? "" : description;
        this.date = date == null ? "" : date;
        this.time = time == null ? "" : time;
        this.location = location == null ? "" : location;
        this.category = category == null ? "SOCIAL" : category;
    }

    public String encode() {
        try {
            JSONObject obj = new JSONObject();
            obj.put("id", id);
            obj.put("title", title);
            obj.put("description", description);
            obj.put("date", date);
            obj.put("time", time);
            obj.put("location", location);
            obj.put("category", category);
            return PREFIX + obj.toString();
        } catch (Exception e) {
            return PREFIX + "{}";
        }
    }

    public static EventInvitePayload decode(String content) {
        if (content == null || !content.startsWith(PREFIX)) return null;
        try {
            JSONObject obj = new JSONObject(content.substring(PREFIX.length()));
            return new EventInvitePayload(
                    obj.optInt("id", 0),
                    obj.optString("title", ""),
                    obj.optString("description", ""),
                    obj.optString("date", ""),
                    obj.optString("time", ""),
                    obj.optString("location", ""),
                    obj.optString("category", "SOCIAL"));
        } catch (Exception e) {
            return null;
        }
    }
}
