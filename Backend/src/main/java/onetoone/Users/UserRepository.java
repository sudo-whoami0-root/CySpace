package onetoone.Users;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 
 * @author Vivek Bengre
 * 
 */ 

public interface UserRepository extends JpaRepository<User, Integer> {
    User findByStudentId(int id);

    @Transactional
    void deleteByStudentId(int id);


    Optional<User> findByUsernameAndPassword(String username, String password);


}
