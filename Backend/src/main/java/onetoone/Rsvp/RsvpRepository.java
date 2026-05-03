package onetoone.Rsvp;

import org.springframework.transaction.annotation.Transactional;
import onetoone.Users.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RsvpRepository extends JpaRepository<Rsvp, Long> {
    List<Rsvp> findByUser_studentId(int studentId);
    List<Rsvp> findByEvent_eventId(Long eventId);
    Optional<Rsvp> findByUser_studentIdAndEvent_eventId(int studentId, Long eventId);
    @Transactional
    void deleteByUser_studentIdAndEvent_eventId(int studentId, Long eventId);

    @Transactional
    void deleteByEvent_eventId(Long eventId);

}
