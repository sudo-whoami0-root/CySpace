package onetoone.Events;

import jakarta.persistence.*;
import onetoone.Users.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "events")
public class Events {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private long eventId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String date;

    @Column(nullable = false)
    private String time;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Visibility visibility;

    @ManyToOne
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @Column(nullable = false)
    private int attending;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Category category;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private Long organizationId;

    @ManyToMany
    @JoinTable(
            name = "event_attendees",
            joinColumns = @JoinColumn(name = "event_id"),
            inverseJoinColumns = @JoinColumn(name = "student_id")
    )
    private List<User> attendees = new ArrayList<>();

    public Events(String title, String description, String date, String location, Visibility visibility,
                  String time, User creator, int attending, Category category,
                  LocalDateTime createdAt, Long organizationId) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.location = location;
        this.visibility = visibility;
        this.creator = creator;
        this.attending = attending;
        this.time = time;
        this.category = category;
        this.createdAt = createdAt;
        this.organizationId = organizationId;
    }

    public Events(){}

    public long getEventId(){
        return eventId;
    }

    public void setEventId(long id){
        this.eventId = id;
    }

    public String getTitle(){
        return title;
    }

    public void setTitle(String name){
        this.title = name;
    }

    public String getDescription(){
        return description;
    }

    public void setDescription(String desc){
        this.description = desc;
    }

    public String getDate(){
        return date;
    }

    public void setDate(String date){
        this.date = date;
    }

    public String getLocation(){
        return location;
    }

    public void setLocation(String location){
        this.location = location;
    }

    public String getTime(){
        return time;
    }

    public void setTime(String time){
        this.time = time;
    }

    public Visibility getVisibility(){
        return visibility;
    }

    public void setVisibility(Visibility vis){
        this.visibility = vis;
    }

    public User getCreator(){
        return creator;
    }

    public void setCreator(User creator){
        this.creator = creator;
    }

    public int getAttending(){
        return attending;
    }

    public void setAttending(int attending){
        this.attending = attending;
    }

    public List<User> getAttendees(){
        return attendees;
    }

    public void setAttendees(List<User> attendees){
        this.attendees = attendees;
    }

    public Category getCategory(){
        return category;
    }

    public void setCategory(Category cat){
        this.category = cat;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }
}