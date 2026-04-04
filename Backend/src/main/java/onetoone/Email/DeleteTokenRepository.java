package onetoone.Email;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import onetoone.Users.User;

public interface DeleteTokenRepository extends JpaRepository<DeleteToken, Long> {

    // Find a token row by the token string
    Optional<DeleteToken> findByToken(String token);

    // Delete any old tokens for a user
    @Transactional
    void deleteByUser(onetoone.Users.User user);

    // Used by generate6DigitUniqueToken()
    boolean existsByToken(String token);

    // Deletes expired tokens after time has elasped in sysytem time in ms
    @Transactional
    void deleteByExpireSysoTimeLessThan(Long timeMs);
}
