package training.web;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional; // 要問


@Repository
public interface UserRepository extends JpaRepository<User, Long>{
    Optional<User> findByUserRealname(String userRealname);
    Optional<User> findByUserEmail(String useremail);

    boolean existsByUserRealname(String userRealname);
    boolean existsByUserEmail(String useremail);
}
