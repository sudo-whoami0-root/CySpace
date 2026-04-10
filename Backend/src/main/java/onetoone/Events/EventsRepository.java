package onetoone.Events;

import onetoone.Users.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventsRepository extends JpaRepository<Events, Long> {
    Events findByEventId(long id);
    List<Events> findByCategory(Category cat);
    List<Events> findByTitleContainingIgnoreCase(String title);
    List<Events> findByCreator(User creator);
    Events findByTitleAndDate(String title, String date);
}