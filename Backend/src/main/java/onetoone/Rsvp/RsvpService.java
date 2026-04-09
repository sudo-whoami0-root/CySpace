package onetoone.Rsvp;

import jdk.jfr.Event;
import onetoone.Events.EventService;
import onetoone.Events.Events;
import onetoone.Events.EventsRepository;
import onetoone.Users.User;
import onetoone.Users.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class RsvpService{
    @Autowired
    private EventsRepository eventsRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RsvpRepository rsvpRepository;
    @Autowired
    private EventService eventService;

    public List<Rsvp> getAllRsvp(){return rsvpRepository.findAll();}

    public RsvpDTO createRsvp(int studentId, Long eventId){
        User user = userRepository.findById(studentId);
        Events event = eventsRepository.findByEventId(eventId);

        if(user == null){
            return null;
        }

        if(event == null){
            return null;
        }

        Rsvp rsvp = new Rsvp();
        rsvp.setUser(user);
        rsvp.setEvent(event);
        rsvp.setRsvpDate(LocalDate.now().toString());
        eventService.addAttendees(eventId, studentId);
        rsvpRepository.save(rsvp);

        return new RsvpDTO(studentId, eventId, rsvp.getRsvpDate(), event.getTitle(), event.getDate(), event.getTime(), event.getLocation());
    }

    public void deleteRsvp(int studentId, Long eventId){
        Rsvp rsvp = rsvpRepository.findByUser_studentIdAndEvent_eventId(studentId, eventId).orElse(null);
        if(rsvp == null){
            return;
        }

        eventService.removeAttendee(eventId, studentId);
        rsvpRepository.delete(rsvp);
    }

    public List<RsvpDTO> getUserRsvp(int studentId){
        List<Rsvp> userRsvp = rsvpRepository.findByUser_studentId(studentId);
        List<RsvpDTO> output = new ArrayList<>();

        for(Rsvp rs : userRsvp){
            output.add(new RsvpDTO(studentId, rs.getEvent().getEventId(), rs.getRsvpDate(), rs.getEvent().getTitle(), rs.getEvent().getDate(), rs.getEvent().getTime(), rs.getEvent().getLocation()));
        }

        return output;
    }









}
