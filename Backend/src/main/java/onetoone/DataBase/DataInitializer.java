//package onetoone.DataBase;
//
//import onetoone.Events.Category;
//import onetoone.Events.Events;
//import onetoone.Events.EventsRepository;
//import onetoone.Events.Visibility;
//import onetoone.Organizations.Organization;
//import onetoone.Organizations.OrganizationRepository;
//import onetoone.Users.User;
//import onetoone.Users.UserRepository;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.List;
//
//@Configuration
//public class DataInitializer {
//
//    @Bean
//    CommandLineRunner seedData(
//            UserRepository userRepository,
//            OrganizationRepository organizationRepository,
//            EventsRepository eventsRepository
//    ) {
//        return args -> {
//
//            eventsRepository.deleteAll();
//
//
//            User user9 = userRepository.findById(9);
//            User user18 = userRepository.findById(18);
//            User user20 = userRepository.findById(20);
//            User user21 = userRepository.findById(21);
//            User user22 = userRepository.findById(22);
//
//            Organization org16 = organizationRepository.findById(16L).orElse(null);
//
//
//            if (user9 == null || user18 == null || org16 == null) {
//                System.out.println("Skipping event seed: required users/org not found.");
//                return;
//            }
//
//            Events event1 = new Events();
//            event1.setTitle("Trending Test Event");
//            event1.setDescription("Testing trending logic");
//            event1.setDate("2026-04-10");
//            event1.setTime("18:00");
//            event1.setLocation("Room 101");
//            event1.setVisibility(Visibility.PUBLIC);
//            event1.setCreator("arrpatel");
//            event1.setCategory(Category.SOCIAL);
//            event1.setCreatedAt(LocalDateTime.now().minusSeconds(20));
//            event1.setOrganizationId(16L);
//
//            List<User> attendees1 = new ArrayList<>();
//            attendees1.add(user9);
//            attendees1.add(user18);
//            event1.setAttendees(attendees1);
//            event1.setAttending(attendees1.size());
//
//            Events event2 = new Events();
//            event2.setTitle("Older Test Event");
//            event2.setDescription("Comparison event");
//            event2.setDate("2026-04-11");
//            event2.setTime("19:00");
//            event2.setLocation("Room 102");
//            event2.setVisibility(Visibility.PUBLIC);
//            event2.setCreator("jrando");
//            event2.setCategory(Category.SOCIAL);
//            event2.setCreatedAt(LocalDateTime.now().minusMinutes(3));
//            event2.setOrganizationId(16L);
//
//            List<User> attendees2 = new ArrayList<>();
//            attendees2.add(user9);
//            event2.setAttendees(attendees2);
//            event2.setAttending(attendees2.size());
//
//
//            Events event3 = new Events();
//            event3.setTitle("Academic Meetup");
//            event3.setDescription("Study session");
//            event3.setDate("2026-04-12");
//            event3.setTime("17:30");
//            event3.setLocation("Library");
//            event3.setVisibility(Visibility.PUBLIC);
//            event3.setCreator("arrpatel");
//            event3.setCategory(Category.ACADEMIC);
//            event3.setCreatedAt(LocalDateTime.now().minusSeconds(45));
//            event3.setOrganizationId(16L);
//
//            List<User> attendees3 = new ArrayList<>();
//            attendees3.add(user18);
//            if (user20 != null) attendees3.add(user20);
//            event3.setAttendees(attendees3);
//            event3.setAttending(attendees3.size());
//
//            eventsRepository.save(event1);
//            eventsRepository.save(event2);
//            eventsRepository.save(event3);
//
//            System.out.println("Seeded baseline events for trending tests.");
//        };
//    }
//}