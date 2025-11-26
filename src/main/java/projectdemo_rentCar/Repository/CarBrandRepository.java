package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.CarBrand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarBrandRepository extends JpaRepository<CarBrand, Long> {
    Optional<CarBrand> findByName(String name);
    List<CarBrand> findByNameContainingIgnoreCase(String name);
    boolean existsByName(String name);
} 