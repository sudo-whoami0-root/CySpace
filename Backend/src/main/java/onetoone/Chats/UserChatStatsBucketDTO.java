package onetoone.Chats;

import java.time.LocalDateTime;

public record UserChatStatsBucketDTO(
        String label,
        LocalDateTime start,
        LocalDateTime end,
        long total,
        long global,
        long event,
        long org,
        long pinned
) {
}