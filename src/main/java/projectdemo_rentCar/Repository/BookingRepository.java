package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.Booking;
import projectdemo_rentCar.Entity.Car;
import projectdemo_rentCar.Entity.User;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    // You can add custom queries if needed (e.g., findByUser_UserId)
    @SuppressWarnings("null")
    @NotNull Optional<Booking> findById(@NotNull Long bookingId);
    List<Booking> findByCar_CarId(Long carId);


    Page<Booking> findByUser(User user, Pageable pageable);

    // BookingRepository.java

    @Query("""
       SELECT b
         FROM Booking b
         JOIN FETCH b.car c
         LEFT JOIN FETCH c.images
        WHERE b.user = :user
       """)
    List<Booking> findByUserWithCarImages(@Param("user") User user);


    boolean existsByCar_CarIdAndStatus(Long carId, Booking.BookingStatus bookingStatus);
    Booking findTopByCarCarIdAndStatusOrderByCreatedAtDesc(Long carId, Booking.BookingStatus status);

    @Query("SELECT COALESCE(AVG(b.rating), 0) FROM Booking b WHERE b.car.carId = :carId AND b.rating IS NOT NULL")
    Double getAverageRatingByCarId(@Param("carId") Long carId);
    Integer countByCar_CarIdAndStatus(Long CarID, Booking.BookingStatus Status);

    List<Booking> findByUser_UserIdAndCarAndStatus(Long userId, Car car, Booking.BookingStatus bookingStatus);
}

