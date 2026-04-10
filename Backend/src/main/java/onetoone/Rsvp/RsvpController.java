package onetoone.Rsvp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class RsvpController {

    @Autowired
    private RsvpService rsvpService;

    @PostMapping("/rsvp/isu/{studentId}")
    public ResponseEntity<RsvpDTO> createIsuRsvp(@PathVariable int studentId,
                                                  @RequestBody Map<String, String> body) {
        RsvpDTO rsvp = rsvpService.createIsuRsvp(studentId, body);
        if (rsvp == null) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(rsvp);
    }

    @PostMapping("/rsvp/{studentId}/{eventId}")
    public ResponseEntity<RsvpDTO> createRsvp(@PathVariable int studentId, @PathVariable Long eventId){
        RsvpDTO rsvp = rsvpService.createRsvp(studentId, eventId);
        if(rsvp == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rsvp);
    }

    @DeleteMapping("/rsvp/{studentId}/{eventId}")
    public ResponseEntity<Void> deleteRsvp(@PathVariable int studentId, @PathVariable Long eventId){
        if(!rsvpService.deleteRsvp(studentId, eventId)){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/rsvp/user/{studentId}")
    public ResponseEntity<List<RsvpDTO>> getUserRsvpList(@PathVariable int studentId){
        List<RsvpDTO> userRsvpList = rsvpService.getUserRsvp(studentId);
        if(userRsvpList== null){
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(userRsvpList);
    }

    @GetMapping("/rsvp/event/{eventId}")
    public ResponseEntity<List<RsvpDTO>> getRsvpsForEvent(@PathVariable Long eventId){
        List<RsvpDTO> rsvpsForEvent = rsvpService.getRsvpsForEvent(eventId);
        if(rsvpsForEvent == null){
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(rsvpsForEvent);
    }

    @GetMapping("/rsvp/event/{eventId}/count")
    public ResponseEntity<Integer> getAttendingCount(@PathVariable Long eventId){
        int count = rsvpService.getAttendingCount(eventId);
        if(count < 0){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(count);
    }









}
