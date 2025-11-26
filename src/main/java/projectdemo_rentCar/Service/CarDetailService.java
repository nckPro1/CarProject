package projectdemo_rentCar.Service;

import com.HN25_CPL_PJB_01_G4.com.car_rental.Entity.*;
import projectdemo_rentCar.Entity.*;

import com.HN25_CPL_PJB_01_G4.com.car_rental.Repository.*;

import projectdemo_rentCar.Repository.*;
import projectdemo_rentCar.dto.CarDTO;
import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;


@Service
public class CarDetailService {
    private final CarDetailRepository carDetailRepository;
    private final CarRepository carRepository;
    private final CarDocumentRepository carDocumentRepository;
    private final CarImageRepository carImageRepository;
    private final BookingRepository bookingRepository;
    private final CarBrandService carBrandService;
    private final CarModelService carModelService;
    private final CarColorService carColorService;

    public CarDetailService(CarDetailRepository carDetailRepository,
                          CarRepository carRepository,
                          CarDocumentRepository carDocumentRepository,
                          CarImageRepository carImageRepository,
                          BookingRepository bookingRepository,
                          CarBrandService carBrandService,
                          CarModelService carModelService,
                          CarColorService carColorService) {
        this.carDetailRepository = carDetailRepository;
        this.carRepository = carRepository;
        this.carDocumentRepository = carDocumentRepository;
        this.carImageRepository = carImageRepository;
        this.bookingRepository = bookingRepository;
        this.carBrandService = carBrandService;
        this.carModelService = carModelService;
        this.carColorService = carColorService;
    }

    public Car getCarById(Long id) {
        return carDetailRepository.findCarWithDocuments(id);
    }

    public String getAverageRatingStars(Long carId) {
        Double avgRating = carDetailRepository.findAverageRatingByCarId(carId);
        int roundedRating = (int) Math.round(avgRating); // Làm tròn về số nguyên
        return "⭐".repeat(roundedRating); // Trả về số sao tương ứng
    }
    public Car getCarWithDocumentsAndImages(Long id) {

        Car car = carDetailRepository.findCarById(id);  // Lấy thông tin Car

        // Gán danh sách documents và images vào car
        car.setDocuments(carDetailRepository.findDocumentsByCarId(id));
        car.setImages(carDetailRepository.findImagesByCarId(id));

        return car;
    }

    public Car updateCar(Long id, CarDTO carDTO) {
        Car existingCar = carDetailRepository.findCarWithDocumentsAndImages(id);

        // Update fields...
        CarBrand brand = carBrandService.getBrandByName(carDTO.getBrand())
                .orElseThrow(() -> new RuntimeException("Brand not found"));
        CarModel model = carModelService.getModelByNameAndBrandId(carDTO.getModel(), brand.getId())
                .orElseThrow(() -> new RuntimeException("Model not found"));
        CarColor color = carColorService.getColorByName(carDTO.getColor())
                .orElseThrow(() -> new RuntimeException("Color not found"));

        existingCar.setBrand(brand);
        existingCar.setModel(model);
        existingCar.setColor(color);
        existingCar.setProdYear(carDTO.getProdYear());
        existingCar.setSeats(carDTO.getSeats());
        existingCar.setTransmission(carDTO.getTransmission());
        existingCar.setFuel(Car.FuelType.valueOf(carDTO.getFuel().toUpperCase())); // Again, ensure uppercase conversion
        existingCar.setLicensePlateNumber(carDTO.getLicensePlateNumber());
        existingCar.setCarDescription(carDTO.getCarDescription());
        existingCar.setMileage(carDTO.getMileage());
        existingCar.setFuelConsumption(carDTO.getFuelConsumption());
        existingCar.setPricePerDay(carDTO.getPricePerDay());
        existingCar.setDeposit(carDTO.getDeposit());
        existingCar.setNoSmoking(carDTO.getNoSmoking());
        existingCar.setNoPet(carDTO.getNoPet());
        existingCar.setNoFood(carDTO.getNoFoodInCar());
        existingCar.setOtherTerm(carDTO.getOtherTerm());
        existingCar.setOtherTermDescription(carDTO.getOtherTermDescription());
        existingCar.setHasBluetooth(carDTO.getHasBluetooth());
        existingCar.setHasGPS(carDTO.getHasGPS());
        existingCar.setHasCamera(carDTO.getHasCamera());
        existingCar.setHasSunRoof(carDTO.getHasSunRoof());
        existingCar.setHasChildLock(carDTO.getHasChildLock());
        existingCar.setHasChildSeat(carDTO.getHasChildSeat());
        existingCar.setHasDVD(carDTO.getHasDVD());
        existingCar.setHasUSB(carDTO.getHasUSB());
        // Note: Update address/owner if needed
        return carDetailRepository.save(existingCar);
    }
//    public Car updateCar(Long id, Car updatedCar){
//        Car existingCar=getCarById(id);
//        existingCar.

    //    }
    public void saveCar(Car car, MultipartFile registrationPaperFile, MultipartFile inspectionCertificateFile, MultipartFile insuranceFile, MultipartFile frontImageFile, MultipartFile backImageFile, MultipartFile leftImageFile, MultipartFile rightImageFile, Address address, User owner) throws IOException {

        car.setAddress(address);
        car.setOwner(owner);
        car.setStatus(Car.CarStatus.AVAILABLE);

        // Save the car first to generate the car_id
        Car savedCar = carDetailRepository.save(car);

        List<CarDocument> documents = new ArrayList<>();

        if (registrationPaperFile != null && !registrationPaperFile.isEmpty()) {
            CarDocument registrationDoc = new CarDocument();
            registrationDoc.setCar(savedCar);
            registrationDoc.setDocumentData(registrationPaperFile.getBytes());
            registrationDoc.setDocumentName(registrationPaperFile.getOriginalFilename());
            registrationDoc.setDocumentTypeMime(registrationPaperFile.getContentType());
            registrationDoc.setDocumentType(CarDocument.DocumentType.valueOf("REGISTRATION"));
            registrationDoc.setVerificationStatus(CarDocument.VerificationStatus.PENDING);
            documents.add(registrationDoc);
        }

        if (inspectionCertificateFile != null && !inspectionCertificateFile.isEmpty()) {
            CarDocument inspectionDoc = new CarDocument();
            inspectionDoc.setCar(savedCar);
            inspectionDoc.setDocumentData(inspectionCertificateFile.getBytes());
            inspectionDoc.setDocumentName(inspectionCertificateFile.getOriginalFilename());
            inspectionDoc.setDocumentTypeMime(inspectionCertificateFile.getContentType());
            inspectionDoc.setDocumentType(CarDocument.DocumentType.valueOf("INSPECTION"));
            inspectionDoc.setVerificationStatus(CarDocument.VerificationStatus.PENDING);
            documents.add(inspectionDoc);
        }

        if (insuranceFile != null && !insuranceFile.isEmpty()) {
            CarDocument insuranceDoc = new CarDocument();
            insuranceDoc.setCar(savedCar);
            insuranceDoc.setDocumentData(insuranceFile.getBytes());
            insuranceDoc.setDocumentName(insuranceFile.getOriginalFilename());
            insuranceDoc.setDocumentTypeMime(insuranceFile.getContentType());
            insuranceDoc.setDocumentType(CarDocument.DocumentType.valueOf("INSURANCE"));
            insuranceDoc.setVerificationStatus(CarDocument.VerificationStatus.PENDING);
            documents.add(insuranceDoc);
        }

        carDocumentRepository.saveAll(documents);

        List<CarImage> images = new ArrayList<>();

        if (frontImageFile != null && !frontImageFile.isEmpty()) {
            CarImage frontImage = new CarImage();
            frontImage.setCar(savedCar);
            frontImage.setImageData(frontImageFile.getBytes());
            frontImage.setImageName(frontImageFile.getOriginalFilename());
            frontImage.setImageTypeMime(frontImageFile.getContentType());
            frontImage.setImageType(CarImage.ImageType.valueOf("FRONT"));
            images.add(frontImage);
        }

        if (backImageFile != null && !backImageFile.isEmpty()) {
            CarImage backImage = new CarImage();
            backImage.setCar(savedCar);
            backImage.setImageData(backImageFile.getBytes());
            backImage.setImageName(backImageFile.getOriginalFilename());
            backImage.setImageTypeMime(backImageFile.getContentType());
            backImage.setImageType(CarImage.ImageType.valueOf("BACK"));
            images.add(backImage);
        }

        if (leftImageFile != null && !leftImageFile.isEmpty()) {
            CarImage leftImage = new CarImage();
            leftImage.setCar(savedCar);
            leftImage.setImageData(leftImageFile.getBytes());
            leftImage.setImageName(leftImageFile.getOriginalFilename());
            leftImage.setImageTypeMime(leftImageFile.getContentType());
            leftImage.setImageType(CarImage.ImageType.valueOf("LEFT"));
            images.add(leftImage);
        }

        if (rightImageFile != null && !rightImageFile.isEmpty()) {
            CarImage rightImage = new CarImage();
            rightImage.setCar(savedCar);
            rightImage.setImageData(rightImageFile.getBytes());
            rightImage.setImageName(rightImageFile.getOriginalFilename());
            rightImage.setImageTypeMime(rightImageFile.getContentType());
            rightImage.setImageType(CarImage.ImageType.valueOf("RIGHT"));
            images.add(rightImage);
        }

        carImageRepository.saveAll(images);
    }
    public Optional<CarDocument> getCarDocumentById(Long docId) {
        return carDocumentRepository.findById(docId);
    }
    public String getCarStatusById(Long carId) {
        return carDetailRepository.findCarStatusById(carId);
    }

    public List<String> getAllCarStatuses() {
        return carDetailRepository.findAllStatuses();
    }
    /**
     * Kiểm tra xem người dùng đã từng thuê xe này hay chưa
     * @param userId ID của người dùng cần kiểm tra
     * @param carId ID của xe cần kiểm tra
     * @return true nếu người dùng đã thuê xe này, false nếu chưa
     */
    public boolean hasUserRentedCar(Long userId, Long carId) {
        // Lấy thông tin Car từ carId
        Car car = carRepository.findById(carId).orElse(null);

        // Nếu không tìm thấy xe, return false
        if (car == null) {
            return false;
        }

        // Danh sách các trạng thái được coi là "đã thuê"
        List<Booking.BookingStatus> validStatuses = Arrays.asList(
                Booking.BookingStatus.COMPLETED,
                Booking.BookingStatus.CONFIRMED,
                Booking.BookingStatus.PENDING_DEPOSIT,
                Booking.BookingStatus.PENDING_PAYMENT,
                Booking.BookingStatus.PENDING_REVIEW
                // Thêm các trạng thái khác nếu cần
        );

        // Kiểm tra từng trạng thái
        for (Booking.BookingStatus status : validStatuses) {
            List<Booking> bookings = bookingRepository.findByUser_UserIdAndCarAndStatus(userId, car, status);
            if (!bookings.isEmpty()) {
                return true;
            }
        }

        return false;
    }
    /**
     * Lấy danh sách các tài liệu của xe theo ID của xe
     * @param carId ID của xe cần lấy tài liệu
     * @return Danh sách các tài liệu của xe
     */
    public List<CarDocument> getCarDocumentsByCarId(Long carId) {
        // Gọi repository method để lấy danh sách tài liệu từ cơ sở dữ liệu
        List<CarDocument> documents = carDetailRepository.findDocumentsByCarId(carId);

        // Trả về danh sách tài liệu
        return documents;

        // Có thể thêm xử lý bổ sung nếu cần, ví dụ:
        // - Kiểm tra quyền truy cập
        // - Lọc tài liệu theo loại
        // - Sắp xếp tài liệu theo thứ tự nhất định
    }
}
