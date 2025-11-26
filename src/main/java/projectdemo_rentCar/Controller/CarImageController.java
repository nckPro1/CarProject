package projectdemo_rentCar.Controller;

import projectdemo_rentCar.Entity.CarImage;
import projectdemo_rentCar.Service.CarImageService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.util.List;

@RestController
@RequestMapping("/images")
public class CarImageController {
    private final CarImageService imageService;

    public CarImageController(CarImageService imageService) {
        this.imageService = imageService;
    }

    // Upload an image for a car
    @PostMapping("/upload/{carId}")
    public ResponseEntity<String> uploadImage(@PathVariable Long carId,
                                              @RequestParam("file") MultipartFile file,
                                              @RequestParam("imageType") String imageType) throws Exception {
        return ResponseEntity.ok(imageService.uploadCarImage(carId, file, imageType));
    }

    // Retrieve a single image by its ID
    @GetMapping("/{imageId}")
    public ResponseEntity<byte[]> downloadImage(@PathVariable Long imageId) {
        byte[] data = imageService.downloadCarImage(imageId);
        // Optionally, determine the content type dynamically using metadata stored in the entity.
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(data);
    }

    // Retrieve all images associated with a car (if needed)
    @GetMapping("/car/{carId}")
    public ResponseEntity<List<CarImage>> getImages(@PathVariable Long carId) {
        return ResponseEntity.ok(imageService.getCarImages(carId));
    }
}
