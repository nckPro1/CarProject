package projectdemo_rentCar.Service;

import com.HN25_CPL_PJB_01_G4.com.car_rental.Entity.*;
import com.HN25_CPL_PJB_01_G4.com.car_rental.Repository.*;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import projectdemo_rentCar.Entity.*;
import projectdemo_rentCar.Repository.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final BookingRepository bookingRepository;
    private final CarDocumentRepository carDocumentRepository;
    private final CarImageRepository carImageRepository;
    private final CarBrandService carBrandService;
    private final CarModelService carModelService;
    private final CarColorService carColorService;
    private final CarBrandRepository carBrandRepository;
    private final CarColorRepository carColorRepository;
    private final CarModelRepository carModelRepository;
    public final AddressRepository addressRepository;
    public final WardRepository wardRepository;

    public CarService(CarRepository carRepository,
                      BookingRepository bookingRepository,
                      CarDocumentRepository carDocumentRepository,
                      CarImageRepository carImageRepository,
                      CarBrandService carBrandService,
                      CarModelService carModelService,
                      CarColorService carColorService,
                      CarBrandRepository carBrandRepository,
                      CarColorRepository carColorRepository,
                      CarModelRepository carModelRepository, AddressRepository addressRepository, WardRepository wardRepository) {
        this.carRepository = carRepository;
        this.bookingRepository = bookingRepository;
        this.carDocumentRepository = carDocumentRepository;
        this.carImageRepository = carImageRepository;
        this.carBrandService = carBrandService;
        this.carModelService = carModelService;
        this.carColorService = carColorService;
        this.carBrandRepository = carBrandRepository;
        this.carColorRepository = carColorRepository;
        this.carModelRepository = carModelRepository;
        this.addressRepository = addressRepository;
        this.wardRepository = wardRepository;
    }

    public Page<Car> searchCars(String search, Pageable pageable) {
        String searchTerm = "%" + search + "%";
        return carRepository.findCars(searchTerm, pageable);
    }

    public List<CarBrand> getAllBrands() {
        return carBrandService.getAllBrands();
    }

    public List<CarModel> getAllModels() {
        return carModelService.getAllModels();
    }

    public List<CarColor> getAllColors() {
        return carColorService.getAllColors();
    }

    public List<CarModel> getModelsByBrand(CarBrand brand) {
        return carModelService.getModelsByBrandId(brand.getId());
    }
    @Transactional
    public Car updateCarWithAddress(Car car, Integer wardCode, String addressNumber) {
        Car existingCar = carRepository.findById(car.getCarId())
                .orElseThrow(() -> new IllegalArgumentException("Car not found with ID: " + car.getCarId()));

        Address currentAddress = existingCar.getAddress(); // địa chỉ hiện tại

        // Nếu wardCode hoặc addressNumber được cung cấp => cập nhật Address
        if (wardCode != null || (addressNumber != null && !addressNumber.isEmpty())) {
            Address addressToUpdate = (currentAddress != null) ? currentAddress : new Address();

            if (wardCode != null) {
                Ward ward = wardRepository.findByWardCode(wardCode)
                        .orElseThrow(() -> new IllegalArgumentException("Ward không tồn tại trong cơ sở dữ liệu!"));
                addressToUpdate.setWard(ward);
                addressToUpdate.setWardCode(wardCode);
            }

            if (addressNumber != null && !addressNumber.isEmpty()) {
                addressToUpdate.setAddressNumber(addressNumber);
            }

            Address savedAddress = addressRepository.save(addressToUpdate);
            car.setAddress(savedAddress);
        } else {
            // Không cập nhật địa chỉ, giữ nguyên
            car.setAddress(currentAddress);
        }

        return updateCar(car);
    }

    @Transactional
    public void saveCar(Car car, MultipartFile registrationPaperFile, MultipartFile inspectionCertificateFile,
                        MultipartFile insuranceFile, MultipartFile frontImageFile, MultipartFile backImageFile,
                        MultipartFile leftImageFile, MultipartFile rightImageFile, Address address, User owner) throws IOException {
        // Validate and get brand, model, and color entities
        CarBrand brand = carBrandService.getBrandById(car.getBrand().getId())
                .orElseThrow(() -> new RuntimeException("Brand not found"));
        CarModel model = carModelService.getModelById(car.getModel().getId())
                .orElseThrow(() -> new RuntimeException("Model not found"));
        CarColor color = carColorService.getColorById(car.getColor().getId())
                .orElseThrow(() -> new RuntimeException("Color not found"));

        car.setBrand(brand);
        car.setModel(model);
        car.setColor(color);
        car.setAddress(address);
        car.setOwner(owner);
        car.setStatus(Car.CarStatus.AVAILABLE);

        // Save the car first to generate the car_id
        Car savedCar = carRepository.save(car);

        // Save documents
        List<CarDocument> documents = new ArrayList<>();
        if (registrationPaperFile != null && !registrationPaperFile.isEmpty()) {
            CarDocument registrationDoc = createDocument(savedCar, registrationPaperFile, CarDocument.DocumentType.REGISTRATION);
            documents.add(registrationDoc);
        }
        if (inspectionCertificateFile != null && !inspectionCertificateFile.isEmpty()) {
            CarDocument inspectionDoc = createDocument(savedCar, inspectionCertificateFile, CarDocument.DocumentType.INSPECTION);
            documents.add(inspectionDoc);
        }
        if (insuranceFile != null && !insuranceFile.isEmpty()) {
            CarDocument insuranceDoc = createDocument(savedCar, insuranceFile, CarDocument.DocumentType.INSURANCE);
            documents.add(insuranceDoc);
        }
        carDocumentRepository.saveAll(documents);

        // Save images
        List<CarImage> images = new ArrayList<>();
        if (frontImageFile != null && !frontImageFile.isEmpty()) {
            CarImage frontImage = createImage(savedCar, frontImageFile, CarImage.ImageType.FRONT);
            images.add(frontImage);
        }
        if (backImageFile != null && !backImageFile.isEmpty()) {
            CarImage backImage = createImage(savedCar, backImageFile, CarImage.ImageType.BACK);
            images.add(backImage);
        }
        if (leftImageFile != null && !leftImageFile.isEmpty()) {
            CarImage leftImage = createImage(savedCar, leftImageFile, CarImage.ImageType.LEFT);
            images.add(leftImage);
        }
        if (rightImageFile != null && !rightImageFile.isEmpty()) {
            CarImage rightImage = createImage(savedCar, rightImageFile, CarImage.ImageType.RIGHT);
            images.add(rightImage);
        }
        carImageRepository.saveAll(images);
    }

    private CarDocument createDocument(Car car, MultipartFile file, CarDocument.DocumentType type) throws IOException {
        CarDocument doc = new CarDocument();
        doc.setCar(car);
        doc.setDocumentData(file.getBytes());
        doc.setDocumentName(file.getOriginalFilename());
        doc.setDocumentTypeMime(file.getContentType());
        doc.setDocumentType(type);
        doc.setVerificationStatus(CarDocument.VerificationStatus.PENDING);
        return doc;
    }

    private CarImage createImage(Car car, MultipartFile file, CarImage.ImageType type) throws IOException {
        CarImage image = new CarImage();
        image.setCar(car);
        image.setImageData(file.getBytes());
        image.setImageName(file.getOriginalFilename());
        image.setImageTypeMime(file.getContentType());
        image.setImageType(type);
        return image;
    }

    public Car findCarByCarId(Long carId) {
        return carRepository.findCarByCarId(carId);
    }

    public List<Car> searchAvailableCars(String address, LocalDateTime pickupDateTime, LocalDateTime dropoffDateTime) {
        List<Car> carsInLocation = carRepository.findByAddress(address);
        return carsInLocation.stream()
                .filter(car -> isCarAvailable(car, pickupDateTime, dropoffDateTime))
                .collect(Collectors.toList());
    }

    private boolean isCarAvailable(Car car, LocalDateTime pickup, LocalDateTime dropoff) {
        List<Booking> bookings = bookingRepository.findByCar_CarId(car.getCarId());
        for (Booking b : bookings) {
            if (!b.getStatus().equals(Booking.BookingStatus.CANCELLED) &&
                    !b.getStatus().equals(Booking.BookingStatus.COMPLETED)) {
                if (b.getStartDate().isBefore(dropoff) && b.getEndDate().isAfter(pickup)) {
                    return false;
                }
            }
        }
        return true;
    }

    @Transactional
    public Car updateCar(Car updatedCar) {
        // Find existing car by ID
        Car existingCar = carRepository.findById(updatedCar.getCarId())
                .orElseThrow(() -> new IllegalArgumentException("Car not found with ID: " + updatedCar.getCarId()));

        // Update car details
        existingCar.setPricePerDay(updatedCar.getPricePerDay());
        existingCar.setDeposit(updatedCar.getDeposit());
        existingCar.setStatus(updatedCar.getStatus());
        existingCar.setMileage(updatedCar.getMileage());
        existingCar.setFuelConsumption(updatedCar.getFuelConsumption());
        existingCar.setCarDescription(updatedCar.getCarDescription());
        existingCar.setHasBluetooth(updatedCar.getHasBluetooth());
        existingCar.setHasGPS(updatedCar.getHasGPS());
        existingCar.setHasCamera(updatedCar.getHasCamera());
        existingCar.setHasSunRoof(updatedCar.getHasSunRoof());
        existingCar.setHasChildLock(updatedCar.getHasChildLock());
        existingCar.setHasChildSeat(updatedCar.getHasChildSeat());
        existingCar.setHasDVD(updatedCar.getHasDVD());
        existingCar.setHasUSB(updatedCar.getHasUSB());
        existingCar.setNoSmoking(updatedCar.getNoSmoking());
        existingCar.setNoPet(updatedCar.getNoPet());
        existingCar.setNoFood(updatedCar.getNoFood());
        existingCar.setOtherTerm(updatedCar.getOtherTerm());
        existingCar.setOtherTermDescription(updatedCar.getOtherTermDescription());

        // Save the updated car details
        return carRepository.save(existingCar);
    }

    public void updateCarImages(Car car, MultipartFile frontImageFile, MultipartFile backImageFile,
                                MultipartFile leftImageFile, MultipartFile rightImageFile) throws IOException {
        if (frontImageFile != null && !frontImageFile.isEmpty()) {
            saveCarImage(car, frontImageFile, CarImage.ImageType.FRONT);
        }
        if (backImageFile != null && !backImageFile.isEmpty()) {
            saveCarImage(car, backImageFile, CarImage.ImageType.BACK);
        }
        if (leftImageFile != null && !leftImageFile.isEmpty()) {
            saveCarImage(car, leftImageFile, CarImage.ImageType.LEFT);
        }
        if (rightImageFile != null && !rightImageFile.isEmpty()) {
            saveCarImage(car, rightImageFile, CarImage.ImageType.RIGHT);
        }
    }

    private void saveCarImage(Car car, MultipartFile file, CarImage.ImageType position) throws IOException {
        Optional<CarImage> existingImage = carImageRepository.findByCar_CarIdAndImageType(car.getCarId(), position);

        CarImage carImage;
        if (existingImage.isPresent()) {
            carImage = existingImage.get();
        } else {
            carImage = new CarImage();
            carImage.setCar(car);
            carImage.setImageType(position);
        }

        carImage.setImageData(file.getBytes());
        carImage.setImageName(file.getOriginalFilename());
        carImage.setImageTypeMime(file.getContentType());
        carImageRepository.save(carImage);
    }

    public void saveCar(Car car) {
        carRepository.save(car);
    }

    public Page<Car> getListCarByUser(User user, Pageable pageable) {
        return carRepository.findAllByOwner_UserId(user.getUserId(), pageable);
    }

    public CarBrand saveBrand(CarBrand brand) {
        return carBrandRepository.save(brand);
    }

    public CarColor saveColor(CarColor color) {
        return carColorRepository.save(color);
    }

    public CarModel saveModel(CarModel model) {
        return carModelRepository.save(model);
    }

    public Optional<CarBrand> getBrandByName(String name) {
        return carBrandRepository.findByName(name);
    }

    public Optional<CarColor> getColorByName(String name) {
        return carColorRepository.findByName(name);
    }

    public Optional<CarModel> getModelByNameAndBrand(String name, CarBrand brand) {
        return carModelRepository.findByNameAndBrandId(name, brand.getId());
    }
}
