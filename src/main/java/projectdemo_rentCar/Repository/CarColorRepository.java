package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.CarColor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarColorRepository extends JpaRepository<CarColor, Long> {
    Optional<CarColor> findByName(String name);
    List<CarColor> findByNameContainingIgnoreCase(String name);
    boolean existsByName(String name);
} 