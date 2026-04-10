package onetoone.Rsvp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RsvpDTO {
    private int studentId;
    private Long eventId;
    private String rsvpDate;
    private String eventName;
    private String eventDate;
    private String eventTime;
    private String eventLocation;
}