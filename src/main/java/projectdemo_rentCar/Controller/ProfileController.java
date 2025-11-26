package projectdemo_rentCar.Controller;

import projectdemo_rentCar.Entity.User.ChangePasswordDTO;

import projectdemo_rentCar.Entity.User;
import projectdemo_rentCar.Entity.Ward;
import projectdemo_rentCar.Repository.UserRepository;
import projectdemo_rentCar.Repository.WardRepository;
import projectdemo_rentCar.Service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import java.util.stream.Collectors;

@Controller
@RequestMapping("/myProfile")
public class ProfileController {
    private final UserService userService;
    private final UserRepository userRepository;
    private final WardRepository wardRepository;

    public ProfileController(UserService userService, UserRepository userRepository, WardRepository wardRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.wardRepository = wardRepository;
    }

    @GetMapping
    public String editProfile(Model model, @RequestParam(required = false) boolean returnToBooking) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof UserDetails userDetails) {
            User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
            if (user != null) {
                model.addAttribute("fullName", user.getFullName());
                model.addAttribute("role", user.getRole().name());
                model.addAttribute("user", user);
                model.addAttribute("returnToBooking", returnToBooking);

                // Format the date of birth explicitly if it exists
                if (user.getDob() != null) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    model.addAttribute("formattedDob", user.getDob().format(formatter));
                }

                // Add ChangePasswordDTO to Thymeleaf not load page if success
                model.addAttribute("changePasswordDTO", new ChangePasswordDTO());

                List<String> cities = wardRepository.findAll().stream()
                        .map(Ward::getCityProvince)
                        .distinct()
                        .collect(Collectors.toList());
                model.addAttribute("cities", cities);

                if (user.getAddress() != null && user.getAddress().getWard() != null) {
                    String city = user.getAddress().getWard().getCityProvince();
                    String district = user.getAddress().getWard().getDistrict();
                    String wardCode = String.valueOf(user.getAddress().getWard().getWardCode());

                    model.addAttribute("city", city);
                    model.addAttribute("district", district);
                    model.addAttribute("wardCode", wardCode);

                    List<String> districts = wardRepository.findByCityProvince(city).stream()
                            .map(Ward::getDistrict)
                            .distinct()
                            .collect(Collectors.toList());
                    model.addAttribute("districts", districts);

                    List<Ward> wards = wardRepository.findByDistrict(district);
                    model.addAttribute("wards", wards);
                }
            }
        }
        return "myProfile";
    }

    @PostMapping
    public String updateProfile(@ModelAttribute("user") User user, 
                               @RequestParam("drivingLicenseFile") MultipartFile file, 
                               @RequestParam(required = false) Long pendingBookingCarId,
                               RedirectAttributes redirectAttributes) throws IOException {
        if (!userService.isPhoneValid(user.getPhone())) {
            redirectAttributes.addFlashAttribute("phoneError", "Invalid phone number format");
            return "redirect:/myProfile";
        }
// Check if phone number exist
        User existingUser = userRepository.findByPhone(user.getPhone());
        if (existingUser != null && !existingUser.getUserId().equals(user.getUserId())) {
            redirectAttributes.addFlashAttribute("phoneError", "Phone number is already in use");
            return "redirect:/myProfile";
        }

        if (!userService.isNationIDValid(user.getNationalId())) {
            redirectAttributes.addFlashAttribute("nationError", "Invalid Nation number format");
            return "redirect:/myProfile";
        }
        
        userService.updateUser(user, file);
        redirectAttributes.addFlashAttribute("success1", "Profile updated successfully!");
        
        // Check if the user was trying to book a car
        if (pendingBookingCarId != null) {
            // Check if profile is now complete
            User updatedUser = userRepository.findById(user.getUserId()).orElse(null);
            if (updatedUser != null && userService.isProfileComplete(updatedUser)) {
                // Redirect back to the booking page
                return "redirect:/bookings/create/" + pendingBookingCarId;
            } else {
                // Profile still incomplete
                redirectAttributes.addFlashAttribute("profileWarning", 
                    "Please update your personal information completely before booking a car.!");
                redirectAttributes.addFlashAttribute("pendingBookingCarId", pendingBookingCarId);
            }
        }

        return "redirect:/myProfile";
    }

    @PostMapping("/changePassword")
    public String changePassword(@ModelAttribute("changePasswordDTO") @Valid ChangePasswordDTO changePasswordDTO,
                                 BindingResult result,Model model,
                                 RedirectAttributes redirectAttributes) {
        // Take user id from form
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication.getPrincipal() instanceof UserDetails userDetails)) {
            redirectAttributes.addFlashAttribute("error2", "You must be logged in to change your password.");
            return "redirect:/myProfile";
        }

        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        // Check password if valid
        if (userService.isPasswordValid(changePasswordDTO.getNewPassword())) {
            redirectAttributes.addFlashAttribute("error2", "Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one special character.");
            return "redirect:/myProfile";
        }
        try {
            boolean success = userService.changePassword(user.getUserId(), changePasswordDTO);
            if (success) {
                redirectAttributes.addFlashAttribute("success2", "Password changed successfully!");
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error2", e.getMessage());
        }

        return "redirect:/myProfile";
    }


}
