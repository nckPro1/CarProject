package projectdemo_rentCar.Service;

import projectdemo_rentCar.Entity.Car;
import projectdemo_rentCar.Entity.CarDocument;
import projectdemo_rentCar.Repository.CarDocumentRepository;
import projectdemo_rentCar.Repository.CarRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class CarDocumentService {
    private final CarDocumentRepository carDocumentRepository; // Ensure correct injection
    private final CarRepository carRepository;

    public CarDocumentService(CarDocumentRepository carDocumentRepository, CarRepository carRepository) {
        this.carDocumentRepository = carDocumentRepository;
        this.carRepository = carRepository;
    }

    public String uploadCarDocument(Long carId, MultipartFile file, String documentType) throws IOException {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new RuntimeException("Car not found with ID: " + carId));

        CarDocument doc = CarDocument.builder()
                .car(car)
                .documentName(file.getOriginalFilename())
                .documentType(CarDocument.DocumentType.valueOf(documentType.toUpperCase())) // Ensure documentType is set correctly
                .documentTypeMime(file.getContentType())
                .documentData(file.getBytes())
                .verificationStatus(CarDocument.VerificationStatus.PENDING)
                .build();
        carDocumentRepository.save(doc);

        return "Document uploaded successfully";
    }

    public byte[] downloadCarDocument(Long docId) {
        Optional<CarDocument> document = carDocumentRepository.findById(docId);
        return document.map(CarDocument::getDocumentData).orElse(null);
    }

    public List<CarDocument> getCarDocuments(Long carId) {
        return carDocumentRepository.findByCar_CarId(carId);
    }
}