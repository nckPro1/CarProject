package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.Car;
import projectdemo_rentCar.Entity.CarBrand;
import projectdemo_rentCar.Entity.CarModel;
import projectdemo_rentCar.Entity.CarColor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {
    @Query("SELECT DISTINCT c FROM Car c " +
            "JOIN c.address a " +
            "JOIN a.ward w " +
            "LEFT JOIN c.images img " +
            "WHERE (LOWER(CONCAT(w.ward, ', ', w.district, ', ', w.cityProvince)) LIKE LOWER(:search) " +
            "OR LOWER(w.cityProvince) LIKE LOWER(:search) " +
            "OR LOWER(w.district) LIKE LOWER(:search) " +
            "OR LOWER(w.ward) LIKE LOWER(:search)) " +
            "AND c.status = 'AVAILABLE'")
    Page<Car> findCars(@Param("search") String search, Pageable pageable);

    @Query("SELECT DISTINCT c FROM Car c " +
            "JOIN c.address a " +
            "JOIN a.ward w " +
            "LEFT JOIN c.images img " +
            "WHERE c.carId = ?1")
    Car findCarByCarId(Long carId);

    List<Car> findByStatus(Car.CarStatus status);
    List<Car> findByBrand(CarBrand brand);
    Optional<Car> findByLicensePlateNumber(String licensePlateNumber);

    // in `CarRepository`
    @Query("SELECT c FROM Car c LEFT JOIN FETCH c.images WHERE c.carId = :carId")
    Car findCarWithImages(@Param("carId") Long carId);

    // Assuming 'addressNumber' is a field in the Address entity
    @Query("SELECT c FROM Car c WHERE c.address.addressNumber = ?1")
    List<Car> findByAddress(String addressNumber);

    @Query("SELECT DISTINCT c.brand FROM Car c")
    List<CarBrand> findDistinctBrands();

    @Query("SELECT DISTINCT c.model FROM Car c")
    List<CarModel> findDistinctModels();

    @Query("SELECT DISTINCT c.color FROM Car c")
    List<CarColor> findDistinctColors();

    // NEW: Find all cars that belong to a given owner (by userId)
    List<Car> findByOwner_UserId(Long ownerId);
    Page<Car> findAllByOwner_UserId(Long user_id,Pageable pageable);
    boolean existsByLicensePlateNumber(String licensePlateNumber);
    @Query("SELECT DISTINCT c.model FROM Car c WHERE c.brand = :brand")
    List<CarModel> findDistinctModelsByBrand(@Param("brand") CarBrand brand);

    @Query("SELECT c FROM Car c WHERE c.brand = :brand AND c.model = :model AND c.color = :color")
    List<Car> findByBrandAndModelAndColor(
            @Param("brand") CarBrand brand,
            @Param("model") CarModel model,
            @Param("color") CarColor color
    );
}