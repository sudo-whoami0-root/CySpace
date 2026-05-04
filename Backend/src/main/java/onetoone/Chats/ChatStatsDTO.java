package onetoone.Chats;

import java.time.LocalDateTime;
import java.util.List;

public record ChatStatsDTO(
        String range,
        LocalDateTime start,
        LocalDateTime end,
        long total,
        long global,
        long event,
        long org,
        long uniqueSenders,
        long pinned,
        List<ChatStatsBucketsDTO> buckets
) {
}