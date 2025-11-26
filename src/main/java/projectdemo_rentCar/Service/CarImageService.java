package projectdemo_rentCar.Service;

import projectdemo_rentCar.Entity.Car;
import projectdemo_rentCar.Entity.CarImage;
import projectdemo_rentCar.Repository.CarImageRepository;
import projectdemo_rentCar.Repository.CarRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CarImageService {
    private final CarImageRepository imageRepository;
    private final CarRepository carRepository;

    public CarImageService(CarImageRepository imageRepository, CarRepository carRepository) {
        this.imageRepository = imageRepository;
        this.carRepository = carRepository;
    }

    public String uploadCarImage(Long carId, MultipartFile file, String imageType) throws IOException {
        Optional<Car> carOpt = carRepository.findById(carId);
        if (carOpt.isEmpty()) {
            throw new RuntimeException("Car not found");
        }
        CarImage image = CarImage.builder()
                .car(carOpt.get())
                .imageName(file.getOriginalFilename())
                .imageTypeMime(file.getContentType())
                .imageData(file.getBytes())
                .imageType(CarImage.ImageType.valueOf(imageType.toUpperCase()))
                .build();

        imageRepository.save(image);
        return "Image uploaded successfully";
    }

    public byte[] downloadCarImage(Long imageId) {
        Optional<CarImage> imageOpt = imageRepository.findById(imageId);
        if (imageOpt.isEmpty()) {
            throw new RuntimeException("Image not found");
        }
        return imageOpt.get().getImageData();
    }

    public List<CarImage> getCarImages(Long carId) {
        return imageRepository.findByCar_CarId(carId);
    }
    public List<String> getImagesByCarId(Long carId) {
        List<CarImage> images = imageRepository.findByCar_CarId(carId);
        return images.stream()
                .map(image -> Base64.getEncoder().encodeToString(image.getImageData()))
                .collect(Collectors.toList());
    }
}
