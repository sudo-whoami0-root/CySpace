package onetoone.Rsvp;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import onetoone.Events.Events;
import onetoone.Users.User;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "rsvps", uniqueConstraints = {@UniqueConstraint(columnNames = {"event_id", "student_id"})})
public class Rsvp {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long rsvpId;

    @JoinColumn(name = "student_id")
    @ManyToOne
    private User user;

    @JoinColumn(name = "event_id")
    @ManyToOne
    private Events event;

    @Column(nullable = false)
    private String rsvpDate;

}
