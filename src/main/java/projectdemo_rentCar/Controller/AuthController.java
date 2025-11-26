package projectdemo_rentCar.Controller;

import projectdemo_rentCar.Entity.User;
import projectdemo_rentCar.Service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "login";  // Using the same 'login.html' to display the registration form
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user,
                               @RequestParam("confirmPassword") String confirmPassword,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        boolean hasError = false;

        // Check T&C acceptance


        // Check email
        if (!userService.isEmailValid(user.getEmail())) {
            model.addAttribute("emailError", "Please enter a valid email address");
            hasError = true;
        }

        // Check phone number
        if (!userService.isPhoneValid(user.getPhone())) {
            model.addAttribute("phoneError", "Please enter a valid phone number");
            hasError = true;
        }

        // CHANGED: Proper password check
        // We want the error if password is NOT valid, so we invert the condition
        if (userService.isPasswordValid(user.getPassword())) {
            model.addAttribute("passwordError", "Password must contain at least one number, one numeral, and seven characters");
            hasError = true;
        }

        // Check confirm password
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("confirmPasswordError", "Password and Confirm password don’t match. Please try again.");
            hasError = true;
        }

        // Check if email exist
        if (userService.existsByEmail(user.getEmail())) {
            model.addAttribute("emailError", "Email already exists! Please use another email.");
            hasError = true;
        }

        // Check if phone number exist
        if (userService.existsByPhone(user.getPhone())) {
            model.addAttribute("phoneError", "Phone number already exists! Please use another phone number.");
            hasError = true;
        }

        // If error, return login page
        if (hasError) {
            model.addAttribute("user", user);
            return "login"; // Return same page with errors
        }

        // save user if success
        userService.registerUser(user);
        redirectAttributes.addFlashAttribute("success", "You have registered successfully! Please log in.");
        // CHANGED: Redirect to /auth/login
        return "redirect:/auth/login";
    }

    @GetMapping("/login")
    public String showLoginForm(Model model, String error, String logout) {
        if (error != null) {
            model.addAttribute("error", "Either email address or password is incorrect. Please try again");
        }
        if (logout != null) {
            model.addAttribute("logout", "You have been logged out successfully.");
        }
        return "login";  // Trang đăng nhập
    }

    // Add redirect for /login to /auth/login
    @GetMapping("/login-redirect")
    public String redirectToLogin() {
        return "redirect:/auth/login";
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }
        // CHANGED: This will pass ?logout=true to /auth/login
        return "redirect:/auth/login?logout=true";
    }
}
