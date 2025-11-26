package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.Renter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RenterRepository extends JpaRepository<Renter, Long> {
    Optional<Renter> findByNationalId(String nationalId);
}
