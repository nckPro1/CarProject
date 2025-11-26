package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WardRepository extends JpaRepository<Ward, Long> {
    List<Ward> findByCityProvince(String cityProvince);
    List<Ward> findByDistrict(String district);
    Optional<Ward> findByWard(String wardName);
    Optional<Ward> findByWardCode(Integer wardCode);
    List<Ward> findByCityProvinceAndDistrict(String cityProvince, String district);

    @Query("SELECT DISTINCT CONCAT(w.ward, ', ', w.district, ', ', w.cityProvince) " +
            "FROM Ward w " +
            "WHERE w.ward LIKE :keyword " +
            "OR w.district LIKE :keyword " +
            "OR w.cityProvince LIKE :keyword")
    List<String> findAllLocationSuggestions(@Param("keyword") String keyword);
}