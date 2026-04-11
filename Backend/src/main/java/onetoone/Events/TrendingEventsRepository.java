package onetoone.Events;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrendingEventsRepository extends JpaRepository<TrendingEvents, Long> {
    Optional<TrendingEvents> findByEvent_EventId(long eventId);
    List<TrendingEvents> findTop10ByOrderByTrendScoreDesc();
    void deleteByEvent_EventId(long eventId);
}