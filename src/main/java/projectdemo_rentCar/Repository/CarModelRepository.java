package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.CarModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarModelRepository extends JpaRepository<CarModel, Long> {
    Optional<CarModel> findByNameAndBrandId(String name, Long brandId);
    Optional<CarModel> findByName(String name);
    List<CarModel> findByBrandId(Long brandId);
    List<CarModel> findByNameContainingIgnoreCase(String name);
    boolean existsByNameAndBrandId(String name, Long brandId);
} 