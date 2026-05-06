package onetoone.Events;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class EventsController {
    @Autowired
    private EventService eventService;

    //------------------------GET MAPPINGS ----------------------------------------

    //gets all events
    @GetMapping("/events")
    public List<Events> getEvents(){
        return eventService.getAllEvents();
    }

    //gets specific event by id
    @GetMapping("/events/{id}")
    public ResponseEntity<Events> getEventById(@PathVariable long id){
        Events event = eventService.getEventByID(id);
        if (event == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(event);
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



    //creates event
    @PostMapping("/events/users/{studentId}")
    public Events createEvent(@RequestBody Events event, @PathVariable int studentId){
        return eventService.createEvent(event, studentId);
    }

    @PostMapping("/events/test-broadcast")
    public String testBroadcast() {
        eventService.broadcastTrendingEvents();
        return "broadcast sent";
    }

    //PUT methods

    //updates a event
    @PutMapping("/events/{id}")
    public ResponseEntity<?> updateEvent(@PathVariable long id,
                                         @RequestParam int requesterId,
                                         @RequestBody Events event) {
        Events existingEvent = eventService.getEventByID(id);

        if (existingEvent == null) {
            return ResponseEntity.status(404).body("Event not found");
        }

        Events updatedEvent = eventService.updateEvent(id, event, requesterId);

        if (updatedEvent == null) {
            return ResponseEntity.status(403).body("You do not have permission to update this event");
        }

        return ResponseEntity.ok(updatedEvent);
    }


    @DeleteMapping("/events/{id}")
    public ResponseEntity<String> deleteEvent(@PathVariable long id,
                                              @RequestParam int requesterId) {
        String result = eventService.deleteEvent(id, requesterId);

        if (result.equals("This event does not exist, try another ID")) {
            return ResponseEntity.status(404).body(result);
        }

        if (result.equals("User does not exist, try again")) {
            return ResponseEntity.status(404).body(result);
        }

        if (result.equals("You do not have permission to delete this event")) {
            return ResponseEntity.status(403).body(result);
        }

        return ResponseEntity.ok(result);
    }




}


