package onetoone.Chats;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatMessageRepository extends JpaRepository<chatMessage, Long> {
    List<chatMessage> findByRoomTypeAndRoomIdOrderByTimeStampAsc(RoomType roomType, Long roomId);
    List<chatMessage> findByRoomTypeAndRoomIdAndIsPinnedTrue(RoomType roomType, Long roomId);

}
