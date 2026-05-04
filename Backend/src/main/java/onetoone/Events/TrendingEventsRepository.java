package onetoone.Events;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface TrendingEventsRepository extends JpaRepository<TrendingEvents, Long> {
    Optional<TrendingEvents> findByEvent_EventId(long eventId);
    List<TrendingEvents> findTop10ByOrderByTrendScoreDesc();
    @Transactional
    void deleteByEvent_EventId(long eventId);
}