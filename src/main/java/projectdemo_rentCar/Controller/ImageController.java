package projectdemo_rentCar.Controller;

import projectdemo_rentCar.Entity.Car;
import projectdemo_rentCar.Entity.CarImage;
import projectdemo_rentCar.Entity.User;
import projectdemo_rentCar.Repository.CarDetailRepository;
import projectdemo_rentCar.Repository.UserRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ImageController {

    private final UserRepository userRepository;
    private final CarDetailRepository carDetailRepository;


    public ImageController(UserRepository userRepository, CarDetailRepository carDetailRepository) {
        this.userRepository = userRepository;
        this.carDetailRepository=carDetailRepository;
    }

    /**
     * API để lấy ảnh bằng userId
     */
    @GetMapping("/image/{userId}")
    public ResponseEntity<byte[]> getDrivingLicense(@PathVariable Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);

        if (userOptional.isPresent() && userOptional.get().getDrivingLicense() != null) {
            byte[] imageBytes = userOptional.get().getDrivingLicense();

            // Identify content type
            String contentType = getImageContentType(imageBytes);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(imageBytes);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    private String getImageContentType(byte[] imageBytes) {
        if (imageBytes.length > 3 && imageBytes[0] == (byte) 0xFF && imageBytes[1] == (byte) 0xD8) {
            return "image/jpeg";
        } else if (imageBytes.length > 3 && imageBytes[0] == (byte) 0x89 && imageBytes[1] == (byte) 0x50) {
            return "image/png";
        } else if (imageBytes.length > 2 && imageBytes[0] == (byte) 0x47 && imageBytes[1] == (byte) 0x49) {
            return "image/gif";
        }
        return "application/octet-stream";
    }
    @GetMapping("/images/{carId}")
    public ResponseEntity<List<byte[]>> getCarImages(@PathVariable Long carId) {
        Car car = carDetailRepository.findCarWithDocuments(carId);

        if (car == null || car.getImages() == null || car.getImages().isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        List<byte[]> images = car.getImages().stream()
                .map(CarImage::getImageData)
                .collect(Collectors.toList());

        return ResponseEntity.ok(images);
    }

}
