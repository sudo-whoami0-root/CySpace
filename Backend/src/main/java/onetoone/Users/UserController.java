package onetoone.Users;

import java.util.List;
import java.util.Optional;

import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


/**
 * 
 * @author Vivek Bengre
 * 
 */ 

@RestController
public class UserController {

    @Autowired
    UserRepository userRepository;


    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    @GetMapping(path = "/users")
    List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping(path = "/users/{id}")
    User getUserById(@PathVariable int id) {
        return userRepository.findById(id);
    }

    @PostMapping(path = "/users")
    String createUser(@RequestBody User user) {
        if (user == null)
            return failure;
        userRepository.save(user);
        return success;
    }

    //roundtrip1 update account - aariv patel
    @PutMapping("/users/{id}")
    User updateUser(@PathVariable int id, @RequestBody User req){
        User user = userRepository.findById(id);
        if(user == null){
            return null;
        }
        //resets the id back to its original
        req.setId(id);
        userRepository.save(req);
        return userRepository.findById(id);
    }


    //Helper method to search for a user by email and password
    private Optional<User> findUser(String username, String password){
        return userRepository.findByUsernameAndPassword(username,password);
    }

// Finds a users profile by email and password
    @GetMapping("/users/search")
    public ResponseEntity<User> getUserByUsernameAndPassword(
            @RequestParam String username,
            @RequestParam String password
    ) {
        return findUser(username,password)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.<User>notFound().build());
    }

    // Deletes a users account by email and password

    @DeleteMapping("/users")
    public ResponseEntity<Void> deleteUser(@RequestParam String username, @RequestParam String password){
      Optional<User> optional = findUser(username,password);

      if(optional.isEmpty()){
          return ResponseEntity.notFound().build();
      }
      User user = optional.get();
      userRepository.delete(user);

      return ResponseEntity.noContent().build();
    }

}
