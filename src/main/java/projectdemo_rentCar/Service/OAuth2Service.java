package projectdemo_rentCar.Service;

import projectdemo_rentCar.Entity.User;
import projectdemo_rentCar.Repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Map;

@Service
public class OAuth2Service extends DefaultOAuth2UserService {

    private static final Logger logger = LoggerFactory.getLogger(OAuth2Service.class);
    private final UserRepository userRepository;

    public OAuth2Service(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        logger.info("Processing OAuth2 login for provider: {}", userRequest.getClientRegistration().getRegistrationId());
        
        try {
            OAuth2User oauth2User = super.loadUser(userRequest);
            String email = oauth2User.getAttribute("email");
            logger.info("OAuth2 user loaded successfully: {}", email);
            return processOAuth2User(userRequest, oauth2User);
        } catch (Exception ex) {
            logger.error("Error processing OAuth2 user: {}", ex.getMessage(), ex);
            throw new OAuth2AuthenticationException(ex.getMessage());
        }
    }

    private OAuth2User processOAuth2User(OAuth2UserRequest userRequest, OAuth2User oauth2User) {
        String provider = userRequest.getClientRegistration().getRegistrationId();
        String providerId = oauth2User.getAttribute("sub"); // Google uses "sub" as ID
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String picture = oauth2User.getAttribute("picture");

        logger.info("Processing OAuth2 user - Provider: {}, Email: {}, Name: {}", provider, email, name);

        // Check if user exists by OAuth provider ID
        Optional<User> userOptional = userRepository.findByOauthProviderAndOauthProviderId(provider, providerId);
        
        if (userOptional.isPresent()) {
            // User exists, update information
            logger.info("Found existing OAuth user by provider ID");
            User user = userOptional.get();
            updateExistingUser(user, name, picture, oauth2User.getAttributes());
            return user;
        } else {
            // Check if user exists by email
            userOptional = userRepository.findByEmail(email);
            if (userOptional.isPresent()) {
                // User exists but not linked to OAuth, link them
                logger.info("Found existing user by email, linking to OAuth");
                User user = userOptional.get();
                linkUserToOAuth(user, provider, providerId, name, picture, oauth2User.getAttributes());
                return user;
            } else {
                // Create new user
                logger.info("Creating new OAuth user");
                User user = createNewOAuthUser(provider, providerId, email, name, picture, oauth2User.getAttributes());
                return user;
            }
        }
    }

    private void updateExistingUser(User user, String name, String picture, Map<String, Object> attributes) {
        user.setOauthName(name);
        user.setOauthPicture(picture);
        user.setOauthAttributes(attributes);
        userRepository.save(user);
        logger.info("Updated existing OAuth user: {}", user.getEmail());
    }

    private void linkUserToOAuth(User user, String provider, String providerId, String name, String picture, Map<String, Object> attributes) {
        user.setOauthProvider(provider);
        user.setOauthProviderId(providerId);
        user.setOauthName(name);
        user.setOauthPicture(picture);
        user.setOauthAttributes(attributes);
        userRepository.save(user);
        logger.info("Linked existing user to OAuth: {}", user.getEmail());
    }

    private User createNewOAuthUser(String provider, String providerId, String email, String name, String picture, Map<String, Object> attributes) {
        User user = new User();
        user.setEmail(email);
        user.setFullName(name);
        user.setOauthProvider(provider);
        user.setOauthProviderId(providerId);
        user.setOauthName(name);
        user.setOauthPicture(picture);
        user.setOauthAttributes(attributes);
        user.setRole(User.Role.CUSTOMER); // Default role for OAuth users
        user.setPhone(""); // Will be required to update later
        user.setPassword(""); // OAuth users don't need password
        
        // Create wallet for new user
        user.createWallet();
        
        User savedUser = userRepository.save(user);
        logger.info("Created new OAuth user: {}", savedUser.getEmail());
        return savedUser;
    }
}
