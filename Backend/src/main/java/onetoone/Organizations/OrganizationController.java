package onetoone.Organizations;

import jakarta.transaction.Transactional;
import onetoone.OrganizationMembers.OrganizationMember;
import onetoone.OrganizationMembers.OrganizationMemberRepository;
import onetoone.OrganizationMembers.OrganizationRole;
import onetoone.Users.User;
import onetoone.Users.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/organizations")
public class OrganizationController {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final OrganizationMemberRepository organizationMemberRepository;

    public OrganizationController(OrganizationRepository organizationRepository,
                                  UserRepository userRepository,
                                  OrganizationMemberRepository organizationMemberRepository) {
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.organizationMemberRepository = organizationMemberRepository;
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

        // Creator automatically joins as a normal organization member.
        org.getMembers().add(creator);

        Organization saved = organizationRepository.save(org);

        // Creator automatically becomes the ORGANIZER of this organization.
        OrganizationMember organizerRole = new OrganizationMember(
                saved,
                creator,
                OrganizationRole.ORGANIZER
        );

        organizationMemberRepository.save(organizerRole);

        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrganization(@PathVariable Long id,
                                                @RequestParam int requesterId,
                                                @RequestBody UpdateOrganizationRequest request) {
        Optional<Organization> orgOpt = organizationRepository.findById(id);

        if (orgOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User requester = userRepository.findById(requesterId);
        if (requester == null) {
            return ResponseEntity.status(404).body("Requester user not found");
        }

        Organization org = orgOpt.get();

        if (!isOrganizerOrAdmin(org, requester)) {
            return ResponseEntity.status(403).body("Only an organizer or admin can update this organization");
        }

        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            org.setName(request.getName().trim());
        }

        if (request.getDescription() != null) {
            org.setDescription(request.getDescription());
        }

        Organization saved = organizationRepository.save(org);
        return ResponseEntity.ok(saved);
    }


    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteOrganization(@PathVariable Long id,
                                                     @RequestParam int requesterId) {
        Optional<Organization> orgOpt = organizationRepository.findById(id);

        if (orgOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Organization not found");
        }

        User requester = userRepository.findById(requesterId);
        if (requester == null) {
            return ResponseEntity.status(404).body("Requester user not found");
        }

        Organization org = orgOpt.get();

        if (!isOrganizerOrAdmin(org, requester)) {
            return ResponseEntity.status(403).body("Only an organizer or admin can delete this organization");
        }

        organizationMemberRepository.deleteByOrganization(org);

        org.getMembers().clear();
        organizationRepository.save(org);

        organizationRepository.delete(org);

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

        OrganizationMember memberRole = new OrganizationMember(
                org,
                user,
                OrganizationRole.MEMBER
        );

        organizationMemberRepository.save(memberRole);

        return ResponseEntity.ok("User joined organization");
    }

    @Transactional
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

        if (hasOrganizationRole(org, user, OrganizationRole.ORGANIZER)) {
            return ResponseEntity.badRequest().body("Organizer cannot leave without transferring ownership first");
        }

        org.getMembers().remove(user);
        organizationRepository.save(org);

        organizationMemberRepository.deleteByOrganizationAndUser(org, user);

        return ResponseEntity.ok("User left organization");
    }

    @PostMapping("/{id}/staff")
    public ResponseEntity<String> addStaff(@PathVariable Long id,
                                           @RequestParam int requesterId,
                                           @RequestParam int staffUserId) {
        Optional<Organization> orgOpt = organizationRepository.findById(id);
        if (orgOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Organization not found");
        }

        User requester = userRepository.findById(requesterId);
        if (requester == null) {
            return ResponseEntity.status(404).body("Requester user not found");
        }

        User staffUser = userRepository.findById(staffUserId);
        if (staffUser == null) {
            return ResponseEntity.status(404).body("Staff user not found");
        }

        Organization org = orgOpt.get();

        if (!isOrganizerOrAdmin(org, requester)) {
            return ResponseEntity.status(403).body("Only an organizer or admin can add staff");
        }

        org.getMembers().add(staffUser);
        organizationRepository.save(org);

        Optional<OrganizationMember> existingRole =
                organizationMemberRepository.findByOrganizationAndUser(org, staffUser);

        if (existingRole.isPresent()) {
            OrganizationMember member = existingRole.get();

            if (member.getRole() == OrganizationRole.ORGANIZER) {
                return ResponseEntity.badRequest().body("Organizer role cannot be changed to staff here");
            }

            member.setRole(OrganizationRole.STAFF);
            organizationMemberRepository.save(member);
        } else {
            OrganizationMember staffRole = new OrganizationMember(
                    org,
                    staffUser,
                    OrganizationRole.STAFF
            );

            organizationMemberRepository.save(staffRole);
        }

        return ResponseEntity.ok("Staff added successfully");
    }

    @DeleteMapping("/{id}/staff/{staffUserId}")
    public ResponseEntity<String> removeStaff(@PathVariable Long id,
                                              @PathVariable int staffUserId,
                                              @RequestParam int requesterId) {
        Optional<Organization> orgOpt = organizationRepository.findById(id);
        if (orgOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Organization not found");
        }

        User requester = userRepository.findById(requesterId);
        if (requester == null) {
            return ResponseEntity.status(404).body("Requester user not found");
        }

        User staffUser = userRepository.findById(staffUserId);
        if (staffUser == null) {
            return ResponseEntity.status(404).body("Staff user not found");
        }

        Organization org = orgOpt.get();

        if (!isOrganizerOrAdmin(org, requester)) {
            return ResponseEntity.status(403).body("Only an organizer or admin can remove staff");
        }

        Optional<OrganizationMember> existingRole =
                organizationMemberRepository.findByOrganizationAndUser(org, staffUser);

        if (existingRole.isEmpty() || existingRole.get().getRole() != OrganizationRole.STAFF) {
            return ResponseEntity.badRequest().body("This user is not staff of this organization");
        }

        OrganizationMember member = existingRole.get();
        member.setRole(OrganizationRole.MEMBER);
        organizationMemberRepository.save(member);

        return ResponseEntity.ok("Staff removed successfully");
    }

    @GetMapping("/{id}/roles")
    public ResponseEntity<?> getOrganizationRoles(@PathVariable Long id) {
        Optional<Organization> orgOpt = organizationRepository.findById(id);

        if (orgOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Organization not found");
        }

        return ResponseEntity.ok(
                organizationMemberRepository.findByOrganization(orgOpt.get())
        );
    }

    private boolean isAdmin(User user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    private boolean hasOrganizationRole(Organization organization, User user, OrganizationRole role) {
        return organizationMemberRepository.findByOrganizationAndUser(organization, user)
                .map(member -> member.getRole() == role)
                .orElse(false);
    }

    private boolean isOrganizerOrAdmin(Organization organization, User user) {
        return isAdmin(user) || hasOrganizationRole(organization, user, OrganizationRole.ORGANIZER);
    }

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