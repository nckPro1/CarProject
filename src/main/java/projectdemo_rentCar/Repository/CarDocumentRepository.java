package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.CarDocument;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;

public interface CarDocumentRepository extends JpaRepository<CarDocument, Long> {
    List<CarDocument> findByCar_CarId(Long carId);
}
