package onetoone.Events;


import onetoone.Users.User;
import onetoone.Users.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {
    @Autowired
    EventsRepository eventsRepository;
    @Autowired
    private UserRepository userRepository;


    //lists all events in repo
    public List<Events> getAllEvents(){
        return eventsRepository.findAll();
    }

    //lists event by respective id in db
    public Events getEventByID(long id){
        return eventsRepository.findByEventId(id);
    }

    //creates event (post)
    public Events createEvent(Events ev){
        if(ev == null){
            return null;
        }
        //saves to repo
        eventsRepository.save(ev);
        //returns event based off input
        return ev;
    }

    //update event (put)
    public Events updateEvent(long id, Events ev){
        Events event = eventsRepository.findByEventId(id);
        if(event == null){
            return null;
        }

        if(ev == null){
            return null;
        }

        ev.setEventId(id);
        eventsRepository.save(ev);
        return eventsRepository.findByEventId(id);
    }

    //delete event (del)
    public String deleteEvent(long id){
        Events event = eventsRepository.findByEventId(id);
        if(event == null){
            return "This event does not exist, try another ID";
        }

        eventsRepository.delete(event);
        return "Success, event has been deleted! ID:" + id;
    }

    //for front end drop down implementation
    public Visibility[] visibilities(){
        return Visibility.values();
    }

    //filter logic based on academic or social events
    public List<Events> filteredEvents(Category category){
        return eventsRepository.findByCategory(category);
    }

    //for search bar - filter logic
    public List<Events> filteredNames(String title){
        return eventsRepository.findByTitleContainingIgnoreCase(title);
    }

    // add users to the attending list
    public String addAttendees(long eventId, int userId){
        Events event = eventsRepository.findByEventId(eventId);
        if(event == null){
            return "Event does not exist, try another event";
        }

        User user = userRepository.findById(userId);
        if(user == null){
            return "User does not exist, try again";
        }

        if(event.getAttendees().contains(user)){return "User already exists";}

        event.getAttendees().add(user);
        event.setAttending(event.getAttending() + 1);
        eventsRepository.save(event);
        return "Success, user was added to event: " + user.getFirstName();
    }

    //removes attendee
    public String removeAttendee(long eventId, int userId){
        Events event = eventsRepository.findByEventId(eventId);
        if(event == null){
            return "Event does not exist, try another event";
        }

        User user = userRepository.findById(userId);
        if(user == null){
            return "User does not exist, try again";
        }

        if(!event.getAttendees().contains(user)){return "This user is not in the event";}

        event.getAttendees().remove(user);
        event.setAttending(Math.max(0, event.getAttending() - 1));
        eventsRepository.save(event);
        return "attendee successfully removed";
    }



















}
