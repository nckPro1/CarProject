package projectdemo_rentCar.Service;

import com.HN25_CPL_PJB_01_G4.com.car_rental.Entity.*;
import com.HN25_CPL_PJB_01_G4.com.car_rental.Repository.*;
import projectdemo_rentCar.Entity.*;
import projectdemo_rentCar.Entity.Booking.BookingStatus;
import projectdemo_rentCar.Entity.Car.CarStatus;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import projectdemo_rentCar.Repository.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final RenterRepository renterRepository;
    private final DriverRepository driverRepository;
    private final WardRepository wardRepository;
    private final AddressRepository addressRepository;
    private final UserService userService;


    public BookingService(
            BookingRepository bookingRepository,
            CarRepository carRepository,
            UserRepository userRepository,
            RenterRepository renterRepository,
            DriverRepository driverRepository,
            WardRepository wardRepository,
            AddressRepository addressRepository,
            UserService userService) {
        this.bookingRepository = bookingRepository;
        this.carRepository = carRepository;
        this.userRepository = userRepository;
        this.renterRepository = renterRepository;
        this.driverRepository = driverRepository;
        this.wardRepository = wardRepository;
        this.addressRepository = addressRepository;
        this.userService = userService;
    }

    public Page<Booking> getPagedBookingsByUser(User user, int page, int pageSize, String sort) {
        Sort sortOrder = sort.equals("latest") ? Sort.by("createdAt").ascending()
                : Sort.by("createdAt").descending();
        Pageable pageable = PageRequest.of(page, pageSize, sortOrder);
        return bookingRepository.findByUser(user, pageable);
    }

    public List<Booking> getBookingsByUser(User user) {
        // This ensures Car + images are loaded
        return bookingRepository.findByUserWithCarImages(user);
    }

    // Trong BookingService.java
    public Booking createBooking(Long carId, Long userId,
                                 LocalDateTime start,
                                 LocalDateTime end,
                                 String paymentMethod) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Car not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getRole() != User.Role.CUSTOMER) {
            throw new IllegalStateException("Only customers can book cars.");
        }

        // Validate dates
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        LocalDate startDate = start.toLocalDate();
        LocalDate endDate = end.toLocalDate();

        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates are required");
        }
        if (startDate.isBefore(today)) {
            throw new IllegalArgumentException("Start date must be today or in the future");
        }
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be after start date");
        }

        // Calculate number of days
        long days = Duration.between(start, end).toDays() + 1;
        if (days < 1) {
            days = 1;
        }

        // Create a new renter for each booking
        Renter renter = Renter.builder()
                .fullName(user.getFullName())
                .phoneNumber(user.getPhone())
                .dateOfBirth(user.getDob())
                .address(user.getAddress())
                .user(user)
                .nationalId(user.getNationalId())
                .drivingLicense(user.getDrivingLicense())
                .email(user.getEmail())
                .build();
        renter = renterRepository.save(renter);

        Booking booking = new Booking();
        booking.setCar(car);
        booking.setUser(user);
        booking.setRenter(renter); // Set the renter
        booking.setStartDate(start);
        booking.setEndDate(end);
        booking.setPricePerDay(car.getPricePerDay());
        booking.setDeposit(car.getDeposit());
        BigDecimal totalCost = car.getPricePerDay().multiply(BigDecimal.valueOf(days));
        booking.setTotalCost(totalCost);
        booking.setStatus(BookingStatus.PENDING_DEPOSIT);  // Set initial status

        // Convert payment method string to enum
        Booking.PaymentMethod paymentMethodEnum;
        switch (paymentMethod.toLowerCase()) {
            case "wallet":
                paymentMethodEnum = Booking.PaymentMethod.MY_WALLET;
                break;
            case "cash":
                paymentMethodEnum = Booking.PaymentMethod.CASH;
                break;
            case "bank_transfer":
                paymentMethodEnum = Booking.PaymentMethod.BANK_TRANSFER;
                break;
            default:
                throw new IllegalArgumentException("Invalid payment method: " + paymentMethod);
        }
        booking.setPaymentMethod(paymentMethodEnum);

        booking = bookingRepository.save(booking);
        // Xử lý phương thức thanh toán
        if ("wallet".equals(paymentMethod)) {


            // Trừ tiền đặt cọc từ ví khách hàng
            userService.updateBalance(user, "PAY_DEPOSIT", booking.getDeposit().toString());
            userService.addNewTransaction(user, "PAY_DEPOSIT", booking.getDeposit().toString(), booking);

            // Cộng tiền đặt cọc cho chủ xe
            User owner = car.getOwner();
            userService.updateBalance(owner, "RECEIVE_DEPOSIT", booking.getDeposit().toString());
            userService.addNewTransaction(owner, "RECEIVE_DEPOSIT", booking.getDeposit().toString(), booking);

            // Cập nhật trạng thái Booking
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setPaymentMethod(Booking.PaymentMethod.MY_WALLET);
            car.setStatus(CarStatus.BOOKING);
        } else if ("cash".equals(paymentMethod)) {
            booking.setStatus(BookingStatus.PENDING_DEPOSIT);
            booking.setPaymentMethod(Booking.PaymentMethod.CASH);
            car.setStatus(CarStatus.AVAILABLE);
        } else if ("bank_transfer".equals(paymentMethod)) {
            booking.setStatus(BookingStatus.PENDING_DEPOSIT);
            booking.setPaymentMethod(Booking.PaymentMethod.BANK_TRANSFER);
            car.setStatus(CarStatus.AVAILABLE);
        } else {
            throw new IllegalArgumentException("Invalid payment method");
        }

        // Tạo Booking Number
        String bookingNumber = start.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" + booking.getBookingId();
        booking.setBookingNumber(bookingNumber);

        return bookingRepository.save(booking);
    }

    public double getAverageRatingByCarId(Long carId) {
        Double avgRating = bookingRepository.getAverageRatingByCarId(carId);
        return avgRating != null ? avgRating : 0.0; // Trả về 0 nếu không có rating
    }

    public Booking getBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
    }

    public List<Booking> getBookingsForOwner(Long ownerId) {
        return bookingRepository.findAll().stream()
                .filter(b -> b.getCar().getOwner().getUserId().equals(ownerId))
                .collect(Collectors.toList());
    }

    public void confirmDeposit(Long bookingId, Long ownerId) {
        Booking booking = getBooking(bookingId);
        if (!booking.getCar().getOwner().getUserId().equals(ownerId)) {
            throw new IllegalStateException("Only car owner can confirm deposit.");
        }
        if (booking.getStatus() != BookingStatus.PENDING_DEPOSIT) {
            throw new IllegalStateException("Booking must be PENDING to confirm deposit.");
        }

        // Process deposit payment
        User customer = booking.getUser();
        User owner = booking.getCar().getOwner();
        BigDecimal depositAmount = booking.getDeposit();

        // Deduct deposit from customer's wallet
        userService.updateBalance(customer, "PAY_DEPOSIT", depositAmount.toString());
        userService.addNewTransaction(customer, "PAY_DEPOSIT", depositAmount.toString(), booking);

        // Credit deposit to owner's wallet
        userService.updateBalance(owner, "RECEIVE_DEPOSIT", depositAmount.toString());
        userService.addNewTransaction(owner, "RECEIVE_DEPOSIT", depositAmount.toString(), booking);

        // Update booking status
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);
    }

    // if deposit > total, status move to complete, money will be refunded to the
    // customer
    // else, status will be move to pending payment
    // if payment method = cash / bank transfer -> status = pending payment

    public Booking confirmPickup(Long bookingId) {
        Booking booking = getBooking(bookingId);
        // Ensure the booking is in a state where pickup is allowed,
        // e.g., it should be either in DEPOSIT_PAID or CONFIRMED status.
        if (booking.getStatus() != Booking.BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot confirm pickup unless booking is in CONFIRMED status.");
        }
        booking.setStatus(BookingStatus.IN_PROGRESS);
        return bookingRepository.save(booking);
    }

    public void giveRating(Long bookingId, int rating, String comments) {
        Booking booking = getBooking(bookingId);
        // Allow rating only if the booking is complete
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new IllegalStateException("Can only rate a completed booking.");
        }
        booking.setRating(rating);
        booking.setComments(comments);
        bookingRepository.save(booking);
    }

    public Booking addDriverToBooking(Long bookingId, Driver driver) {
        Booking booking = getBooking(bookingId);
        booking.setDriver(driver);
        return bookingRepository.save(booking);
    }

    public Booking addRenterToBooking(Long bookingId, Renter renter) {
        Booking booking = getBooking(bookingId);
        booking.setRenter(renter);
        return bookingRepository.save(booking);
    }

    public Optional<Booking> getBookingByIdWithDetails(Long bookingId) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);

        // If booking exists, initialize lazy collections to prevent
        // LazyInitializationException
        bookingOpt.ifPresent(booking -> {
            Hibernate.initialize(booking.getCar());
            Hibernate.initialize(booking.getCar().getImages());
            // Initialize any other needed associations
        });

        return bookingOpt;
    }

    @Transactional
    public Booking findById(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));

        // Ép Hibernate load dữ liệu tránh LazyInitializationException
        if (booking.getRenter() != null && booking.getRenter().getAddress() != null) {
            booking.getRenter().getAddress().getWard().getWard(); // Force load
        }
        if (booking.getDriver() != null && booking.getDriver().getAddress() != null) {
            booking.getDriver().getAddress().getWard().getWard(); // Force load
        }

        return booking;
    }

    @Transactional
    public void updateRenter(Long bookingId, Renter updatedRenter) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        Renter renter = booking.getRenter();
        renter.setFullName(updatedRenter.getFullName());
        renter.setNationalId(updatedRenter.getNationalId());
        renter.setDrivingLicense(updatedRenter.getDrivingLicense());
        renter.setPhoneNumber(updatedRenter.getPhoneNumber());
        renter.setDateOfBirth(updatedRenter.getDateOfBirth());

        if (updatedRenter.getAddress() != null) {
            Address address = renter.getAddress(); // Lấy địa chỉ cũ

            if (address == null) { // Nếu renter chưa có địa chỉ, tạo mới
                address = new Address();
            }

            // Gán thông tin mới cho Address
            address.setWard(updatedRenter.getAddress().getWard());
            address.setAddressNumber(updatedRenter.getAddress().getAddressNumber());

            // Lưu Address vào DB trước (chắc chắn có ID)
            address = addressRepository.save(address);

            // Gán lại Address cho renter
            renter.setAddress(address);
        }

        // Cuối cùng, lưu renter
        renterRepository.save(renter);
    }

    public Booking cancelBooking(Long bookingId, Long userId) {
        Booking booking = getBooking(bookingId);

        // Check if the user owns this booking
        if (!booking.getUser().getUserId().equals(userId)) {
            throw new IllegalStateException("You can only cancel your own bookings.");
        }

        // Check if the booking is already cancelled or completed
        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a booking that is already cancelled or completed.");
        }

        // Update the booking status
        booking.setStatus(BookingStatus.CANCELLED);

        // Set the car back to available
        Car car = booking.getCar();
        car.setStatus(Car.CarStatus.AVAILABLE);
        carRepository.save(car);

        // Save and return the updated booking
        return bookingRepository.save(booking);
    }

    public void completePayment(Long bookingId, String userEmail) {
        // Implement the logic for completing the payment
        // Example: Update booking status, process payment, etc.
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));
        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new IllegalStateException("User is not authorized to complete this payment.");
        }
        booking.setStatus(Booking.BookingStatus.COMPLETED);
        bookingRepository.save(booking);
    }

    public Booking findActiveBookingByCarId(Long carId) {
        List<Booking.BookingStatus> activeStatuses = List.of(
                Booking.BookingStatus.PENDING_DEPOSIT,
                Booking.BookingStatus.CONFIRMED,
                Booking.BookingStatus.IN_PROGRESS
        );

        // Use a simpler query approach since the method is missing
        return bookingRepository.findAll().stream()
                .filter(booking -> booking.getCar().getCarId().equals(carId)
                        && activeStatuses.contains(booking.getStatus()))
                .findFirst()
                .orElse(null);
    }

}
