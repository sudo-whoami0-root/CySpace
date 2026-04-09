package onetoone.Rsvp;

import onetoone.Events.EventService;
import onetoone.Events.Events;
import onetoone.Events.EventsRepository;
import onetoone.Users.User;
import onetoone.Users.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public RsvpDTO createRsvp(int studentId, Long eventId){
        User user = userRepository.findById(studentId);
        Events event = eventsRepository.findByEventId(eventId);

        if(user == null || event == null){
            return null;
        }

        if(rsvpRepository.findByUser_studentIdAndEvent_eventId(studentId, eventId).isPresent()){
            return null;
        }

        Rsvp rsvp = new Rsvp();
        rsvp.setUser(user);
        rsvp.setEvent(event);
        rsvp.setRsvpDate(LocalDate.now().toString());
        rsvpRepository.save(rsvp);
        eventService.addAttendees(eventId, studentId);

        return new RsvpDTO(studentId, eventId, rsvp.getRsvpDate(), event.getTitle(), event.getDate(), event.getTime(), event.getLocation());
    }

    @Transactional
    public boolean deleteRsvp(int studentId, Long eventId){
        Rsvp rsvp = rsvpRepository.findByUser_studentIdAndEvent_eventId(studentId, eventId).orElse(null);
        if(rsvp == null){
            return false;
        }

        eventService.removeAttendee(eventId, studentId);
        rsvpRepository.delete(rsvp);
        return true;
    }

    public List<RsvpDTO> getUserRsvp(int studentId){
        List<Rsvp> userRsvp = rsvpRepository.findByUser_studentId(studentId);
        List<RsvpDTO> output = new ArrayList<>();

        for(Rsvp rs : userRsvp){
            output.add(new RsvpDTO(studentId, rs.getEvent().getEventId(), rs.getRsvpDate(), rs.getEvent().getTitle(), rs.getEvent().getDate(), rs.getEvent().getTime(), rs.getEvent().getLocation()));
        }

        return output;
    }

    public List<RsvpDTO> getRsvpsForEvent(Long eventId){
        List<Rsvp> rsvpsForEvent = rsvpRepository.findByEvent_eventId(eventId);
        List<RsvpDTO> rsvps = new ArrayList<>();

        for(Rsvp rsvp : rsvpsForEvent){
            rsvps.add(new RsvpDTO(rsvp.getUser().getId(), eventId, rsvp.getRsvpDate() ,rsvp.getEvent().getTitle(), rsvp.getEvent().getDate(), rsvp.getEvent().getTime(), rsvp.getEvent().getLocation()));
        }

        return rsvps;
    }

    public int getAttendingCount(Long eventId){
        Events event = eventsRepository.findByEventId(eventId);
        if(event == null){
            return -1;
        }

        return event.getAttendees().size();
    }







}
