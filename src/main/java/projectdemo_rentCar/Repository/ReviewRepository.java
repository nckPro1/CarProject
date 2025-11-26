package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.Booking;

import projectdemo_rentCar.Entity.CarImage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b, c.brand, c.model, ci FROM Booking b " +
            "JOIN b.car c " +
            "LEFT JOIN c.images ci " +
            "WHERE c.owner.userId = :ownerId")
    List<Object[]> findReviewsByCarOwner(@Param("ownerId") Long ownerId);
    @Query("SELECT i FROM CarImage i WHERE i.car.carId = :carId")
    List<CarImage> findImagesByCarId(@Param("carId") Long carId);
    @Query("SELECT r.rating, COUNT(r) FROM Booking r " +
            "WHERE r.car.owner.userId = :ownerId AND r.rating IS NOT NULL " +
            "GROUP BY r.rating")
    List<Object[]> countReviewsByRating(@Param("ownerId") Long ownerId);
    @Query("SELECT AVG(r.rating) FROM Booking r " +
            "WHERE r.car.owner.userId = :ownerId AND r.rating IS NOT NULL")
    Double findAverageRatingByOwnerId(@Param("ownerId") Long ownerId);

    @Query("SELECT b FROM Booking b WHERE b.rating = :rating AND b.comments IS NOT NULL ORDER BY b.createdAt DESC")
    List<Booking> findTop4ByRatingAndCommentsNotNullOrderByCreatedAtDesc(@Param("rating") int rating);
}
