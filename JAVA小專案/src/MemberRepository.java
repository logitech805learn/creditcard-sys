package training.web;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;  // 因應member撈取credit_card的資料及交易資料 所需載入的
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long>{
    Optional<Member> findByEmail(String email);
    Optional<Member> findByName(String name);
    Optional<Member> findByIdTw(String idTw);
    
    
    boolean existsByEmail(String email);  //SELECT COUNT(*) 的意思
    boolean existsByName(String name);
    boolean existsByIdTw(String idTw);

    }