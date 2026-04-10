package onetoone.Profiles;

import onetoone.Users.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;




@RestController
public class UserProfileController {


    @Autowired
    private UserProfileService userProfileService;

    @GetMapping("/profiles")
    public ResponseEntity<List<Map<String, Object>>> getAllProfiles(
            @RequestParam(required = false) Integer viewerUserId
    ) {
        return ResponseEntity.ok(userProfileService.getAllProfiles(viewerUserId));
    }

    @GetMapping("/profiles/{userId}")
    public ResponseEntity<?> getProfileByUserId(
            @PathVariable int userId,
            @RequestParam(required = false) Integer viewerUserId
    ) {
        Map<String, Object> profile = userProfileService.getProfileByUserId(userId, viewerUserId);
        if (profile == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/profiles/{userId}")
    public ResponseEntity<?> createProfileIfMissing(@PathVariable int userId) {
        try {
            UserProfile profile = userProfileService.createProfileIfMissing(userId);
            if (profile == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/profiles/{userId}")
    public ResponseEntity<?> updateProfile(
            @PathVariable int userId,
            @RequestBody Map<String, Object> updates
    ) {
        try {
            Map<String, Object> updatedProfile = userProfileService.updateProfile(userId, updates);
            if (updatedProfile == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(updatedProfile);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}