package com.example.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.app.model.Event;
import com.example.app.model.EventData;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.List;

public class EventParserTest {

    private JSONObject baseEventJson() throws Exception {
        JSONObject obj = new JSONObject();
        obj.put("eventId", 42);
        obj.put("title", "Hackathon");
        obj.put("description", "24-hour build night");
        obj.put("date", "2026-04-12");
        obj.put("time", "18:00");
        obj.put("location", "Howe Hall, Ames");
        obj.put("category", "ACADEMIC");
        obj.put("visibility", "PUBLIC");
        obj.put("attending", 17);
        return obj;
    }

    @Test
    public void fromJson_withAllFields_parsesCorrectly() throws Exception {
        JSONObject obj = baseEventJson();
        obj.put("creator", "JarMuser");
        obj.put("attendees", new JSONArray().put("alice").put("bob"));

        Event e = Event.fromJson(obj);

        assertNotNull(e);
        assertEquals(42, e.getEventId());
        assertEquals("Hackathon", e.getTitle());
        assertEquals("24-hour build night", e.getDescription());
        assertEquals("2026-04-12", e.getDate());
        assertEquals("18:00", e.getTime());
        assertEquals("Howe Hall, Ames", e.getLocation());
        assertEquals(Event.Category.ACADEMIC, e.getCategory());
        assertEquals(Event.Visibility.PUBLIC, e.getVisibility());
        assertEquals(17, e.getAttending());
        assertEquals("JarMuser", e.getCreator());
        assertEquals(2, e.getAttendees().size());
    }

    @Test
    public void fromJson_withNestedCreatorObject_extractsUsername() throws Exception {
        JSONObject obj = baseEventJson();
        JSONObject creator = new JSONObject();
        creator.put("id", 17);
        creator.put("username", "JarMuser");
        creator.put("firstName", "Jar");
        creator.put("lastName", "Muser");
        obj.put("creator", creator);

        Event e = Event.fromJson(obj);

        assertNotNull(e);
        assertEquals("JarMuser", e.getCreator());
    }

    @Test
    public void fromJson_withCreatorAsString_returnsString() throws Exception {
        JSONObject obj = baseEventJson();
        obj.put("creator", "legacyName");

        Event e = Event.fromJson(obj);

        assertNotNull(e);
        assertEquals("legacyName", e.getCreator());
    }

    @Test
    public void fromJson_withMissingCreator_returnsEmpty() throws Exception {
        JSONObject obj = baseEventJson();

        Event e = Event.fromJson(obj);

        assertNotNull(e);
        assertEquals("", e.getCreator());
    }

    @Test
    public void fromJson_withBadCategoryEnum_fallsBackToSocial() throws Exception {
        JSONObject obj = baseEventJson();
        obj.put("category", "NOT_A_REAL_CATEGORY");

        Event e = Event.fromJson(obj);

        assertNotNull(e);
        assertEquals(Event.Category.SOCIAL, e.getCategory());
    }

    @Test
    public void fromJson_withBadVisibilityEnum_fallsBackToPublic() throws Exception {
        JSONObject obj = baseEventJson();
        obj.put("visibility", "SECRET");

        Event e = Event.fromJson(obj);

        assertNotNull(e);
        assertEquals(Event.Visibility.PUBLIC, e.getVisibility());
    }

    @Test
    public void fromJson_withMissingAttendees_returnsEmptyList() throws Exception {
        JSONObject obj = baseEventJson();

        Event e = Event.fromJson(obj);

        assertNotNull(e);
        assertNotNull(e.getAttendees());
        assertEquals(0, e.getAttendees().size());
    }

    @Test
    public void fromJson_withWrappedEventObject_unwraps() throws Exception {
        JSONObject inner = baseEventJson();
        inner.put("title", "Wrapped Title");
        JSONObject wrapper = new JSONObject();
        wrapper.put("event", inner);

        Event e = Event.fromJson(wrapper);

        assertNotNull(e);
        assertEquals("Wrapped Title", e.getTitle());
        assertEquals(42, e.getEventId());
    }

    @Test
    public void fromJson_withMalformedJson_returnsNull() throws Exception {
        // "event" key exists but its value is a string, not a JSONObject —
        // forces getJSONObject("event") to throw, hitting the catch → null.
        JSONObject malformed = new JSONObject();
        malformed.put("event", "this is not an object");

        Event e = Event.fromJson(malformed);

        assertNull(e);
    }

    @Test
    public void getShortLocation_withComma_returnsCity() {
        Event e = new Event(1, "t", "d", "2026-01-01", "10:00",
                "Ames, IA", 0, Event.Category.SOCIAL);

        assertEquals("Ames", e.getShortLocation());
    }

    @Test
    public void getShortLocation_withoutComma_returnsFull() {
        Event e = new Event(1, "t", "d", "2026-01-01", "10:00",
                "Campus Green", 0, Event.Category.SOCIAL);

        assertEquals("Campus Green", e.getShortLocation());
    }

    @Test
    public void getMockEvents_returnsExpectedSeed() {
        List<Event> mocks = EventData.getMockEvents();

        assertEquals(4, mocks.size());
        assertEquals("Machine Learning Workshop", mocks.get(0).getTitle());
        assertEquals(Event.Category.ACADEMIC, mocks.get(0).getCategory());
        assertEquals("Spring Music Festival", mocks.get(1).getTitle());
        assertEquals(Event.Category.SOCIAL, mocks.get(1).getCategory());
        assertEquals("Research Symposium", mocks.get(2).getTitle());
        assertEquals("International Food Night", mocks.get(3).getTitle());
        assertTrue(mocks.get(1).getAttending() > 0);
    }
}
