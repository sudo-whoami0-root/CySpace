package onetoone.Events;

public class TrendingEvents {
    private long eventId;
    private String title;
    private String description;
    private String date;
    private String time;
    private String location;
    private String creatorUsername;
    private int attending;
    private Category category;
    private double trendScore;
    private int organizationMemberCount;

    public TrendingEvents(Events event, double trendScore, int organizationMemberCount) {
        this.eventId = event.getEventId();
        this.title = event.getTitle();
        this.description = event.getDescription();
        this.date = event.getDate();
        this.time = event.getTime();
        this.location = event.getLocation();
        this.creatorUsername = event.getCreator() != null ? event.getCreator().getUsername() : null;
        this.attending = event.getAttending();
        this.category = event.getCategory();
        this.trendScore = Math.round(trendScore * 100.0) / 100.0;
        this.organizationMemberCount = organizationMemberCount;
    }

    public long getEventId() { return eventId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getLocation() { return location; }
    public String getCreatorUsername() { return creatorUsername; }
    public int getAttending() { return attending; }
    public Category getCategory() { return category; }
    public double getTrendScore() { return trendScore; }
    public int getOrganizationMemberCount() { return organizationMemberCount; }
}