package projectdemo_rentCar.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "User", indexes = {
        @Index(name = "idx_user_email", columnList = "email"),
        @Index(name = "idx_user_phone", columnList = "phone"),
        @Index(name = "idx_user_national_id", columnList = "national_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"address", "wallet"})
public class User implements UserDetails, OAuth2User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Column(name = "email", nullable = false)
    private String email;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    @NotBlank(message = "Phone number is required")
    @Column(name = "phone", nullable = false, unique = true)
    private String phone;

    @NotBlank(message = "Password is required", groups = {UserValidationGroups.Create.class})
    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @NotBlank(message = "Full name is required")
    @Column(name = "full_name")
    private String fullName;

    @Pattern(regexp = "^[0-9]{12}$", message = "National ID must be exactly 12 digits")
    @Column(name = "national_id", unique = true)
    private String nationalId;

    @Column(name = "driving_license", columnDefinition = "LONGBLOB")
    private byte[] drivingLicense;

    @Column(name = "dob")
    private LocalDate dob;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id", referencedColumnName = "address_id")
    private Address address;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private Wallet wallet;

    @Column(name = "created_at")
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // OAuth2 fields
    @Column(name = "oauth_provider")
    private String oauthProvider; // GOOGLE, FACEBOOK, etc.

    @Column(name = "oauth_provider_id")
    private String oauthProviderId; // ID from OAuth provider

    @Column(name = "oauth_name")
    private String oauthName; // Name from OAuth provider

    @Column(name = "oauth_picture")
    private String oauthPicture; // Profile picture URL from OAuth provider

    // OAuth2 attributes (transient - not persisted)
    @Transient
    private Map<String, Object> oauthAttributes;

    public enum Role {
        CUSTOMER, CAR_OWNER
    }

    // Validation groups for User entity
    public interface UserValidationGroups {
        interface Create {}
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChangePasswordDTO {
        private String newPassword;
        private String confirmPassword;
    }

    // Automatically create a wallet when a new user is persisted
    @PrePersist
    public void createWallet() {
        if (this.wallet == null) {
            this.wallet = new Wallet();
            this.wallet.setUser(this);
            this.wallet.setBalance(BigDecimal.ZERO);
        }
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(() -> "ROLE_" + role.name());
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    // OAuth2User methods
    @Override
    public Map<String, Object> getAttributes() {
        return oauthAttributes != null ? oauthAttributes : Map.of();
    }

    @Override
    public String getName() {
        return email;
    }

    public void setOauthAttributes(Map<String, Object> oauthAttributes) {
        this.oauthAttributes = oauthAttributes;
    }
}
