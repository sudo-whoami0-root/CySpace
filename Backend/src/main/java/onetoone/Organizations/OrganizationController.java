package onetoone.Organizations;

import onetoone.Users.User;
import onetoone.Users.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/organizations")
public class OrganizationController {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;

    public OrganizationController(OrganizationRepository organizationRepository,
                                  UserRepository userRepository) {
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
    }


    @GetMapping
    public List<Organization> getAllOrganizations() {
        return organizationRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Organization> getOrganizationById(@PathVariable Long id) {
        Optional<Organization> orgOpt = organizationRepository.findById(id);

        if (orgOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(orgOpt.get());
    }

    @PostMapping
    public ResponseEntity<?> createOrganization(@RequestBody CreateOrganizationRequest request) {
        if (request == null || request.getName() == null || request.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Organization name is required");
        }

        if (request.getCreatorId() == null) {
            return ResponseEntity.badRequest().body("creatorId is required");
        }

        User creator = userRepository.findById(request.getCreatorId());
        if (creator == null) {
            return ResponseEntity.status(404).body("Creator user not found");
        }

        Organization org = new Organization();
        org.setName(request.getName().trim());
        org.setDescription(request.getDescription());
        org.setCreator(creator);

        // creator automatically joins as a member
        org.getMembers().add(creator);

        Organization saved = organizationRepository.save(org);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrganization(@PathVariable Long id,
                                                @RequestBody UpdateOrganizationRequest request) {
        Optional<Organization> orgOpt = organizationRepository.findById(id);

        if (orgOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Organization org = orgOpt.get();

        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            org.setName(request.getName().trim());
        }

        if (request.getDescription() != null) {
            org.setDescription(request.getDescription());
        }

        Organization saved = organizationRepository.save(org);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteOrganization(@PathVariable Long id) {
        Optional<Organization> orgOpt = organizationRepository.findById(id);

        if (orgOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Organization not found");
        }

        organizationRepository.delete(orgOpt.get());
        return ResponseEntity.ok("Organization deleted");
    }


    @PostMapping("/{id}/join")
    public ResponseEntity<String> joinOrganization(@PathVariable Long id,
                                                   @RequestParam int userId) {
        Optional<Organization> orgOpt = organizationRepository.findById(id);
        if (orgOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Organization not found");
        }

        User user = userRepository.findById(userId);
        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        Organization org = orgOpt.get();

        if (org.getMembers().contains(user)) {
            return ResponseEntity.badRequest().body("User is already a member");
        }

        org.getMembers().add(user);
        organizationRepository.save(org);

        return ResponseEntity.ok("User joined organization");
    }

    @DeleteMapping("/{id}/leave")
    public ResponseEntity<String> leaveOrganization(@PathVariable Long id,
                                                    @RequestParam int userId) {
        Optional<Organization> orgOpt = organizationRepository.findById(id);
        if (orgOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Organization not found");
        }

        User user = userRepository.findById(userId);
        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        Organization org = orgOpt.get();

        if (!org.getMembers().contains(user)) {
            return ResponseEntity.badRequest().body("User is not a member of this organization");
        }

        org.getMembers().remove(user);
        organizationRepository.save(org);

        return ResponseEntity.ok("User left organization");
    }

    // helper methods

    public static class CreateOrganizationRequest {
        private String name;
        private String description;
        private Integer creatorId;

        public CreateOrganizationRequest() {
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

        public Integer getCreatorId() {
            return creatorId;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public void setCreatorId(Integer creatorId) {
            this.creatorId = creatorId;
        }
    }

    public static class UpdateOrganizationRequest {
        private String name;
        private String description;

        public UpdateOrganizationRequest() {
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}