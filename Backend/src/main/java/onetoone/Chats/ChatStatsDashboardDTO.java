package onetoone.Chats;

public record ChatStatsDashboardDTO(
        ChatStatsDTO today,
        ChatStatsDTO last12hours,
        ChatStatsDTO week
) {
}