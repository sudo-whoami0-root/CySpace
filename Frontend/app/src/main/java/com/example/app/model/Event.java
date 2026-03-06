package com.example.app.model;

public class Event {
    private String id;
    private String title;
    private String description;
    private String date;
    private String time;
    private String location;
    private int attending;
    private String category;

    public Event(String id, String title, String description, String date,
                 String time, String location, int attending, String category) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.location = location;
        this.attending = attending;
        this.category = category;
    }

    // Getters and setters
    public String getId() {
        return id;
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

    public int getAttending() {
        return attending;
    }

    public String getCategory() {
        return category;
    }

    public String getShortLocation() {
        int comma = location.indexOf(',');
        return (comma > 0) ? location.substring(0, comma) : location;
    }
}
