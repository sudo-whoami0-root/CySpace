package onetoone.Chats;

import java.time.LocalDateTime;

public record ChatStatsBucketsDTO(
        String label,
        LocalDateTime start,
        LocalDateTime end,
        long total,
        long global,
        long event,
        long org,
        long uniqueSenders,
        long pinned
) {
}