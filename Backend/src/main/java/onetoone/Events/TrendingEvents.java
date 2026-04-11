package onetoone.Events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import onetoone.Users.User;

import java.time.LocalDateTime;

@Entity
@Table(name = "trending_events")
public class TrendingEvents {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "event_id", nullable = false, unique = true)
    @JsonIgnoreProperties({"attendees"})
    private Events event;

    @Column(nullable = false)
    private double trendScore;

    @Column(nullable = false)
    private int organizationMemberCount;

    @Column(nullable = false)
    private LocalDateTime lastCalculatedAt;

    public TrendingEvents() {
    }

    public TrendingEvents(Events event, double trendScore, int organizationMemberCount, LocalDateTime lastCalculatedAt) {
        this.event = event;
        this.trendScore = trendScore;
        this.organizationMemberCount = organizationMemberCount;
        this.lastCalculatedAt = lastCalculatedAt;
    }

    public Long getId() {
        return id;
    }

    public Events getEvent() {
        return event;
    }

    public double getTrendScore() {
        return trendScore;
    }

    public int getOrganizationMemberCount() {
        return organizationMemberCount;
    }

    public LocalDateTime getLastCalculatedAt() {
        return lastCalculatedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setEvent(Events event) {
        this.event = event;
    }

    public void setTrendScore(double trendScore) {
        this.trendScore = trendScore;
    }

    public void setOrganizationMemberCount(int organizationMemberCount) {
        this.organizationMemberCount = organizationMemberCount;
    }

    public void setLastCalculatedAt(LocalDateTime lastCalculatedAt) {
        this.lastCalculatedAt = lastCalculatedAt;
    }

    public long getEventId() {
        return event != null ? event.getEventId() : 0;
    }

    public String getTitle() {
        return event != null ? event.getTitle() : null;
    }

    public String getDescription() {
        return event != null ? event.getDescription() : null;
    }

    public String getDate() {
        return event != null ? event.getDate() : null;
    }

    public String getTime() {
        return event != null ? event.getTime() : null;
    }

    public String getLocation() {
        return event != null ? event.getLocation() : null;
    }

    public User getCreator() {
        return event != null ? event.getCreator() : null;
    }

    public int getAttending() {
        return event != null ? event.getAttending() : 0;
    }

    public Category getCategory() {
        return event != null ? event.getCategory() : null;
    }
}