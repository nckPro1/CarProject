package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.CarImage;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;

public interface CarImageRepository extends JpaRepository<CarImage, Long> {
    List<CarImage> findByCar_CarId(Long carId);
    Optional<CarImage> findByCar_CarIdAndImageType(Long carId, CarImage.ImageType imageType);
}
