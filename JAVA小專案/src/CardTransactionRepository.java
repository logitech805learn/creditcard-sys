package training.web;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {
    List<CardTransaction>findByCreditCard_IdOrderByTransactionTimeDesc(Long cardId);//時間由新到舊
}