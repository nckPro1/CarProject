package projectdemo_rentCar.Controller;

import projectdemo_rentCar.Entity.User;
import projectdemo_rentCar.Repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/oauth2")
public class OAuth2Controller {

    private static final Logger logger = LoggerFactory.getLogger(OAuth2Controller.class);
    private final UserRepository userRepository;

    public OAuth2Controller(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/login-success")
    public String oauth2LoginSuccess(Model model, RedirectAttributes redirectAttributes) {
        logger.info("OAuth2 login success endpoint called");
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() instanceof OAuth2User oauth2User) {
            String email = oauth2User.getAttribute("email");
            logger.info("OAuth2 user authenticated: {}", email);
            
            if (email != null) {
                User user = userRepository.findByEmail(email).orElse(null);
                
                if (user != null) {
                    logger.info("Found user in database: {}", user.getFullName());
                    
                    // Check if user profile is complete
                    if (user.getPhone() == null || user.getPhone().isEmpty() || user.getPhone().trim().isEmpty()) {
                        logger.info("User profile incomplete, redirecting to profile page");
                        redirectAttributes.addFlashAttribute("profileWarning", 
                            "Please complete your profile information (phone number is required)!");
                        return "redirect:/myProfile";
                    }
                    
                    logger.info("User profile complete, redirecting to home");
                    redirectAttributes.addFlashAttribute("success", 
                        "Welcome back, " + user.getFullName() + "!");
                    return "redirect:/";
                } else {
                    logger.warn("User not found in database for email: {}", email);
                    // Try to create user if not exists
                    try {
                        String name = oauth2User.getAttribute("name");
                        String picture = oauth2User.getAttribute("picture");
                        String providerId = oauth2User.getAttribute("sub");
                        
                        User newUser = new User();
                        newUser.setEmail(email);
                        newUser.setFullName(name != null ? name : "User");
                        newUser.setOauthProvider("google");
                        newUser.setOauthProviderId(providerId);
                        newUser.setOauthName(name);
                        newUser.setOauthPicture(picture);
                        newUser.setRole(User.Role.CUSTOMER);
                        newUser.setPhone(""); // Will be required to update later
                        newUser.setPassword(""); // OAuth users don't need password
                        
                        // Create wallet for new user
                        newUser.createWallet();
                        
                        User savedUser = userRepository.save(newUser);
                        logger.info("Created new OAuth user: {}", savedUser.getEmail());
                        
                        redirectAttributes.addFlashAttribute("profileWarning", 
                            "Please complete your profile information (phone number is required)!");
                        return "redirect:/myProfile";
                    } catch (Exception e) {
                        logger.error("Error creating OAuth user: {}", e.getMessage(), e);
                        redirectAttributes.addFlashAttribute("error", 
                            "Error creating user account. Please try again.");
                        return "redirect:/auth/login";
                    }
                }
            } else {
                logger.warn("Email attribute not found in OAuth2 user");
                redirectAttributes.addFlashAttribute("error", 
                    "Email information not available from Google.");
                return "redirect:/auth/login";
            }
        } else {
            logger.warn("No valid OAuth2 authentication found");
            redirectAttributes.addFlashAttribute("error", 
                "Authentication failed. Please try again.");
            return "redirect:/auth/login";
        }
    }

    @GetMapping("/login-failure")
    public String oauth2LoginFailure(Model model, RedirectAttributes redirectAttributes) {
        logger.error("OAuth2 login failure endpoint called");
        redirectAttributes.addFlashAttribute("error", 
            "OAuth2 login failed. Please try again or use email/password login.");
        return "redirect:/auth/login";
    }

    @GetMapping("/test")
    public String testOAuth2() {
        logger.info("OAuth2 test endpoint called");
        return "OAuth2 Controller is working!";
    }

    @GetMapping("/authorize/google")
    public String authorizeGoogle() {
        logger.info("OAuth2 Google authorization requested");
        return "redirect:/oauth2/authorization/google";
    }
}
