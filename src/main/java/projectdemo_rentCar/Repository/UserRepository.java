package projectdemo_rentCar.Repository;

import projectdemo_rentCar.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    boolean existsByNationalId(String nationalId);
    User findByFullName(String fullName);
    User findByUserId(Long UserID);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.address a LEFT JOIN FETCH a.ward w WHERE u.email = :email")
    Optional<User> findByEmailWithAddress(@Param("email") String email);
    Optional<User> findUserByUserId(Long id);

    User findByPhone(String phone);
    
    Optional<User> findByOauthProviderAndOauthProviderId(String oauthProvider, String oauthProviderId);
}


