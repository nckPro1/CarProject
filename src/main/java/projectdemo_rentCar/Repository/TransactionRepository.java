package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Lấy giao dịch theo user_id và phân trang
    Page<Transaction> findTransactionByWallet_User_UserId(Long user_id, Pageable pageable);

    // Lấy giao dịch theo khoảng thời gian và phân trang
    Page<Transaction> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

}
