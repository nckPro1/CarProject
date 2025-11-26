package projectdemo_rentCar.Controller;

import projectdemo_rentCar.Entity.User;
import projectdemo_rentCar.Service.EmailService;
import projectdemo_rentCar.Service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("/forgot-password")
public class ForgotPasswordController {

    private final UserService userService;

    private final EmailService emailService;

    private final PasswordEncoder passwordEncoder;

    private final Map<String, String> otpStorage = new HashMap<>();

    public ForgotPasswordController(UserService userService, EmailService emailService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String showForgotPasswordPage(
                                         @ModelAttribute("enteredEmail") String enteredEmail,
                                         Model model) {
        model.addAttribute("enteredEmail", enteredEmail);
        return "forgot-password";
    }

    @GetMapping("/reset")
    public String showResetPasswordPage(@RequestParam String token, Model model) {
        // check if token valid
        Optional<String> emailOptional = otpStorage.entrySet()
                .stream()
                .filter(entry -> entry.getValue().equals(token))
                .map(Map.Entry::getKey)
                .findFirst();

        if (emailOptional.isEmpty()) {
            model.addAttribute("error", "This link has expired. Please go back to Homepage and try again.");
            return "forgot-password";
        }

        model.addAttribute("token", token);
        return "reset-password"; // Trả về trang nhập mật khẩu mới
    }

    @PostMapping
    public String forgotPassword(@RequestParam String email, RedirectAttributes redirectAttributes) {
        Optional<User> userOptional = Optional.ofNullable(userService.findByEmail(email));

        // user does not exist
        if (userOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "The email address you’ve entered does not exist. Please try again.");
            redirectAttributes.addFlashAttribute("enteredEmail", email); // Giữ lại email đã nhập
            return "redirect:/forgot-password";
        }

        // create random token and save
        String token = UUID.randomUUID().toString();
        otpStorage.put(email, token);

        // Creat link to reset password
        String resetLink = generateResetLink(token);

        // sent email
        try {
            emailService.sendPasswordResetEmail(email, resetLink);
            redirectAttributes.addFlashAttribute("success", "A password reset link has been sent! Please check your email.");
            redirectAttributes.addFlashAttribute("enteredEmail", email);
            return "redirect:/forgot-password";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error sending email! Please try again later.");
            System.err.println("Error sending email to " + email + ": " + e.getMessage()); // Log lỗi
        }
        return "redirect:/forgot-password";
    }

    // generate link to forgot password
    private String generateResetLink(String token) {
        return "http://localhost:8080/forgot-password/reset?token=" + token;
    }


    @PostMapping("/reset")
    public String resetPassword(@RequestParam String token,
                                @RequestParam String newPassword,
                                RedirectAttributes redirectAttributes) {
        // check if token valid
        Optional<String> emailOptional = otpStorage.entrySet()
                .stream()
                .filter(entry -> entry.getValue().equals(token))
                .map(Map.Entry::getKey)
                .findFirst();

        if (emailOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "This link has expired. Please go back to Homepage and try again.");
            return "redirect:/forgot-password/reset?token=" + token;
        }


        String email = emailOptional.get();
        User user = userService.findByEmail(email);
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "The email address you’ve entered does not exist. Please try again");
            return "redirect:/forgot-password";
        }

        // change password
        user.setPassword(passwordEncoder.encode(newPassword));
        userService.save(user);

        // remove token after use
        otpStorage.remove(email);

        // success message
        redirectAttributes.addFlashAttribute("success", "Update password successful!");
        return "redirect:/auth/login";
    }

}
