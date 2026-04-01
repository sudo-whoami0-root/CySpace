package onetoone.Users;

    import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 
 * @author Vivek Bengre
 * 
 */ 

public interface UserRepository extends JpaRepository<User, Long> {
    User findById(int id);

    @Transactional
    void deleteById(int id);





    Optional<User> findByUsernameAndPassword(String username, String password);

    Optional<User> findByUsername(String username);


}
