package com.example.app.model;

import java.util.ArrayList;
import java.util.List;

public class EventData {

    public static List<Event> getMockEvents() {
        List<Event> events = new ArrayList<>();

        events.add(new Event(1,
                "Machine Learning Workshop",
                "Introduction to ML algorithms and practical implementations with Python",
                "March 15, 2026", "2:00 PM - 5:00 PM",
                "Engineering Building, Room 301",
                45, Event.Category.ACADEMIC));

        events.add(new Event(2,
                "Spring Music Festival",
                "Live performances from local bands and student artists. Food trucks available!",
        "March 16, 2026", "7:00 PM - 11:00 PM",
                "Campus Green",
                500, Event.Category.SOCIAL));

        events.add(new Event(3,
                "Research Symposium",
                "Annual research presentations from graduate students across all departments.",
                "March 18, 2026", "9:00 AM - 4:00 PM",
                "Main Auditorium",
                120, Event.Category.ACADEMIC));

        events.add(new Event(4,
                "International Food Night",
                "Celebrate diversity with cuisine from around the world prepared by student clubs.",
                "March 20, 2026", "6:00 PM - 9:00 PM",
                "Student Union",
                200, Event.Category.SOCIAL));

        return events;
    }
}