package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletRepository extends JpaRepository<Wallet , Long> {
    Wallet findWalletByUser_UserId(Long user_id);
}

