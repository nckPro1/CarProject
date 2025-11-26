package projectdemo_rentCar.Controller;

import com.HN25_CPL_PJB_01_G4.com.car_rental.Entity.*;
import com.HN25_CPL_PJB_01_G4.com.car_rental.Repository.*;
import projectdemo_rentCar.Entity.Car;
import projectdemo_rentCar.Entity.CarDocument;
import projectdemo_rentCar.Entity.User;
import projectdemo_rentCar.Entity.Ward;
import projectdemo_rentCar.Repository.AddressRepository;
import projectdemo_rentCar.Repository.WardRepository;
import projectdemo_rentCar.Service.CarDetailService;
import projectdemo_rentCar.Service.CarService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class CarDetailController {
    private final CarDetailService carDetailService;

    private final WardRepository wardRepository;

    private final CarService carService;
    public CarDetailController(CarDetailService carDetailService, WardRepository wardRepository, CarService carService, AddressRepository addressRepository) {
        this.carDetailService = carDetailService;
        this.wardRepository = wardRepository;
        this.carService = carService;
    }


    //the function to show all information of car
    @GetMapping("/car/{id}")
    public String showCarDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {

        Car car = carDetailService.getCarWithDocumentsAndImages(id);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();

        // Check if user is not car owner, cannot access to page
        if (user.getRole().name().equals("CAR_OWNER")) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access Denied!");
            return "redirect:/auth/logout"; // Điều hướng sang trang bị từ chối truy cập
        }

        model.addAttribute("fullName", user.getFullName());
        model.addAttribute("role", user.getRole().name());

        if (car == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Car not found!");
            return "redirect:/error"; // Điều hướng sang trang lỗi
        }

        if (car.getImages().isEmpty()) {
            return "page404"; // Using existing page404 template instead of error-page
        }

        List<String> imageBase64List = car.getImages().stream()
                .map(img -> Base64.getEncoder().encodeToString(img.getImageData()))
                .collect(Collectors.toList());

        String stars = carDetailService.getAverageRatingStars(id);

        //Check if user rented
        boolean hasRented = carDetailService.hasUserRentedCar(user.getUserId(), id);

        // List document for user
        List<?> carDocuments = new ArrayList<>();
        if (hasRented) {
            List<String> documentBase64List = car.getDocuments().stream()
                    .map(doc -> Base64.getEncoder().encodeToString(doc.getDocumentData()))
                    .collect(Collectors.toList());

            List<String> documentNames = car.getDocuments().stream()
                    .map(CarDocument::getDocumentName)
                    .collect(Collectors.toList());
            model.addAttribute("carDocuments", documentBase64List);
            model.addAttribute("documentNames", documentNames);
        }

        // add attributes to model
        model.addAttribute("hasRented", hasRented);
        model.addAttribute("carDocuments", carDocuments);
        model.addAttribute("ratingStars", stars); // Thêm rating vào model
        model.addAttribute("carImages", imageBase64List);
        model.addAttribute("car", car);

        return "carDetail"; // Thymeleaf template
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model,
                               Principal principal, HttpServletRequest request, HttpServletResponse response) {
        Car car = carDetailService.getCarWithDocumentsAndImages(id);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Authentication authe = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authe.getPrincipal();
        model.addAttribute("fullName", user.getFullName());
        model.addAttribute("role", user.getRole().name());
        // Check car owner have access to edit
        String email = principal.getName();
        if (!car.getOwner().getEmail().equals(email)) {
            // logout if not have access
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            return "redirect:/auth/logout";
        }
        if (car.getImages().isEmpty()) {
            return "page404"; // Using existing page404 template instead of error-page
        }
        List<String> imageBase64List = car.getImages().stream()
                .map(img -> Base64.getEncoder().encodeToString(img.getImageData()))
                .collect(Collectors.toList());
        List<String> documentBase64List = car.getDocuments().stream()
                .map(doc -> Base64.getEncoder().encodeToString(doc.getDocumentData()))
                .collect(Collectors.toList());

        List<String> documentNames = car.getDocuments().stream()
                .map(CarDocument::getDocumentName)
                .collect(Collectors.toList());
        List<String> cities = wardRepository.findAll().stream()
                .map(Ward::getCityProvince)
                .distinct()
                .collect(Collectors.toList());
        model.addAttribute("cities", cities);

        if (car.getAddress() != null && car.getAddress().getWard() != null) {
            String city = car.getAddress().getWard().getCityProvince();
            String district = car.getAddress().getWard().getDistrict();
            String wardCode = String.valueOf(car.getAddress().getWard().getWardCode());

            model.addAttribute("city", city);
            model.addAttribute("district", district);
            model.addAttribute("wardCode", wardCode);

            List<String> districts = wardRepository.findByCityProvince(city).stream()
                    .map(Ward::getDistrict)
                    .distinct()
                    .collect(Collectors.toList());
            List<String> statuses = carDetailService.getAllCarStatuses(); // Lấy danh sách trạng thái duy nhất
            String carStatus = carDetailService.getCarStatusById(id);
            model.addAttribute("carStatus", carStatus);
            model.addAttribute("statuses", statuses);
            model.addAttribute("districts", districts);

            List<Ward> wards = wardRepository.findByDistrict(district);
            model.addAttribute("wards", wards);

            model.addAttribute("carImages", imageBase64List);
            model.addAttribute("carDocuments", documentBase64List);
            model.addAttribute("documentNames", documentNames);
            model.addAttribute("car", car);

        }
        return "editCarDetail";
    }

    @GetMapping("/download/{docId}")
    public ResponseEntity<byte[]> downloadCarDocument(@PathVariable Long docId) {
        Optional<CarDocument> documentOpt = carDetailService.getCarDocumentById(docId);

        if (documentOpt.isPresent()) {
            CarDocument document = documentOpt.get();
            byte[] fileData = document.getDocumentData();
            String fileName = document.getDocumentName();

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(fileData);
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @PostMapping("/update")
    public String updateCar(@ModelAttribute("car") Car car, @RequestParam("carId") Long carId, Model model, RedirectAttributes redirectAttributes,
                            @RequestParam(value = "wardCode", required = false) Integer wardCode,
                            @RequestParam(value = "addressNumber", required = false) String addressNumber,
                            @RequestParam(value = "frontImage", required = false) MultipartFile frontImageFile,
                            @RequestParam(value = "backImage", required = false) MultipartFile backImageFile,
                            @RequestParam(value = "leftImage", required = false) MultipartFile leftImageFile,
                            @RequestParam(value = "rightImage", required = false) MultipartFile rightImageFile) {
        try {
            Car updatedCar = carService.updateCarWithAddress(car, wardCode, addressNumber);
            carService.updateCarImages(updatedCar, frontImageFile, backImageFile, leftImageFile, rightImageFile);

            redirectAttributes.addFlashAttribute("message", "Car updated successfully!");
            return "redirect:/edit/" + carId;
        } catch (IllegalArgumentException | IOException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/edit/" + carId;
        }
    }

}