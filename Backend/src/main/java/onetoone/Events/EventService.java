package onetoone.Events;

import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;
import onetoone.OrganizationMembers.OrganizationMemberRepository;
import onetoone.OrganizationMembers.OrganizationRole;
import onetoone.Organizations.Organization;
import onetoone.Organizations.OrganizationRepository;
import onetoone.Rsvp.RsvpRepository;
import onetoone.Users.User;
import onetoone.Users.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private OrganizationMemberRepository organizationMemberRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    EventsRepository eventsRepository;

    @Autowired
    private TrendingEventsRepository trendingEventsRepository;

    @Autowired
    private UserRepository userRepository;



    @Autowired
    private RsvpRepository rsvpRepository;

    @Autowired
    private EntityManager entityManager;

    //lists all events in repo
    public List<Events> getAllEvents(){
        return eventsRepository.findAll();
    }

    //lists event by respective id in db
    public Events getEventByID(long id){
        return eventsRepository.findByEventId(id);
    }

    //creates event (post)
    public Events createEvent(Events ev, int studentId){
        User creator = userRepository.findById(studentId);
        if (creator == null) {
            return null;
        }

        ev.setCreator(creator);

        if (ev.getOrganizationId() != null) {
            Organization organization = organizationRepository.findById(ev.getOrganizationId()).orElse(null);

            if (organization == null) {
                return null;
            }

            boolean isAdmin = "ADMIN".equalsIgnoreCase(creator.getRole());

            boolean canCreateForOrganization = organizationMemberRepository
                    .findByOrganizationAndUser(organization, creator)
                    .map(member ->
                            member.getRole() == OrganizationRole.ORGANIZER ||
                                    member.getRole() == OrganizationRole.STAFF
                    )
                    .orElse(false);

            if (!isAdmin && !canCreateForOrganization) {
                return null;
            }
        }

        if (ev.getCreatedAt() == null) {
            ev.setCreatedAt(LocalDateTime.now());
        }

        if (ev.getAttendees() == null) {
            ev.setAttendees(new java.util.ArrayList<>());
        }

        Events saved = eventsRepository.save(ev);
        upsertTrendingEvent(saved);
        broadcastTrendingEvents();
        return saved;
    }

    //update event (PATCH)
//update event (PATCH)
    public Events updateEvent(long id, Events req, int requesterId) {
        Events event = eventsRepository.findByEventId(id);

        if (event == null || req == null) {
            return null;
        }

        User requester = userRepository.findById(requesterId);
        if (requester == null) {
            return null;
        }

        if (!canManageEvent(event, requester)) {
            return null;
        }

        if (req.getTitle() != null) event.setTitle(req.getTitle());
        if (req.getDescription() != null) event.setDescription(req.getDescription());
        if (req.getDate() != null) event.setDate(req.getDate());
        if (req.getTime() != null) event.setTime(req.getTime());
        if (req.getLocation() != null) event.setLocation(req.getLocation());
        if (req.getVisibility() != null) event.setVisibility(req.getVisibility());
        if (req.getCategory() != null) event.setCategory(req.getCategory());

        Events updated = eventsRepository.save(event);
        upsertTrendingEvent(updated);
        broadcastTrendingEvents();
        return updated;
    }
    //delete event (del)
    @Transactional
    public String deleteEvent(long id, int requesterId) {
        Events event = eventsRepository.findByEventId(id);
        if (event == null) {
            return "This event does not exist, try another ID";
        }

        User requester = userRepository.findById(requesterId);
        if (requester == null) {
            return "User does not exist, try again";
        }

        if (!canManageEvent(event, requester)) {
            return "You do not have permission to delete this event";
        }

        trendingEventsRepository.deleteByEvent_EventId(id);
        rsvpRepository.deleteByEvent_eventId(id);
        entityManager.createNativeQuery("DELETE FROM event_attendees WHERE event_id = ?1")
                .setParameter(1, event.getEventId())
                .executeUpdate();

        eventsRepository.delete(event);

        broadcastTrendingEvents();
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
    @Transactional
    public String addAttendees(long eventId, int userId) {
        Events event = eventsRepository.findByEventId(eventId);
        if (event == null) {
            return "Event does not exist, try another event";
        }

        User user = userRepository.findById(userId);
        if (user == null) {
            return "User does not exist, try again";
        }

        if (event.getAttendees().contains(user)) {
            return "User already exists";
        }

        event.getAttendees().add(user);
        event.setAttending(event.getAttending() + 1);
        eventsRepository.save(event);
        upsertTrendingEvent(event);
        broadcastTrendingEvents();
        return "Success, user was added to event: " + user.getFirstName();
    }

    //removes attendee
    @Transactional
    public String removeAttendee(long eventId, int userId) {
        Events event = eventsRepository.findByEventId(eventId);
        if (event == null) {
            return "Event does not exist, try another event";
        }

        User user = userRepository.findById(userId);
        if (user == null) {
            return "User does not exist, try again";
        }

        if (!event.getAttendees().contains(user)) {
            return "This user is not in the event";
        }

        event.getAttendees().remove(user);
        event.setAttending(Math.max(0, event.getAttending() - 1));
        eventsRepository.save(event);
        upsertTrendingEvent(event);
        broadcastTrendingEvents();
        return "attendee successfully removed";
    }
    public List<TrendingEvents> getTrendingEvents() {
        return trendingEventsRepository.findTop10ByOrderByTrendScoreDesc();
    }

    private int getOrganizationMemberCount(Long organizationId) {
        if (organizationId == null) {
            return 1;
        }

        return organizationRepository.findById(organizationId)
                .map(org -> Math.max(org.getMembers().size(), 1))
                .orElse(1);
    }

    private double calculateTrendScore(Events event, int orgMemberCount) {
        LocalDateTime createdAt = event.getCreatedAt();

        if (createdAt == null) {
            return event.getAttending();
        }

        double secondsSinceCreated = Math.max(
                Duration.between(createdAt, LocalDateTime.now()).getSeconds(),
                10.0
        );

        return ((event.getAttending() * 5.0)
                + (event.getAttending() / (double) Math.max(orgMemberCount, 1)) * 20.0)
                / secondsSinceCreated;
    }

    public void broadcastTrendingEvents() {
        try {
            messagingTemplate.convertAndSend("/topic/trending-events", getTrendingEvents());
        } catch (Exception e) {
            System.out.println("Failed to broadcast trending events: " + e.getMessage());
        }
    }

    private void upsertTrendingEvent(Events event) {
        int orgMemberCount = getOrganizationMemberCount(event.getOrganizationId());
        double score = calculateTrendScore(event, orgMemberCount);

        TrendingEvents trending = trendingEventsRepository
                .findByEvent_EventId(event.getEventId())
                .orElse(new TrendingEvents());

        trending.setEvent(event);
        trending.setTrendScore(score);
        trending.setOrganizationMemberCount(orgMemberCount);
        trending.setLastCalculatedAt(LocalDateTime.now());

        trendingEventsRepository.save(trending);
    }

    public void rebuildTrendingEventsTable() {
        List<Events> allEvents = eventsRepository.findAll();

        trendingEventsRepository.deleteAll();

        for (Events event : allEvents) {
            upsertTrendingEvent(event);
        }
    }


    private boolean canManageEvent(Events event, User requester) {
        if (event == null || requester == null) {
            return false;
        }

        if ("ADMIN".equalsIgnoreCase(requester.getRole())) {
            return true;
        }

        if (event.getOrganizationId() == null) {
            return event.getCreator() != null &&
                    event.getCreator().getId() == requester.getId();
        }

        Organization organization = organizationRepository.findById(event.getOrganizationId()).orElse(null);

        if (organization == null) {
            return false;
        }

        return organizationMemberRepository
                .findByOrganizationAndUser(organization, requester)
                .map(member ->
                        member.getRole() == OrganizationRole.ORGANIZER ||
                                member.getRole() == OrganizationRole.STAFF
                )
                .orElse(false);
    }

}