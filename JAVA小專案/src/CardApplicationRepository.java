package training.web;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CardApplicationRepository extends JpaRepository<CardApplication, Long> {
    List<CardApplication> findByApplyStatusOrderByCreatedAtAsc(String applyStatus);//從最先申請的時間開始
}