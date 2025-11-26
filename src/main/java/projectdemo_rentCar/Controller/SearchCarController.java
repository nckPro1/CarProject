package projectdemo_rentCar.Controller;

import projectdemo_rentCar.Entity.Car;
import projectdemo_rentCar.Entity.User;
import projectdemo_rentCar.Repository.UserRepository;
import projectdemo_rentCar.Service.BookingService;
import projectdemo_rentCar.Service.CarImageService;
import projectdemo_rentCar.Service.CarService;
import projectdemo_rentCar.Service.WardService;
import projectdemo_rentCar.Service.UserService;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ResponseBody;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;


@Controller
public class SearchCarController {

    private final CarService carService;
    private final CarImageService carImageService;
    private final BookingService bookingService;
    private final WardService wardService;
    private final UserRepository userRepository;
    private final UserService userService;

    public SearchCarController(CarService carService, CarImageService carImageService, 
                                BookingService bookingService, WardService wardService, 
                                UserRepository userRepository, UserService userService) {
        this.carService = carService;
        this.carImageService = carImageService;
        this.bookingService = bookingService;
        this.wardService = wardService;
        this.userRepository = userRepository;
        this.userService = userService;
    }


    @GetMapping("/searchByLocation")
    public String searchByLocation(@RequestParam(required = false, defaultValue = "") String search,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(defaultValue = "prodYear_desc") String sort,
                                   @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate pickupDate,
                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime pickupTime,
                                   @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate dropoffDate,
                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime dropoffTime,
                                   @RequestParam(required = false) String error,
                                   HttpServletRequest request,
                                   Model model) {

        // Get authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isProfileComplete = true; // Default to true for non-logged in users

        if (authentication != null && authentication.getPrincipal() instanceof UserDetails userDetails) {
            User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
            if (user != null) {
                model.addAttribute("fullName", user.getFullName());
                model.addAttribute("role", user.getRole().name());

                // Check if user profile is complete
                isProfileComplete = userService.isProfileComplete(user);
                model.addAttribute("isProfileComplete", isProfileComplete);

                // Add warning if profile is incomplete
                if (!isProfileComplete) {
                    model.addAttribute("profileWarning",
                            "You need update your profile before rent a car!");
                }
            }
        }

        // Handle error messages
        if (error != null) {
            switch (error) {
                case "missing_booking_details":
                    model.addAttribute("errorMessage", "Please select pickup and drop-off dates before booking.");
                    break;
                default:
                    model.addAttribute("errorMessage", "An error occurred: " + error);
            }
        }

        // Get HttpSession from HttpServletRequest
        HttpSession session = request.getSession();
        // Save pickupDateTime and dropoffDateTime in session
        LocalDateTime pickupDateTime = null;
        LocalDateTime dropoffDateTime = null;

        if (pickupDate != null && pickupTime != null && dropoffDate != null && dropoffTime != null) {
            // If parameters are sent from form (first time), use new values and save to session
            pickupDateTime = LocalDateTime.of(pickupDate, pickupTime);
            dropoffDateTime = LocalDateTime.of(dropoffDate, dropoffTime);
            session.setAttribute("pickupDateTime", pickupDateTime);
            session.setAttribute("dropoffDateTime", dropoffDateTime);
            session.setAttribute("location", search);
        } else {
            // If no parameters (sort/pagination), get from session
            pickupDateTime = (LocalDateTime) session.getAttribute("pickupDateTime");
            dropoffDateTime = (LocalDateTime) session.getAttribute("dropoffDateTime");
            search = (String) session.getAttribute("location");

            if (pickupDateTime != null) {
                pickupDate = pickupDateTime.toLocalDate();
                pickupTime = pickupDateTime.toLocalTime();
            }

            if (dropoffDateTime != null) {
                dropoffDate = dropoffDateTime.toLocalDate();
                dropoffTime = dropoffDateTime.toLocalTime();
            }
        }

        // Configure sorting
        Sort sorting = "prodYear_asc".equals(sort)
                ? Sort.by("prodYear").ascending()
                : Sort.by("prodYear").descending();
        Pageable pageable = PageRequest.of(page, size, sorting);

        // Search cars based on search term
        Page<Car> carPage = carService.searchCars(search, pageable);

        // Validate inputs
        if (carPage == null || carPage.getTotalElements() == 0) {
            carPage = new PageImpl<>(Collections.emptyList(), pageable, 0);
            if (model.getAttribute("errorMessage") == null) {
                model.addAttribute("errorMessage", "No cars match your search criteria, please try again.");
            }
        }

        Map<Long, List<String>> carImageMap = new HashMap<>();
        for (Car car : carPage) {
            List<String> imageList = carImageService.getImagesByCarId(car.getCarId());
            carImageMap.put(car.getCarId(), imageList);
        }

        Map<Long, Double> carRatingMap = new HashMap<>();
        for (Car car : carPage) {
            Double avgRating = bookingService.getAverageRatingByCarId(car.getCarId());
            carRatingMap.put(car.getCarId(), avgRating);
        }

        // Add attributes to model
        model.addAttribute("totalCar", carPage.getTotalElements());
        model.addAttribute("carPage", carPage);
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("pickupDate", pickupDate);
        model.addAttribute("pickupTime", pickupTime);
        model.addAttribute("dropoffDate", dropoffDate);
        model.addAttribute("dropoffTime", dropoffTime);
        model.addAttribute("carImageMap", carImageMap);
        model.addAttribute("carRatingMap", carRatingMap);
        return "searchCarLocation";
    }

    @GetMapping("/location-suggestions")
    @ResponseBody
    public List<String> getLocationSuggestions(@RequestParam("keyword") String keyword) {
        return wardService.getAllLocationSuggestions(keyword);
    }
}