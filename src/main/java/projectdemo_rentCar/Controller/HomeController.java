package projectdemo_rentCar.Controller;

import projectdemo_rentCar.Entity.Booking;
import projectdemo_rentCar.Entity.User;
import projectdemo_rentCar.Repository.UserRepository;
import projectdemo_rentCar.Service.ReviewService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {
    private final UserRepository userRepository;
    private final ReviewService reviewService;

    public HomeController(UserRepository userRepository, ReviewService reviewService) {
        this.userRepository = userRepository;
        this.reviewService = reviewService;
    }

    @GetMapping("/")
    public String homePage(Model model) {
        // Lấy danh sách feedback đầu tiên
        List<Booking> feedbackList = reviewService.getTopFeedbacks();
        model.addAttribute("feedbacks", feedbackList);
        System.out.println("Feedback list size: " + feedbackList.size());
        feedbackList.forEach(f -> System.out.println(f.getComments()));

        // Kiểm tra xác thực người dùng
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof UserDetails userDetails) {
            User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
            if (user != null) {
                model.addAttribute("fullName", user.getFullName());
                model.addAttribute("role", user.getRole().name()); // Thêm role vào model
                if (user.getRole() == User.Role.CUSTOMER) {
                    return "homeForCustomer";
                } else if (user.getRole() == User.Role.CAR_OWNER) {
                    return "homeForCarOwner";
                }
            }
        }
        return "home"; // Nếu chưa đăng nhập, hiển thị trang home
    }
}