package projectdemo_rentCar.Service;

import projectdemo_rentCar.Entity.Booking;
import projectdemo_rentCar.Entity.CarImage;
import projectdemo_rentCar.Entity.CarBrand;
import projectdemo_rentCar.Entity.CarModel;
import projectdemo_rentCar.Repository.ReviewRepository;
import projectdemo_rentCar.dto.BookingWithImagesDTO;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public Map<String, Object> getReviewsByOwnerId(Long ownerId,int page, int size) {
        List<Object[]> results = reviewRepository.findReviewsByCarOwner(ownerId);

        // Dùng Map để gom nhóm hình ảnh theo Booking ID
        Map<Long, BookingWithImagesDTO> bookingMap = new HashMap<>();

        for (Object[] row : results) {
            Booking booking = (Booking) row[0];
            CarBrand carBrand = (CarBrand) row[1];
            String brand = carBrand.getName();
            CarModel carModel = (CarModel) row[2];
            String model = carModel.getName();
            CarImage carImage = (CarImage) row[3];

            // Nếu chưa có Booking này trong Map, tạo mới
            bookingMap.putIfAbsent(booking.getBookingId(),
                    new BookingWithImagesDTO(booking, brand, model, new ArrayList<>()));

            // Thêm ảnh vào danh sách
            if (carImage != null && carImage.getImageData() != null) {
                bookingMap.get(booking.getBookingId()).getCarImages().add(carImage.getImageData());
            }
        }
        // Chuyển Map thành danh sách Booking
        List<BookingWithImagesDTO> bookingList = new ArrayList<>(bookingMap.values());

        // Phân trang thủ công
        int totalItems = bookingList.size();
        int totalPages = (int) Math.ceil((double) totalItems / size);
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, totalItems);

        List<BookingWithImagesDTO> pageContent = (fromIndex >= totalItems) ? Collections.emptyList() : bookingList.subList(fromIndex, toIndex);
        // Đóng gói kết quả trả về
        Map<String, Object> response = new HashMap<>();
        response.put("content", pageContent);
        response.put("currentPage", page);
        response.put("totalPages", totalPages);
        response.put("totalItems", totalItems);
        return response;
    }
    public Map<Integer, Long> getRatingCountsByOwnerId(Long ownerId) {
        List<Object[]> results = reviewRepository.countReviewsByRating(ownerId);

        return results.stream()
                .collect(Collectors.toMap(row -> (Integer) row[0], row -> (Long) row[1]));
    }
    public double getAverageRatingByOwnerId(Long ownerId) {
        Double avg = reviewRepository.findAverageRatingByOwnerId(ownerId);
        return avg != null ? avg : 0.0;  // Trả về 0 nếu chưa có đánh giá
    }
    public List<Booking> getTopFeedbacks() {
        return reviewRepository.findTop4ByRatingAndCommentsNotNullOrderByCreatedAtDesc(5)
                .stream()
                .limit(4)  // Giới hạn kết quả
                .collect(Collectors.toList());
    }
}
