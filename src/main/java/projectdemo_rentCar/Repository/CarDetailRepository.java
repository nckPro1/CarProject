package projectdemo_rentCar.Repository;
import projectdemo_rentCar.Entity.Car;
import projectdemo_rentCar.Entity.CarDocument;
import projectdemo_rentCar.Entity.CarImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface CarDetailRepository extends JpaRepository<Car, Long> {
    //    @Query("SELECT DISTINCT c FROM Car c " +
//            "LEFT JOIN FETCH c.documents d " +
//            "WHERE c.carId = :carId")
//    Car findCarWithDocuments(@Param("carId") Long carId);
    @Query("SELECT DISTINCT c FROM Car c LEFT JOIN FETCH c.images WHERE c.carId = :carId")
    Car findCarWithDocuments(@Param("carId") Long carId);
    @Query("SELECT c FROM Car c LEFT JOIN FETCH c.documents LEFT JOIN FETCH c.images WHERE c.carId = :carId")
    Car findCarWithDocumentsAndImages(@Param("carId") Long carId);
    @Query("SELECT c FROM Car c WHERE c.carId = :carId")
    Car findCarById(@Param("carId") Long carId);
    @Query("SELECT d FROM CarDocument d WHERE d.car.carId = :carId")
    List<CarDocument> findDocumentsByCarId(@Param("carId") Long carId);
    @Query("SELECT i FROM CarImage i WHERE i.car.carId = :carId")
    List<CarImage> findImagesByCarId(@Param("carId") Long carId);
    @Query("SELECT COALESCE(AVG(b.rating), 0) FROM Booking b WHERE b.car.carId = :carId")
    Double findAverageRatingByCarId(@Param("carId") Long carId);
    @Query("SELECT DISTINCT c.status FROM Car c")
    List<String> findAllStatuses();  // Lấy tất cả trạng thái duy nhất từ bảng Car
    @Query("SELECT c.status FROM Car c WHERE c.carId = :carId")
    String findCarStatusById(@Param("carId") Long carId);

}

