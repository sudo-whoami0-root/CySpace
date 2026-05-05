package onetoone.Chats;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public interface ChatMessageRepository extends JpaRepository<chatMessage, Long> {
    List<chatMessage> findByRoomTypeAndRoomIdOrderByTimeStampAsc(RoomType roomType, Long roomId);
    List<chatMessage> findByRoomTypeAndRoomIdAndIsPinnedTrue(RoomType roomType, Long roomId);

    List<chatMessage> findByTimeStampBetweenOrderByTimeStampAsc(LocalDateTime start, LocalDateTime end);

    long countByTimeStampBetween(LocalDateTime start, LocalDateTime end);

    long countByRoomTypeAndTimeStampBetween(RoomType roomType, LocalDateTime start, LocalDateTime end);
}
