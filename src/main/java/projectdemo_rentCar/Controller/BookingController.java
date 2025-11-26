package projectdemo_rentCar.Controller;

import com.HN25_CPL_PJB_01_G4.com.car_rental.Entity.*;
import com.HN25_CPL_PJB_01_G4.com.car_rental.Repository.*;
import projectdemo_rentCar.Entity.*;
import projectdemo_rentCar.Repository.*;
import projectdemo_rentCar.Service.BookingService;
import projectdemo_rentCar.Service.CarImageService;
import projectdemo_rentCar.Service.EmailService;
import projectdemo_rentCar.Service.UserService;
import jakarta.servlet.http.HttpSession;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final WardRepository wardRepository;
    private final UserService userService;
    private final AddressRepository addressRepository;
    private final DriverRepository driverRepository;
    private final BookingRepository bookingRepository;
    private final EmailService emailService;
    private final CarImageService carImageService;
    private final RenterRepository renterRepository;



    public BookingController(BookingService bookingService, CarRepository carRepository, UserRepository userRepository, WardRepository wardRepository, UserService userService, AddressRepository addressRepository, DriverRepository driverRepository, BookingRepository bookingRepository, EmailService emailService, CarImageService carImageService, RenterRepository renterRepository) {
        this.bookingService = bookingService;
        this.carRepository = carRepository;
        this.userRepository = userRepository;
        this.wardRepository = wardRepository;
        this.userService = userService;
        this.addressRepository = addressRepository;
        this.driverRepository = driverRepository;
        this.bookingRepository = bookingRepository;
        this.emailService = emailService;
        this.carImageService = carImageService;
        this.renterRepository = renterRepository;
    }

    @GetMapping("/create/{carId}")
    public String showBookingForm(@PathVariable Long carId, Model model, HttpSession httpSession,
                                  RedirectAttributes redirectAttributes) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
                return "redirect:/login";
            }

            User user = userRepository.findByEmail(((UserDetails) authentication.getPrincipal()).getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Check if user profile is complete
            if (!userService.isProfileComplete(user)) {
                // Store the car ID and search details for later
                redirectAttributes.addFlashAttribute("pendingBookingCarId", carId);
                redirectAttributes.addFlashAttribute("profileWarning",
                        "Please complete your profile information before booking a car!");

                // Store search parameters in session so they're not lost
                redirectAttributes.addAttribute("returnToBooking", "true");

                // Redirect to profile page
                return "redirect:/myProfile";
            }

            Car car = carRepository.findById(carId)
                    .orElseThrow(() -> new RuntimeException("Car not found with ID: " + carId));

            // Continue with existing booking form logic...
            LocalDateTime pickupDateTime = (LocalDateTime) httpSession.getAttribute("pickupDateTime");
            LocalDateTime dropoffDateTime = (LocalDateTime) httpSession.getAttribute("dropoffDateTime");
            String location = (String) httpSession.getAttribute("location");

            // Check if required session attributes are present
            if (pickupDateTime == null || dropoffDateTime == null || location == null) {
                return "redirect:/searchByLocation?error=missing_booking_details";
            }

            long days = ChronoUnit.DAYS.between(pickupDateTime, dropoffDateTime) + 1;
            BigDecimal total = car.getPricePerDay().multiply(BigDecimal.valueOf(days));

            // Fetch cities regardless of address
            List<String> cities = wardRepository.findAll().stream()
                    .map(Ward::getCityProvince)
                    .distinct()
                    .collect(Collectors.toList());

            Wallet wallet = user.getWallet();
            BigDecimal balance = wallet.getBalance();

            List<String> imageList = carImageService.getImagesByCarId(car.getCarId());

            model.addAttribute("car", car);
            model.addAttribute("location", location);
            model.addAttribute("user", user);
            model.addAttribute("pickupDateTime", pickupDateTime);
            model.addAttribute("dropoffDateTime", dropoffDateTime);
            model.addAttribute("days", days);
            model.addAttribute("total", total);
            model.addAttribute("balance", balance);
            model.addAttribute("cities", cities);
            model.addAttribute("imageList", imageList);
            model.addAttribute("walletBalance", user.getWallet().getBalance());
            model.addAttribute("fullName", user.getFullName());
            model.addAttribute("role", user.getRole().name()); // Thêm role vào model
            return "booking-form";
        } catch (Exception e) {
            return "redirect:/searchByLocation?error=" + e.getMessage();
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
                options.append("<option value=\"").append(district).append("\">")
                        .append(district).append("</option>");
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
                options.append("<option value=\"").append(ward.getWardCode())
                        .append("\">").append(ward.getWard()).append("</option>");
            }
            return options.toString();
        } catch (Exception e) {
            return "<option value=\"\">Error loading wards</option>";
        }
    }

    // --------------------- CREATE BOOKING (STEP 1) ---------------------
    @PostMapping("/create")
    @Transactional(noRollbackFor = {RuntimeException.class})
    public String createBooking(@RequestParam Long carId,
                                @RequestParam String pickupDateTime,
                                @RequestParam String dropoffDateTime,
                                @RequestParam(required = false) String renterFullName,
                                @RequestParam(required = false) String renterNationalId,
                                @RequestParam(required = false) MultipartFile renterLicense,
                                @RequestParam(required = false) String renterPhone,
                                @RequestParam(required = false) String renterDob,
                                @RequestParam(required = false) String wardCode,
                                @RequestParam(required = false) String renterAddressNumber,
                                @RequestParam(required = false, defaultValue = "false") boolean differentDriver,
                                @RequestParam(required = false) String driverFullName,
                                @RequestParam(required = false) String driverNationalId,
                                @RequestParam(required = false) MultipartFile driverLicense,
                                @RequestParam(required = false) String driverPhone,
                                @RequestParam(required = false) String driverDob,
                                @RequestParam(required = false) String driverWardCode,
                                @RequestParam(required = false) String driverAddressNumber,
                                @RequestParam(required = false) String driverEmail,
                                @RequestParam String paymentMethod,
                                Principal principal,
                                RedirectAttributes redirectAttrs) {
        try {
            LocalDateTime start = LocalDateTime.parse(pickupDateTime);
            LocalDateTime end = LocalDateTime.parse(dropoffDateTime);
            Long userId = userService.findByEmail(principal.getName()).getUserId();
            
            // Create the booking first
            Booking booking = bookingService.createBooking(carId, userId, start, end, paymentMethod);

            // Update renter info if provided
            if (renterFullName != null && !renterFullName.isEmpty()) {
                Ward renterWardEntity = wardRepository.findByWardCode(Integer.parseInt(wardCode))
                        .orElseThrow(() -> new RuntimeException("Renter ward not found"));
                
                Address renterAddress = new Address();
                renterAddress.setWard(renterWardEntity);
                renterAddress.setWardCode(renterWardEntity.getWardCode());
                renterAddress.setAddressNumber(renterAddressNumber);
                renterAddress = addressRepository.save(renterAddress);

                // Update the existing renter
                Renter renter = booking.getRenter();
                renter.setFullName(renterFullName);
                renter.setNationalId(renterNationalId);
                renter.setDrivingLicense(renterLicense.getBytes());
                renter.setPhoneNumber(renterPhone);
                renter.setDateOfBirth(LocalDate.parse(renterDob));
                renter.setAddress(renterAddress);
                renterRepository.save(renter);
            }

            // If driver is different
            if (differentDriver && driverFullName != null && !driverFullName.isEmpty()) {
                Ward driverWardEntity = wardRepository.findByWardCode(Integer.parseInt(driverWardCode))
                        .orElseThrow(() -> new RuntimeException("Ward not found"));

                Address driverAddr = new Address();
                driverAddr.setWard(driverWardEntity);
                driverAddr.setWardCode(driverWardEntity.getWardCode());
                driverAddr.setAddressNumber(driverAddressNumber);
                driverAddr = addressRepository.save(driverAddr);

                Driver driver = new Driver();
                driver.setFullName(driverFullName);
                driver.setNationalId(driverNationalId);
                driver.setDrivingLicense(driverLicense.getBytes());
                driver.setPhoneNumber(driverPhone);
                driver.setDateOfBirth(LocalDate.parse(driverDob));
                driver.setAddress(driverAddr);
                driver.setEmail(driverEmail);
                
                // Save the driver first
                driver = driverRepository.save(driver);
                
                // Then associate it with the booking
                booking.setDriver(driver);
                booking = bookingRepository.save(booking);
            }

            redirectAttrs.addFlashAttribute("booking", booking);
            redirectAttrs.addFlashAttribute("car", booking.getCar());
            redirectAttrs.addFlashAttribute("pickupDateTime", pickupDateTime);
            redirectAttrs.addFlashAttribute("dropoffDateTime", dropoffDateTime);
            redirectAttrs.addFlashAttribute("bookingNumber", booking.getBookingNumber());
            return "redirect:/bookings/create/" + carId + "?bookingSuccess=true";
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttrs.addFlashAttribute("error", "An error occurred while creating the booking: " + e.getMessage());
            return "redirect:/bookings/create/" + carId;
        }
    }

    // --------------------- LIST CUSTOMER'S BOOKINGS ---------------------
    @GetMapping("/myBookingList")
    public String showMyBookings(@RequestParam(defaultValue = "newest") String sort,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "4") int pageSize,
                                 Model model, Authentication authentication) {
        String email = authentication.getName();
        User user = userService.findByEmail(email);

        // list booking with pageable
        Page<Booking> bookingPage = bookingService.getPagedBookingsByUser(user, page, pageSize, sort);
        List<Booking> bookings = bookingPage.getContent();

        int totalPages = bookingPage.getTotalPages();
        page = Math.max(0, Math.min(page, totalPages - 1)); // Đảm bảo page hợp lệ

        // Add wallet balance to the model
        BigDecimal walletBalance = BigDecimal.ZERO;
        if (user.getWallet() != null) {
            walletBalance = user.getWallet().getBalance();
        }
        model.addAttribute("walletBalance", walletBalance);
        model.addAttribute("fullName", user.getFullName());
        model.addAttribute("role", user.getRole().name());
        model.addAttribute("bookings", bookings);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("sort", sort);
        model.addAttribute("totalPrices", calculateTotalPrices(bookings));

        if (bookings.isEmpty()) {
            model.addAttribute("mess", "Bạn chưa có booking nào.");
        }

        return "viewsBookingList";
    }



    // Helper method to calculate total prices for a list of bookings
    private List<BigDecimal> calculateTotalPrices(List<Booking> bookings) {
        return bookings.stream()
                .map(booking -> {
                    if (booking.getCar() == null || booking.getCar().getPricePerDay() == null) {
                        return BigDecimal.ZERO;
                    }
                    long days = ChronoUnit.DAYS.between(booking.getStartDate(), booking.getEndDate())+1;
                    return BigDecimal.valueOf(days).multiply(booking.getCar().getPricePerDay());
                })
                .collect(Collectors.toList());
    }


    // --------------------- CUSTOMER CONFIRM PICK-UP ---------------------
    @PostMapping("/confirmPickup")
    public String confirmPickup(@RequestParam Long bookingId,
                                RedirectAttributes redirectAttrs) {
        try {
            Booking booking = bookingService.confirmPickup(bookingId);
            // This sets booking status => IN_PROGRESS (or ONGOING)
            redirectAttrs.addFlashAttribute("success",
                    "Pickup confirmed! New status: " + booking.getStatus());
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bookings/myBookingList";
    }

    // --------------------- CUSTOMER GIVE RATING ---------------------
    @PostMapping("/giveRating")
    public String giveRating(@RequestParam Long bookingId,
                             @RequestParam int rating,
                             @RequestParam String comments,
                             RedirectAttributes redirectAttrs) {
        try {
            bookingService.giveRating(bookingId, rating, comments);
            redirectAttrs.addFlashAttribute("success", "Rating submitted! Thank you.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bookings/myBookingList";
    }

    // --------------------- VIEW BOOKING DETAILS ---------------------
    @GetMapping("/{bookingId}")
    public String viewBookingDetails(@PathVariable Long bookingId,
                                     Model model,
                                     Principal principal) {
        User currentUser = userService.findByEmail(principal.getName());
        Optional<Booking> bookingOpt = bookingService.getBookingByIdWithDetails(bookingId);

        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            if (!booking.getUser().getUserId().equals(currentUser.getUserId())) {
                return "redirect:/bookings/myBookingList?error=unauthorized";
            }
            model.addAttribute("booking", booking);
            return "booking-form";
        }
        return "redirect:/bookings/myBookingList?error=notfound";
    }

    // --------------------- EDIT BOOKING (IF STATUS ALLOWS) ---------------------
    @GetMapping("/edit/{bookingId}")
    public String showEditBookingForm(@PathVariable Long bookingId, Model model) {
        Booking booking = bookingService.findById(bookingId);
        if (booking == null) {
            throw new RuntimeException("Booking not found with ID: " + bookingId);
        }

        Renter renter = booking.getRenter();
        Driver driver = booking.getDriver();

        List<String> cities = wardRepository.findAll().stream()
                .map(Ward::getCityProvince)
                .distinct()
                .collect(Collectors.toList());
        model.addAttribute("cities", cities);

        model.addAttribute("booking", booking);
        model.addAttribute("renter", renter);
        model.addAttribute("driver", driver != null ? driver : new Driver());
        return "editBooking";
    }

    @PostMapping("/update")
    public String updateBooking(@RequestParam Long bookingId,
                                @RequestParam String renterFullName,
                                @RequestParam String renterNationalId,
                                @RequestParam MultipartFile renterLicense,
                                @RequestParam String renterPhone,
                                @RequestParam String renterDob,
                                @RequestParam(required = false) String renterWardCode,
                                @RequestParam(required = false) String renterAddressNumber,
                                @RequestParam(required = false, defaultValue = "false") boolean differentDriver,
                                @RequestParam(required = false) String driverFullName,
                                @RequestParam(required = false) String driverNationalId,
                                @RequestParam(required = false) MultipartFile driverLicense,
                                @RequestParam(required = false) String driverPhone,
                                @RequestParam(required = false) String driverDob,
                                @RequestParam(required = false) String driverWardCode,
                                @RequestParam(required = false) String driverAddressNumber,
                                RedirectAttributes redirectAttrs) {
        try {
            Booking booking = bookingService.findById(bookingId);
            if (booking == null) {
                throw new RuntimeException("Booking not found with ID: " + bookingId);
            }

            // Update Renter
            Renter renter = booking.getRenter();
            renter.setFullName(renterFullName);
            renter.setNationalId(renterNationalId);
            renter.setDrivingLicense(renterLicense.getBytes());
            renter.setPhoneNumber(renterPhone);
            renter.setDateOfBirth(LocalDate.parse(renterDob));

            if (renterWardCode != null && !renterWardCode.isEmpty()) {
                Ward renterWard = wardRepository.findById(Long.parseLong(renterWardCode))
                        .orElseThrow(() -> new RuntimeException("Ward not found: " + renterWardCode));

                Address renterAddress = renter.getAddress();
                if (renterAddress == null) {
                    renterAddress = new Address();
                }
                renterAddress.setWard(renterWard);
                renterAddress.setAddressNumber(renterAddressNumber);

                renterAddress = addressRepository.save(renterAddress);
                renter.setAddress(renterAddress);
            }

            bookingService.updateRenter(booking.getBookingId(), renter);

            // If different driver
            if (differentDriver && driverFullName != null && !driverFullName.isEmpty()) {
                Driver driver = booking.getDriver() != null ? booking.getDriver() : new Driver();
                driver.setFullName(driverFullName);
                driver.setNationalId(driverNationalId);
                driver.setDrivingLicense(driverLicense.getBytes());
                driver.setPhoneNumber(driverPhone);
                driver.setDateOfBirth(LocalDate.parse(driverDob));

                if (driverWardCode != null && !driverWardCode.isEmpty()) {
                    Ward driverWardEntity = wardRepository.findById(Long.parseLong(driverWardCode))
                            .orElseThrow(() -> new RuntimeException("Ward not found: " + driverWardCode));

                    Address driverAddr = driver.getAddress() != null ? driver.getAddress() : new Address();
                    driverAddr.setWard(driverWardEntity);
                    driverAddr.setAddressNumber(driverAddressNumber);

                    driverAddr = addressRepository.save(driverAddr);
                    driver.setAddress(driverAddr);
                }

                driver = driverRepository.save(driver);
                booking.setDriver(driver);
                bookingRepository.save(booking);
            }

            redirectAttrs.addFlashAttribute("success", "Booking updated successfully!");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bookings/myBookingList";
    }

    // --------------------- CANCEL BOOKING ---------------------
    @PostMapping("/cancel")
    public String cancelBooking(@RequestParam Long bookingId,
                                Principal principal,
                                RedirectAttributes redirectAttrs) {
        try {
            Long userId = userService.findByEmail(principal.getName()).getUserId();

            // Check status
            Booking booking = bookingService.getBooking(bookingId);
            if (booking.getStatus() != Booking.BookingStatus.PENDING_DEPOSIT &&
                    booking.getStatus() != Booking.BookingStatus.CONFIRMED) {
                throw new IllegalStateException(
                        "Booking can only be cancelled when in 'Pending deposit' or 'Confirmed'.");
            }

            Booking cancelledBooking = bookingService.cancelBooking(bookingId, userId);

            // If the booking was already confirmed, refund deposit from Owner->Customer
            if (cancelledBooking.getStatus() == Booking.BookingStatus.CANCELLED) {
                User customer = cancelledBooking.getUser();
                User owner = cancelledBooking.getCar().getOwner();

                // Return deposit to customer
                userService.updateBalance(customer, "REFUND_DEPOSIT",
                        cancelledBooking.getDeposit().toString());
                userService.addNewTransaction(customer, "REFUND_DEPOSIT",
                        cancelledBooking.getDeposit().toString(), cancelledBooking);
                emailService.sendWalletUpdateNotification(customer);
                // Remove deposit from owner
                userService.updateBalance(owner, "PAY_DEPOSIT",
                        cancelledBooking.getDeposit().toString());
                userService.addNewTransaction(owner, "PAY_DEPOSIT",
                        cancelledBooking.getDeposit().toString(), cancelledBooking);
                emailService.sendWalletUpdateNotification(owner);

                emailService.sendBookingCancelledNotification(owner, cancelledBooking.getCar(), LocalDateTime.now());
            }

            redirectAttrs.addFlashAttribute("success", "Booking successfully cancelled");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bookings/myBookingList";
    }

    // --------------------- RETURN CAR (FINAL PAYMENT) ---------------------
    /**
     * Updated to accept an optional finalPaymentMethod param so the user can choose
     * wallet or offline for the remainder. If offline or insufficient wallet => set PENDING_PAYMENT,
     * else => COMPLETED (and do wallet transaction).
     */
    @PostMapping("/returnCar")
    @Transactional
    public String returnCar(@RequestParam Long bookingId,
                            Principal principal,
                            RedirectAttributes redirectAttrs) {
        try {
            User currentUser = userService.findByEmail(principal.getName());
            Booking booking = bookingService.getBooking(bookingId);

            // Verify ownership
            if (!booking.getUser().getUserId().equals(currentUser.getUserId())) {
                throw new IllegalStateException("You can only return cars from your own bookings.");
            }

            // Must be in IN_PROGRESS
            if (booking.getStatus() != Booking.BookingStatus.IN_PROGRESS) {
                throw new IllegalStateException("Only in-progress bookings can be returned.");
            }

            BigDecimal totalCost = booking.getTotalCost();
            BigDecimal deposit = booking.getDeposit();
            BigDecimal walletBalance = currentUser.getWallet().getBalance();

            User owner = booking.getCar().getOwner();

            // Trường hợp 1: Tổng tiền > tiền đặt cọc -> cần thanh toán thêm
            if (totalCost.compareTo(deposit) > 0) {
                BigDecimal remainingAmount = totalCost.subtract(deposit);

                // Kiểm tra số dư ví
                if (walletBalance.compareTo(remainingAmount) < 0) {
                    // Cập nhật trạng thái PENDING_PAYMENT nếu không đủ tiền
                    booking.setStatus(Booking.BookingStatus.PENDING_PAYMENT);
                    bookingRepository.save(booking);

                    redirectAttrs.addFlashAttribute("errorMessage",
                            "Your wallet doesn't have enough balance. Please top-up your wallet and try again.");
                    return "redirect:/bookings/myBookingList";
                }

                // Thanh toán từ khách hàng cho chủ xe
                userService.updateBalance(currentUser, "PAY_REMAINING", remainingAmount.toString());
                userService.addNewTransaction(currentUser, "PAY_REMAINING", remainingAmount.toString(), booking);

                userService.updateBalance(owner, "RECEIVE_PAYMENT", remainingAmount.toString());
                userService.addNewTransaction(owner, "RECEIVE_PAYMENT", remainingAmount.toString(), booking);
            }

            // Trường hợp 2: Tổng tiền < tiền đặt cọc -> hoàn tiền lại cho khách
            else if (totalCost.compareTo(deposit) < 0) {
                BigDecimal refundAmount = deposit.subtract(totalCost);

                // Hoàn tiền từ chủ xe về khách hàng
                userService.updateBalance(owner, "REFUND_EXCESS", refundAmount.toString());
                userService.addNewTransaction(owner, "REFUND_EXCESS",
                        refundAmount.toString(), booking);

                userService.updateBalance(currentUser, "RECEIVE_REFUND", refundAmount.toString());
                userService.addNewTransaction(currentUser, "RECEIVE_REFUND", refundAmount.toString(), booking);
            }

            // Cập nhật trạng thái booking và xe
            booking.setStatus(Booking.BookingStatus.COMPLETED);
            Car car = booking.getCar();
            car.setStatus(Car.CarStatus.AVAILABLE);

            bookingRepository.save(booking);
            carRepository.save(car);

            // Gửi email thông báo cho chủ xe
            emailService.sendCarReturnNotification(owner, booking);

            // ✅ Luôn hiển thị modal đánh giá sau khi trả xe
            redirectAttrs.addFlashAttribute("showRatingModal", bookingId);
            redirectAttrs.addFlashAttribute("successMessage", "Car returned successfully. Please leave a rating!");

            return "redirect:/bookings/myBookingList?t=" + System.currentTimeMillis();

        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMessage",
                    "Error returning car: " + e.getMessage());
            return "redirect:/bookings/myBookingList";
        }
    }



    // -------------------- OWNER FLOW --------------------



    // --------------------- PROCESS DEPOSIT PAYMENT ---------------------
    @PostMapping("/confirmPayment/{carId}")
    public ResponseEntity<String> confirmPayment(@PathVariable Long carId) {
        List<Booking> bookings = bookingRepository.findByCar_CarId(carId);
        if (bookings.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No bookings found for this car.");
        }

        for (Booking booking : bookings) {
            if (booking.getStatus() == Booking.BookingStatus.PENDING_PAYMENT) {
                booking.getCar().setStatus(Car.CarStatus.AVAILABLE);
                booking.setStatus(Booking.BookingStatus.COMPLETED);  // Cập nhật trạng thái
                bookingRepository.save(booking); // Lưu vào DB
            }
        }

        return ResponseEntity.ok("PAYMENT confirmed!");
    }



    // --------------------- OWNER LIST & FLOWS ---------------------
    @GetMapping("/ownerBookings")
    public String listOwnerBookings(Principal principal, Model model) {
        Long ownerId = userService.findByEmail(principal.getName()).getUserId();
        List<Booking> ownerBookings = bookingService.getBookingsForOwner(ownerId);
        model.addAttribute("ownerBookings", ownerBookings);
        return "viewsBookingList";
    }

    @PostMapping("/confirmDeposit/{carId}")
    public ResponseEntity<String> confirmDeposit(@PathVariable Long carId) {
        List<Booking> bookings = bookingRepository.findByCar_CarId(carId);
        if (bookings.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No bookings found for this car.");
        }

        for (Booking booking : bookings) {
            if (booking.getStatus() == Booking.BookingStatus.PENDING_DEPOSIT) {
                booking.getCar().setStatus(Car.CarStatus.BOOKING);
                booking.setStatus(Booking.BookingStatus.CONFIRMED);
                bookingRepository.save(booking);
            }
        }

        return ResponseEntity.ok("Deposit confirmed!");
    }


    @PostMapping("/confirmPayment")
    public String confirmPayment(@RequestParam Long bookingId,
                                 Principal principal,
                                 RedirectAttributes redirectAttrs) {
        try {
            Long ownerId = userService.findByEmail(principal.getName()).getUserId();
            Booking booking = bookingService.getBooking(bookingId);

            // Must be owner's car
            if (!booking.getCar().getOwner().getUserId().equals(ownerId)) {
                throw new IllegalStateException("You can only confirm payments for your own cars.");
            }

            // Must be PENDING_PAYMENT
            if (booking.getStatus() != Booking.BookingStatus.PENDING_PAYMENT) {
                throw new IllegalStateException("This booking is not in 'Pending payment' status.");
            }

            // It's an offline final payment => set COMPLETED
            booking.setStatus(Booking.BookingStatus.COMPLETED);
            bookingRepository.save(booking);

            // record offline final payment
            BigDecimal finalAmount = booking.getTotalCost().subtract(booking.getDeposit());
            User customer = booking.getUser();
            User owner = booking.getCar().getOwner();

            userService.addNewTransaction(customer, "OFFLINE_FINAL_PAYMENT",
                    finalAmount.toString(), booking);
            userService.addNewTransaction(owner, "OFFLINE_PAYMENT_RECEIVED",
                    finalAmount.toString(), booking);

            redirectAttrs.addFlashAttribute("success", "Payment confirmed successfully");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bookings/ownerBookings";
    }

    @PostMapping("/completePayment")
    public String completePayment(@RequestParam Long bookingId,
                                  Principal principal,
                                  RedirectAttributes redirectAttrs) {
        try {
            bookingService.completePayment(bookingId, principal.getName());
            redirectAttrs.addFlashAttribute("mess", "Payment completed successfully!");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("mess", "Error: " + e.getMessage());
        }
        return "redirect:/bookings/myBookingList";
    }

    @GetMapping("/bookings/getStatus")
    @ResponseBody
    public Map<String, String> getBookingStatus(@RequestParam Long carId) {
        // Find the active booking for this car
        Booking booking = bookingService.findActiveBookingByCarId(carId);

        Map<String, String> response = new HashMap<>();
        if (booking != null) {
            response.put("status", booking.getStatus().name());
        } else {
            response.put("status", "NONE");
        }

        return response;
    }

    @PostMapping("/{bookingId}/driver")
    public ResponseEntity<Booking> addDriverToBooking(@PathVariable Long bookingId, @RequestBody Driver driver) {
        try {
            Booking updatedBooking = bookingService.addDriverToBooking(bookingId, driver);
            return ResponseEntity.ok(updatedBooking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{bookingId}/renter")
    public ResponseEntity<Booking> addRenterToBooking(@PathVariable Long bookingId, @RequestBody Renter renter) {
        try {
            Booking updatedBooking = bookingService.addRenterToBooking(bookingId, renter);
            return ResponseEntity.ok(updatedBooking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/api/check-unique")
    @ResponseBody
    public Map<String, Boolean> checkUnique(@RequestParam String field, @RequestParam String value) {
        Map<String, Boolean> response = new HashMap<>();
        boolean exists = false;

        switch (field) {
            case "email":
                exists = userRepository.existsByEmail(value);
                break;
            case "phone":
                exists = userRepository.existsByPhone(value);
                break;
            case "nationalId":
                exists = userRepository.existsByNationalId(value);
                break;
            default:
                throw new IllegalArgumentException("Invalid field: " + field);
        }

        response.put("exists", exists);
        return response;
    }
}
