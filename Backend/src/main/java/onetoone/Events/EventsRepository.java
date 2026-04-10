package onetoone.Events;
import jakarta.persistence.EnumType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface EventsRepository extends JpaRepository<Events, Long> {
    Events findByEventId(long id);

    List<Events> findByCategory(Category cat);
    List<Events> findByTitleContainingIgnoreCase(String title);

    List<Events> findByCreator(String username);
}
