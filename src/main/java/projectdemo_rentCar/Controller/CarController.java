package projectdemo_rentCar.Controller;

import com.HN25_CPL_PJB_01_G4.com.car_rental.Entity.*;
import com.HN25_CPL_PJB_01_G4.com.car_rental.Repository.*;
import projectdemo_rentCar.Entity.*;
import projectdemo_rentCar.Repository.*;
import projectdemo_rentCar.Service.BookingService;
import projectdemo_rentCar.Service.CarImageService;
import projectdemo_rentCar.Service.CarService;
import projectdemo_rentCar.Service.UserService;
import projectdemo_rentCar.Service.CarBrandService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/cars")
public class CarController {
    private final CarRepository carRepository;
    private final UserService userService;
    private final CarService carService;
    private final CarBrandService carBrandService;

    private final WardRepository wardRepository;

    private final AddressRepository addressRepository;

    private final UserRepository userRepository;

    private final CarImageRepository carImageRepository;
    private final CarImageService carImageService;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;

    public CarController(CarService carService, CarBrandService carBrandService, WardRepository wardRepository, CarRepository carRepository, CarImageService carImageService, BookingRepository bookingRepository, BookingService bookingService, UserService userService, AddressRepository addressRepository, UserRepository userRepository, CarImageRepository carImageRepository) {
        this.carImageService = carImageService;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
        this.carRepository = carRepository;
        this.userService = userService;
        this.carService = carService;
        this.carBrandService = carBrandService;
        this.wardRepository = wardRepository;
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.carImageRepository = carImageRepository;
    }

    @GetMapping("/add")
    public String showAddCarPage(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        model.addAttribute("car", new Car());
        List<String> cities = wardRepository.findAll().stream()
                .map(Ward::getCityProvince)
                .distinct()
                .collect(Collectors.toList());
        model.addAttribute("cities", cities);

        try {
            List<String> brands = carService.getAllBrands().stream()
                    .map(CarBrand::getName)
                    .collect(Collectors.toList());
            List<String> models = carService.getAllModels().stream()
                    .map(CarModel::getName)
                    .collect(Collectors.toList());
            List<String> colors = carService.getAllColors().stream()
                    .map(CarColor::getName)
                    .collect(Collectors.toList());

            model.addAttribute("brands", brands);
            model.addAttribute("models", models);
            model.addAttribute("colors", colors);
            model.addAttribute("fullName", user.getFullName());
            model.addAttribute("role", user.getRole().name());
        } catch (Exception e) {
            model.addAttribute("brands", Collections.emptyList());
            model.addAttribute("models", Collections.emptyList());
            model.addAttribute("colors", Collections.emptyList());
        }

        return "addNewCar";
    }
    @GetMapping("/models/{brand}")
    @ResponseBody
    public List<String> getModelsByBrand(@PathVariable String brand) {
        CarBrand carBrand = carBrandService.getBrandByName(brand)
                .orElseThrow(() -> new RuntimeException("Brand not found: " + brand));
        return carService.getModelsByBrand(carBrand).stream()
                .map(CarModel::getName)
                .collect(Collectors.toList());
    }
    @GetMapping("/check-license")
    public ResponseEntity<?> checkLicensePlate(@RequestParam String plate) {
        boolean exists = carRepository.existsByLicensePlateNumber(plate);
        return ResponseEntity.ok(Collections.singletonMap("available", !exists));
    }
    @PostMapping("/add")
    public String addCar(@RequestParam("licensePlateNumber") String licensePlateNumber,
                         @RequestParam("brand") String brand,
                         @RequestParam("prodYear") Integer prodYear,
                         @RequestParam("transmission") Car.Transmission transmission,
                         @RequestParam("color") String color,
                         @RequestParam("modelName") String modelName,
                         @RequestParam("seats") Integer seats,
                         @RequestParam("fuel") Car.FuelType fuel,
                         @RequestParam("mileage") Integer mileage,
                         @RequestParam("city") String city,
                         @RequestParam("district") String district,
                         @RequestParam("wardCode") String wardCode,
                         @RequestParam("addressNumber") String addressNumber,
                         @RequestParam("fuelConsumption") Double fuelConsumption,
                         @RequestParam("carDescription") String carDescription,
                         @RequestParam(value = "hasBluetooth", required = false) Boolean hasBluetooth,
                         @RequestParam(value = "hasGPS", required = false) Boolean hasGPS,
                         @RequestParam(value = "hasCamera", required = false) Boolean hasCamera,
                         @RequestParam(value = "hasSunRoof", required = false) Boolean hasSunRoof,
                         @RequestParam(value = "hasChildLock", required = false) Boolean hasChildLock,
                         @RequestParam(value = "hasChildSeat", required = false) Boolean hasChildSeat,
                         @RequestParam(value = "hasDVD", required = false) Boolean hasDVD,
                         @RequestParam(value = "hasUSB", required = false) Boolean hasUSB,
                         @RequestParam("pricePerDay") BigDecimal pricePerDay,
                         @RequestParam("deposit") BigDecimal deposit,
                         @RequestParam(value = "noSmoking", required = false) Boolean noSmoking,
                         @RequestParam(value = "noPet", required = false) Boolean noPet,
                         @RequestParam(value = "noFoodInCar", required = false) Boolean noFoodInCar,
                         @RequestParam(value = "otherTerm", required = false) Boolean otherTerm,
                         @RequestParam(value = "otherTermDescription", required = false) String otherTermDescription,
                         @RequestParam("REGISTRATION") MultipartFile registrationPaperFile,
                         @RequestParam("INSPECTION") MultipartFile inspectionCertificateFile,
                         @RequestParam("INSURANCE") MultipartFile insuranceFile,
                         @RequestParam("frontImage") MultipartFile frontImageFile,
                         @RequestParam("backImage") MultipartFile backImageFile,
                         @RequestParam("leftImage") MultipartFile leftImageFile,
                         @RequestParam("rightImage") MultipartFile rightImageFile,
                         Principal principal,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        try {
            String email = principal.getName();
            User user = userService.findByEmail(email);
            if (user == null) {
                throw new RuntimeException("User not found");
            }
            if (wardCode == null || wardCode.isEmpty()) {
                throw new RuntimeException("Ward code is required");
            }

            Ward wardEntity = wardRepository.findByWardCode(Integer.parseInt(wardCode))
                    .orElseThrow(() -> new RuntimeException("Ward not found"));

            Address address = Address.builder()
                    .ward(wardEntity) // Set the Ward entity reference
                    .wardCode(wardEntity.getWardCode()) // Set the ward_code field
                    .addressNumber(addressNumber)
                    .build();

            addressRepository.save(address);

            // Check if brand exists, if not create new one
            CarBrand carBrand = carService.getBrandByName(brand)
                    .orElseGet(() -> {
                        CarBrand newBrand = new CarBrand();
                        newBrand.setName(brand);
                        return carService.saveBrand(newBrand);
                    });

            // Check if color exists, if not create new one
            CarColor carColor = carService.getColorByName(color)
                    .orElseGet(() -> {
                        CarColor newColor = new CarColor();
                        newColor.setName(color);
                        return carService.saveColor(newColor);
                    });

            // Check if model exists, if not create new one
            CarModel carModel = carService.getModelByNameAndBrand(modelName, carBrand)
                    .orElseGet(() -> {
                        CarModel newModel = new CarModel();
                        newModel.setName(modelName);
                        newModel.setBrand(carBrand);
                        return carService.saveModel(newModel);
                    });

            Car car = Car.builder()
                    .licensePlateNumber(licensePlateNumber)
                    .brand(carBrand)
                    .prodYear(prodYear)
                    .transmission(transmission)
                    .color(carColor)
                    .model(carModel)
                    .seats(seats)
                    .fuel(fuel)
                    .mileage(mileage)
                    .fuelConsumption(fuelConsumption)
                    .carDescription(carDescription)
                    .pricePerDay(pricePerDay)
                    .deposit(deposit)
                    .noSmoking(noSmoking)
                    .noPet(noPet)
                    .noFood(noFoodInCar)
                    .otherTerm(otherTerm)
                    .otherTermDescription(otherTermDescription)
                    .hasBluetooth(hasBluetooth)
                    .hasGPS(hasGPS)
                    .hasCamera(hasCamera)
                    .hasSunRoof(hasSunRoof)
                    .hasChildLock(hasChildLock)
                    .hasChildSeat(hasChildSeat)
                    .hasDVD(hasDVD)
                    .hasUSB(hasUSB)
                    .owner(user)
                    .build();

            carService.saveCar(car, registrationPaperFile, inspectionCertificateFile, insuranceFile, frontImageFile, backImageFile, leftImageFile, rightImageFile, address, user);
            redirectAttributes.addFlashAttribute("success", "Car added successfully!");
            return "redirect:/cars/myCar";
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add car: " + e.getMessage());
            return "redirect:/cars/add";
        }
    }

    @GetMapping("/images/{imageId}")
    public ResponseEntity<byte[]> getImage(@PathVariable Long imageId) {
        CarImage image = carImageRepository.findById(imageId).orElse(null);
        if (image != null) {
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(image.getImageData());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/district")
    @ResponseBody
    public String getDistrict(@RequestParam String city) {
        try {
            List<String> districts = wardRepository.findByCityProvince(city).stream()
                    .map(Ward::getDistrict)
                    .distinct()
                    .toList();

            StringBuilder options = new StringBuilder();
            for (String district : districts) {
                options.append("<option value=\"").append(district).append("\">").append(district).append("</option>");
            }
            return options.toString();
        } catch (Exception e) {
            return "<option value=\"\">Error loading districts</option>";
        }
    }

    @GetMapping("/ward")
    @ResponseBody
    public String getWard(@RequestParam String district, @RequestParam String city) {
        try {
            List<Ward> wards = wardRepository.findByCityProvinceAndDistrict(city, district);

            StringBuilder options = new StringBuilder();
            for (Ward ward : wards) {
                String wardName = ward.getWard();
                options.append("<option value=\"").append(ward.getWardCode()).append("\">").append(wardName).append("</option>");
            }
            return options.toString();
        } catch (Exception e) {
            return "<option value=\"\">Error loading wards</option>";
        }
    }

    @GetMapping("/myCar")
    public String myCar(Model model,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "5") int size,
                        @RequestParam(defaultValue = "prodYear,desc") String sort,
                        @ModelAttribute("success") String successMessage) {
        if (successMessage != null) {
            model.addAttribute("success", successMessage);
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof UserDetails userDetails) {
            User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);

            if (user != null && user.getRole() == User.Role.CAR_OWNER) {
                model.addAttribute("fullName", user.getFullName());
                model.addAttribute("user", user);

                Sort sortOrder = Sort.by(sort.split(",")[0]);
                if (sort.split(",").length > 1 && sort.split(",")[1].equalsIgnoreCase("desc")) {
                    sortOrder = sortOrder.descending();
                }

                Pageable pageable = PageRequest.of(page, size, sortOrder);
                Page<Car> carList = carService.getListCarByUser(user, pageable);

                model.addAttribute("currentPage", page);
                model.addAttribute("totalPages", carList.getTotalPages());
                model.addAttribute("sort", sort); // Add the current sort to the model
                Map<Long, Integer> bookingCountMap = new HashMap<>();

                Map<Long, List<String>> carImageMap = new HashMap<>();
                for (Car car : carList) {
                    List<String> imageList = carImageService.getImagesByCarId(car.getCarId());
                    carImageMap.put(car.getCarId(), imageList);
                    int number = bookingRepository.countByCar_CarIdAndStatus(car.getCarId(), Booking.BookingStatus.valueOf("COMPLETED"));
                    bookingCountMap.put(car.getCarId(), number); // Lưu số lượng booking vào map
                }
                Map<Long, Double> carRatingMap = new HashMap<>();
                for (Car car : carList) {
                    // Lấy trung bình rating
                    Double avgRating = bookingService.getAverageRatingByCarId(car.getCarId());
                    carRatingMap.put(car.getCarId(), avgRating); // Nếu null thì gán 0.0
                }

                model.addAttribute("bookingCountMap", bookingCountMap);
                model.addAttribute("pageSize", size);
                model.addAttribute("carList", carList);
                model.addAttribute("carImageMap", carImageMap);
                model.addAttribute("carRatingMap", carRatingMap);
                model.addAttribute("fullName", user.getFullName());
                model.addAttribute("role", user.getRole().name());
            } else {
                return "redirect:/";
            }
        }
        return "myCar";
    }
    @GetMapping("/checkPendingDeposit")
    public ResponseEntity<Map<String, Boolean>> checkPendingDeposit(@RequestParam Long carId) {
        boolean hasPendingDeposit = bookingRepository.existsByCar_CarIdAndStatus(carId, Booking.BookingStatus.PENDING_DEPOSIT);
        Map<String, Boolean> response = new HashMap<>();
        response.put("hasPendingDeposit", hasPendingDeposit);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/checkPendingPayment")
    public ResponseEntity<Map<String, Boolean>> checkPendingPayment(@RequestParam Long carId) {
        boolean hasPendingPayment = bookingRepository.existsByCar_CarIdAndStatus(carId, Booking.BookingStatus.PENDING_PAYMENT);
        Map<String, Boolean> response = new HashMap<>();
        response.put("hasPendingPayment", hasPendingPayment);
        return ResponseEntity.ok(response);
    }

}

