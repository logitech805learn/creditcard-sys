package training.web;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface CreditCardRepository extends JpaRepository<CreditCard, Long>{
    Optional<CreditCard> findByCardNumber(String cardNumber);  //用 UNIQUE INDEX (card_number)
    /*Optional型別，代表可能找到，也可能沒找到*/
    List<CreditCard> findByMemberId(Long memberId);
    boolean existsByCardNumber(String cardNumber);
    }