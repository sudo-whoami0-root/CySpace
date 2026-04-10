package onetoone.Events;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class EventsController {

    @Autowired
    EventService eventService;

    //------------------------GET MAPPINGS ----------------------------------------

    //gets all events
    @GetMapping("/events")
    public List<Events> getEvents(){
        return eventService.getAllEvents();
    }

    //gets specific event by id
    @GetMapping("/events/{id}")
    public Events getEventById(@PathVariable long id){
        return eventService.getEventByID(id);
    }

    //gets filtered event list by category (CATEGORY IS AN ENUM)
    @GetMapping("/events/categories")
    public List<Events> filteredByCategory(@RequestParam Category category){
        return eventService.filteredEvents(category);
    }

    //for search logic, filters out titles of events ignoring case
    @GetMapping("/events/names")
    public List<Events> filteredBySearch(@RequestParam String title){
        return eventService.filteredNames(title);
    }

    //for front end implementation of private and public enums
    @GetMapping("/events/visibility-options")
    public Visibility[] getOptions(){
        return eventService.visibilities();
    }

    // gets the trending events
    @GetMapping("/events/trending")
    public List<TrendingEvents> getTrendingEvents() {
        return eventService.getTrendingEvents();
    }

    // ---------------------- Post methods -----------------------------

    //creates event
    @PostMapping("/events/users/{studentId}")
    public Events createEvent(@RequestBody Events event, @PathVariable int studentId){
        return eventService.createEvent(event, studentId);
    }

    //adds an attendee to the table
    @PostMapping("/events/{eventId}/attendees/{userId}")
    public String addAttendee(@PathVariable long eventId, @PathVariable int userId){
        return eventService.addAttendees(eventId, userId);
    }

    @PostMapping("/events/test-broadcast")
    public String testBroadcast() {
        eventService.broadcastTrendingEvents();
        return "broadcast sent";
    }

    // -----------------------PUT methods -------------------------------

    //updates a event
    @PutMapping("/events/{id}")
    public Events updateEvent(@PathVariable long id, @RequestBody Events event){
        return eventService.updateEvent(id, event);
    }

    //-----------------------DELETE METHODS ----------------------------------

    //deletes an event
    @DeleteMapping("/events/{id}")
    public String deleteEvent(@PathVariable long id){
        return eventService.deleteEvent(id);
    }

    //removes an attendee from the list
    @DeleteMapping("/events/{eventId}/attendees/{userId}")
    public String removeAttendee(@PathVariable long eventId, @PathVariable int userId){
        return eventService.removeAttendee(eventId, userId);
    }
}