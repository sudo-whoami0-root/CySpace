package onetoone.Chats;

import java.time.LocalDateTime;
import java.util.List;

public record UserChatStatsDTO(
        int userId,
        String range,
        LocalDateTime start,
        LocalDateTime end,
        long total,
        long global,
        long event,
        long org,
        long pinned,
        List<UserChatStatsBucketDTO> buckets
) {
}
