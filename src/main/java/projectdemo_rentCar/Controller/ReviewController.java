package projectdemo_rentCar.Controller;


import projectdemo_rentCar.Entity.User;
import projectdemo_rentCar.Service.ReviewService;
import projectdemo_rentCar.dto.BookingWithImagesDTO;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/reviews")
    public String showReviews(Model model, @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "5") int size, RedirectAttributes redirectAttributes) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        // Check user have access
        if (user.getRole().name().equals("CUSTOMER")) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access Denied!");
            return "redirect:/auth/logout"; // Điều hướng sang trang bị từ chối truy cập
        }
        double avgRating = reviewService.getAverageRatingByOwnerId(user.getUserId());
        avgRating = Math.round(avgRating * 100.0) / 100.0;
        model.addAttribute("avgRating", avgRating);


        // List review with pageable
        Map<String, Object> reviewsPage = reviewService.getReviewsByOwnerId(user.getUserId(), page, size);
        @SuppressWarnings("unchecked")
        List<BookingWithImagesDTO> feedbackList = (List<BookingWithImagesDTO>) reviewsPage.get("content");
        int totalPages = (int) reviewsPage.get("totalPages");
        int totalItems = (int) reviewsPage.get("totalItems");
        // Map<bookingId, List<base64Images>> để chứa danh sách ảnh đã encode
        Map<Long, List<String>> feedbackImagesMap = new HashMap<>();

        for (BookingWithImagesDTO feedback : feedbackList) {
            List<String> base64Images = feedback.getCarImages().stream()
                    .map(img -> "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(img))
                    .collect(Collectors.toList());

            feedbackImagesMap.put(feedback.getBooking().getBookingId(), base64Images);
        }

        // Gửi dữ liệu về giao diện Thymeleaf
        model.addAttribute("feedbackList", feedbackList);
        model.addAttribute("feedbackImagesMap", feedbackImagesMap);
        model.addAttribute("fullName", user.getFullName());
        model.addAttribute("role", user.getRole().name());
        // Thông tin phân trang
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        model.addAttribute("pageSize", size);

        return "viewFeedback";
    }
    @GetMapping("/reviews/counts")
    @ResponseBody
    public Map<String, Object> getReviewCounts() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        Map<Integer, Long> ratingCounts = reviewService.getRatingCountsByOwnerId(user.getUserId());
        long totalReviews = ratingCounts.values().stream().mapToLong(Long::longValue).sum();
        double avgRating = reviewService.getAverageRatingByOwnerId(user.getUserId());

        Map<String, Object> response = new HashMap<>();
        response.put("ratingCounts", ratingCounts);
        response.put("totalReviews", totalReviews);
        response.put("avgRating", avgRating);
        return response;
    }
    

}
