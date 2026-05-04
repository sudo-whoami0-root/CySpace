package onetoone.Users;

import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;
import onetoone.Organizations.Organization;
import onetoone.Rsvp.Rsvp;
import onetoone.Rsvp.RsvpRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.persistence.EntityManager;
import onetoone.Organizations.OrganizationRepository;
import onetoone.Email.DeleteTokenRepository;
import onetoone.Organizations.OrganizationRepository;
import onetoone.Profiles.UserProfile;
import onetoone.Profiles.UserProfileRepository;

/**
 *
 * @author Vivek Bengre
 *
 */

@RestController
public class UserController {

    @Autowired
    OrganizationRepository organizationRepository;


    @Autowired
    DeleteTokenRepository deleteTokenRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    UserProfileRepository userProfileRepository;

    @Autowired
    RsvpRepository rsvpRepository;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    @GetMapping(path = "/users")
    List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping(path = "/users/{id}")
    ResponseEntity<User> getUserById(@PathVariable int id) {
        User user = userRepository.findById(id);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }

    @PostMapping(path = "/users")
    String createUser(@RequestBody User user) {
        if (user == null) {
            return failure;
        }

        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return failure;
        }

        User savedUser = userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(savedUser);
        profile.setUsername(savedUser.getUsername());
        profile.setBio("");
        profile.setProfilePictureUrl(null);
        userProfileRepository.save(profile);

        return success;
    }

    //roundtrip1 update account - aariv patel
    @PutMapping("/users/{id}")
    ResponseEntity<User> updateUser(@PathVariable int id, @RequestBody User req){
        User user = userRepository.findById(id);
        if(user == null){
            return ResponseEntity.notFound().build();
        }
        if(req.getFirstName() != null) user.setFirstName(req.getFirstName());
        if(req.getLastName() != null) user.setLastName(req.getLastName());
        if(req.getUsername() != null) {
            user.setUsername(req.getUsername());
            userProfileRepository.findByUser_Id(id).ifPresent(profile -> {
                profile.setUsername(req.getUsername());
                userProfileRepository.save(profile);
            });
        }
        if(req.getEmail() != null) user.setEmail(req.getEmail());
        if(req.getPassword() != null) user.setPassword(req.getPassword());
        userRepository.save(user);
        return ResponseEntity.ok(userRepository.findById(id));
    }

    //Helper method to search for a user by email and password
    private Optional<User> findUser(String username, String password){
        return userRepository.findByUsernameAndPassword(username, password);
    }

    //Finds a users profile by username and password
    @GetMapping("/users/search")
    public ResponseEntity<User> getUserByUsernameAndPassword(
            @RequestParam String username,
            @RequestParam String password
    ) {
        return userRepository.findByUsernameAndPassword(username, password)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.<User>notFound().build());
    }

    //Deletes a users account by username and password - warren
    @Transactional
    @DeleteMapping("/users")
    public ResponseEntity<Void> deleteUser(@RequestParam String username, @RequestParam String password){
        Optional<User> optional = findUser(username, password);

        if(optional.isEmpty()){
            return ResponseEntity.notFound().build();
        }

        User user = optional.get();
        List<Organization> createdOrgs = organizationRepository.findByCreator(user);


        if(!createdOrgs.isEmpty()){
            organizationRepository.deleteAll(createdOrgs);
        }

        entityManager.createNativeQuery("DELETE FROM organization_members WHERE user_id = ?1")
                .setParameter(1, user.getId())
                .executeUpdate();
        entityManager.createNativeQuery("DELETE FROM event_attendees WHERE student_id = ?1")
                .setParameter(1, user.getId())
                .executeUpdate();
        entityManager.createNativeQuery("UPDATE chat_messages SET student_id = NULL WHERE student_id = ?1")
                .setParameter(1, user.getId())
                .executeUpdate();


        List<Rsvp> rsvp = rsvpRepository.findByUser_studentId(user.getId());
        rsvpRepository.deleteAll(rsvp);



        userRepository.delete(user);

        return ResponseEntity.noContent().build();
    }












//    /*
//    Methods to clear and repopulate database for testing
//     */
//    // Deletes all users from Database
//    @Transactional
//    @DeleteMapping("users/clear")
//    public ResponseEntity<String> clearUsersTable() {
//        organizationRepository.deleteAll();
//        deleteTokenRepository.deleteAll();
//        userRepository.deleteAll();
//
//        entityManager.createNativeQuery("ALTER TABLE user AUTO_INCREMENT = 1").executeUpdate();
//
//        return ResponseEntity.ok("User tables cleared, auto increment reset");
//    }
    // Clears tables and repopulates data base

//    @Transactional
//    @PostMapping("/users/repopulate")
//    public ResponseEntity<?> seedUsers() {
//        try {
//            organizationRepository.deleteAll();
//            deleteTokenRepository.deleteAll();
//            entityManager.createNativeQuery("DELETE FROM event_attendees").executeUpdate();
//            userRepository.deleteAll();
//
//            User u1 = new User();
//            u1.setFirstName("Warren");
//            u1.setLastName("Hund");
//            u1.setUsername("warhund");
//            u1.setEmail("whund@something.com");
//            u1.setPassword("warrensinsanelysecurepassword");
//
//            User u2 = new User();
//            u2.setFirstName("Christian");
//            u2.setLastName("Salazar");
//            u2.setUsername("jrando");
//            u2.setEmail("christiansalazar@something.com");
//            u2.setPassword("christianssinsanelysecurepassword");
//
//            User u3 = new User();
//            u3.setFirstName("Landon");
//            u3.setLastName("Weidner");
//            u3.setUsername("landonweidner");
//            u3.setEmail("landonWeidner@something.com");
//            u3.setPassword("landonsinsanelysecurepassword");
//
//            User u4 = new User();
//            u4.setFirstName("Aariv");
//            u4.setLastName("Patel");
//            u4.setUsername("aarpatel");
//            u4.setEmail("aarivpatel6741@something.com");
//            u4.setPassword("aarivsecuredpassword321");
//
//            User u5 = new User();
//            u5.setFirstName("John");
//            u5.setLastName("Doe");
//            u5.setUsername("jondoe1234");
//            u5.setEmail("jon@iastate.edu");
//            u5.setPassword("password");
//
//            User u6 = new User();
//            u6.setFirstName("Jane");
//            u6.setLastName("Doo");
//            u6.setUsername("janed1239");
//            u6.setEmail("janed@iastate.edu");
//            u6.setPassword("password2");
//
//            User u7 = new User();
//            u7.setFirstName("Cy");
//            u7.setLastName("Cardinal");
//            u7.setUsername("CySpace");
//            u7.setEmail("cySpace123@gmail.com");
//            u7.setPassword("cyspacePassword321");
//
//            userRepository.save(u1);
//            userRepository.save(u2);
//            userRepository.save(u3);
//            userRepository.save(u4);
//            userRepository.save(u5);
//            userRepository.save(u6);
//            userRepository.save(u7);
//
//            return ResponseEntity.ok("Users repopulated successfully");
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.status(500)
//                    .body("Repopulate failed: " + e.getClass().getSimpleName() + " - " + e.getMessage());
//        }
//    }
    // end of helper tools for db
}
