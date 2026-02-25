package onetoone.Users;
import onetoone.Email.DeleteToken;
import onetoone.Email.DeleteTokenRepository;
import onetoone.Email.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.Optional;














@RestController
public class DeleteConfirmationController {

    private final UserRepository userRepository;
    private final DeleteTokenRepository deleteTokenRepository;
    private final EmailService emailService;

    // Controller for confirming delete request from email
    public DeleteConfirmationController(UserRepository userRepository, DeleteTokenRepository deleteTokenRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.deleteTokenRepository = deleteTokenRepository;
        this.emailService = emailService;
    }


    @PostMapping("/users/delete/request")
    public ResponseEntity<String> requestDelete(@RequestParam String username) {
        deleteTokenRepository.deleteByExpireSysoTime(System.currentTimeMillis()); // Deletes Expired Tokens from Data Base



        Optional<User> optUser = userRepository.findByUsername(username); // find user by username

        // check if user exists
        if (optUser.isEmpty()) {
            return ResponseEntity.status(404).body("User not found");
        }
        User user = optUser.get();
        String token = generate6DigitUniqueToken();
        // sets the expiration time for token in minutes
        int expirationTimeMinutes = 15;
        long expiresAtMs = System.currentTimeMillis() + (expirationTimeMinutes * 60L * 1000L);

        //Remove any tokens the user may have so only newest tokens
        deleteTokenRepository.deleteByUserId(user.getId());

        // save the new token to Data Base
        deleteTokenRepository.save(new DeleteToken(user.getId(), token, expiresAtMs));

        // send confirmation email
        emailService.sendEmail(
                user.getEmail(),
                "Confirm account deletion",
                "Your confirmation code is: " + token + "\n\n"
                        + "This code will expire in " + expirationTimeMinutes + " minutes"
        );
        return  ResponseEntity.ok("Confirmation email sent");
    }
    // User submits token to then delete account

    @PostMapping("/users/delete/confirm")
    public ResponseEntity<String> confirmDelete(@RequestParam String token){
        // check if token exists in Data Base

        Optional<DeleteToken> tokenOpt = deleteTokenRepository.findByToken(token);
               if(tokenOpt.isEmpty())
               {
                   return ResponseEntity.status(400).body("Invalid Token");
               }
               DeleteToken dt = tokenOpt.get();  // Create the token object
        if(System.currentTimeMillis() > dt.getTimeExpiration())
        {
            deleteTokenRepository.delete(dt); // Clear expired token
            return ResponseEntity.status(401).body("Token has expired");

        }

        //Find the user associated to the token

        Optional<User> userOpt = Optional.ofNullable(userRepository.findById(dt.getUserId()));
        // check if user exists
        if(userOpt.isEmpty())
        {
            deleteTokenRepository.delete(dt); // clear token
            return ResponseEntity.status(404).body("User not found");
        }

        userRepository.delete(userOpt.get()); // delete user

        deleteTokenRepository.delete(dt); // delete token

        return ResponseEntity.ok("User Deleted");



    }

    /*
        Helper methods for deleting by email request
         */
    // Generates a 6 digit string token, Creates a new token if a token is not unique, if it takes more than 10 attempts then throw an error
    private String generate6DigitUniqueToken() {
        String token;
        int attempts = 0;
        do {
            token = generate6DigitToken();
            attempts++;

            if (attempts > 10) {
                throw new RuntimeException("Could not generate a unique token, Took more than 10 attempts");
            }

        } while (deleteTokenRepository.existsByToken(token));
        return token;
    }

    private static String generate6DigitToken() {
int code = 100000 + new SecureRandom().nextInt(900000);
return String.valueOf(code);
    }

}
// End of Helper Methods







