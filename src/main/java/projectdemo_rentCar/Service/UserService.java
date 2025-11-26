package projectdemo_rentCar.Service;

import com.HN25_CPL_PJB_01_G4.com.car_rental.Entity.*;
import com.HN25_CPL_PJB_01_G4.com.car_rental.Repository.*;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import projectdemo_rentCar.Entity.*;
import projectdemo_rentCar.Repository.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AddressRepository addressRepository;
    private final WardRepository wardRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final EmailService emailService;
    // Regex cho email và số điện thoại
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    private static final String PHONE_REGEX = "^\\+?[0-9]{1,3}?[-.●]?[0-9]{1,4}[-.●]?[0-9]{1,4}[-.●]?[0-9]{1,9}$";
    private static final String PASSWORD_REGEX = "^(?=.*[A-Za-z])(?=.*\\d).{7,}$";
    private static final String Nation_REGEX = "^\\d{12}$";
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AddressRepository addressRepository, WardRepository wardRepository,
                       WalletRepository walletRepository, TransactionRepository transactionRepository,
                       @Lazy EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.addressRepository = addressRepository;
        this.wardRepository = wardRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.emailService = emailService;
    }
    private static final Set<String> VALID_PROVINCE_CODES = new HashSet<>();
    static {
        // Add all valid province codes
        VALID_PROVINCE_CODES.add("001"); // Hà Nội
        VALID_PROVINCE_CODES.add("002"); // Hà Giang
        VALID_PROVINCE_CODES.add("004"); // Cao Bằng
        VALID_PROVINCE_CODES.add("006"); // Bắc Kạn
        VALID_PROVINCE_CODES.add("008"); // Tuyên Quang
        VALID_PROVINCE_CODES.add("010"); // Lào Cai
        VALID_PROVINCE_CODES.add("011"); // Điện Biên
        VALID_PROVINCE_CODES.add("012"); // Lai Châu
        VALID_PROVINCE_CODES.add("014"); // Sơn La
        VALID_PROVINCE_CODES.add("015"); // Yên Bái
        VALID_PROVINCE_CODES.add("017"); // Hòa Bình
        VALID_PROVINCE_CODES.add("019"); // Thái Nguyên
        VALID_PROVINCE_CODES.add("020"); // Lạng Sơn
        VALID_PROVINCE_CODES.add("022"); // Quảng Ninh
        VALID_PROVINCE_CODES.add("024"); // Bắc Giang
        VALID_PROVINCE_CODES.add("025"); // Phú Thọ
        VALID_PROVINCE_CODES.add("026"); // Vĩnh Phúc
        VALID_PROVINCE_CODES.add("027"); // Bắc Ninh
        VALID_PROVINCE_CODES.add("030"); // Hải Dương
        VALID_PROVINCE_CODES.add("031"); // Hải Phòng
        VALID_PROVINCE_CODES.add("033"); // Hưng Yên
        VALID_PROVINCE_CODES.add("034"); // Thái Bình
        VALID_PROVINCE_CODES.add("035"); // Hà Nam
        VALID_PROVINCE_CODES.add("036"); // Nam Định
        VALID_PROVINCE_CODES.add("037"); // Ninh Bình
        VALID_PROVINCE_CODES.add("038"); // Thanh Hóa
        VALID_PROVINCE_CODES.add("040"); // Nghệ An
        VALID_PROVINCE_CODES.add("042"); // Hà Tĩnh
        VALID_PROVINCE_CODES.add("044"); // Quảng Bình
        VALID_PROVINCE_CODES.add("045"); // Quảng Trị
        VALID_PROVINCE_CODES.add("046"); // Thừa Thiên Huế
        VALID_PROVINCE_CODES.add("048"); // Đà Nẵng
        VALID_PROVINCE_CODES.add("049"); // Quảng Nam
        VALID_PROVINCE_CODES.add("051"); // Quảng Ngãi
        VALID_PROVINCE_CODES.add("052"); // Bình Định
        VALID_PROVINCE_CODES.add("054"); // Phú Yên
        VALID_PROVINCE_CODES.add("056"); // Khánh Hòa
        VALID_PROVINCE_CODES.add("058"); // Ninh Thuận
        VALID_PROVINCE_CODES.add("060"); // Bình Thuận
        VALID_PROVINCE_CODES.add("062"); // Kon Tum
        VALID_PROVINCE_CODES.add("064"); // Gia Lai
        VALID_PROVINCE_CODES.add("066"); // Đắk Lắk
        VALID_PROVINCE_CODES.add("067"); // Đắk Nông
        VALID_PROVINCE_CODES.add("068"); // Lâm Đồng
        VALID_PROVINCE_CODES.add("070"); // Bình Phước
        VALID_PROVINCE_CODES.add("072"); // Tây Ninh
        VALID_PROVINCE_CODES.add("074"); // Bình Dương
        VALID_PROVINCE_CODES.add("075"); // Đồng Nai
        VALID_PROVINCE_CODES.add("077"); // Bà Rịa - Vũng Tàu
        VALID_PROVINCE_CODES.add("079"); // Hồ Chí Minh
        VALID_PROVINCE_CODES.add("080"); // Long An
        VALID_PROVINCE_CODES.add("082"); // Tiền Giang
        VALID_PROVINCE_CODES.add("083"); // Bến Tre
        VALID_PROVINCE_CODES.add("084"); // Trà Vinh
        VALID_PROVINCE_CODES.add("086"); // Vĩnh Long
        VALID_PROVINCE_CODES.add("087"); // Đồng Tháp
        VALID_PROVINCE_CODES.add("089"); // An Giang
        VALID_PROVINCE_CODES.add("091"); // Kiên Giang
        VALID_PROVINCE_CODES.add("092"); // Cần Thơ
        VALID_PROVINCE_CODES.add("093"); // Hậu Giang
        VALID_PROVINCE_CODES.add("094"); // Sóc Trăng
        VALID_PROVINCE_CODES.add("095"); // Bạc Liêu
        VALID_PROVINCE_CODES.add("096"); // Cà Mau
    }
    // Kiểm tra email có hợp lệ không
    public boolean isEmailValid(String email) {
        return Pattern.matches(EMAIL_REGEX, email);
    }
    public boolean isNationIDValid(String nationID) {
        return Pattern.matches(Nation_REGEX, nationID);
    }

    // Kiểm tra số điện thoại có hợp lệ không
    public boolean isPhoneValid(String phone) {
        return Pattern.matches(PHONE_REGEX, phone);
    }

    //kiểm tra password có hợp lệ không
    public boolean isPasswordValid(String password) {
        return !Pattern.matches(PASSWORD_REGEX, password);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean existsByPhone(String phone) {
        return userRepository.existsByPhone(phone);
    }

    public void registerUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword())); // Mã hóa mật khẩu
        userRepository.save(user);
    }

    public void updateUser(User user, MultipartFile file) throws IOException {
        Optional<User> existingUser = userRepository.findById(user.getUserId());

        if (existingUser.isPresent()) {
            User updatedUser = existingUser.get();

            // Xử lý địa chỉ và ward
            if (user.getAddress() != null) {
                // Create a new address object to avoid detached entity issues
                Address newAddress = new Address();
                newAddress.setAddressNumber(user.getAddress().getAddressNumber());
                
                // Find and set the ward
                if (user.getAddress().getWardCode() != null) {
                    Ward ward = wardRepository.findByWardCode(user.getAddress().getWardCode())
                            .orElseThrow(() -> new IllegalArgumentException("Ward không tồn tại trong database!"));
                    newAddress.setWard(ward);
                    newAddress.setWardCode(ward.getWardCode());
                }
                
                // Save the new address
                Address savedAddress = addressRepository.save(newAddress);
                updatedUser.setAddress(savedAddress);
            }

            // Cập nhật thông tin user
            updatedUser.setFullName(user.getFullName());
            updatedUser.setDob(user.getDob());
            updatedUser.setPhone(user.getPhone());
            updatedUser.setEmail(user.getEmail());
            updatedUser.setNationalId(user.getNationalId());

            // Chỉ cập nhật ảnh nếu có tải lên file mới
            if (file != null && !file.isEmpty()) {
                updatedUser.setDrivingLicense(file.getBytes());
            }

            // Cập nhật thời gian
            updatedUser.setUpdatedAt(LocalDateTime.now());

            userRepository.save(updatedUser);
        } else {
            throw new IllegalArgumentException("User không tồn tại!");
        }
    }

    public boolean changePassword(Long userId, User.ChangePasswordDTO dto) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty()) {
            return false;
        }
        User user = optionalUser.get();
        // Kiểm tra xác nhận mật khẩu mới
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirmation do not match");
        }

        // Cập nhật mật khẩu mới
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
        return true;
    }

    public User findByEmail(String email) {
        Optional<User> user = userRepository.findByEmail(email);
        return user.orElse(null);
    }

    // 💾 Lưu User (Dùng khi đặt lại mật khẩu)
    public void save(User user) {
        userRepository.save(user);
    }

    public Wallet getBalanceWallet(User user) {
        return walletRepository.findWalletByUser_UserId(user.getUserId());
    }

    public Page<Transaction> getTransaction(User user, Pageable pageable) {
        return transactionRepository.findTransactionByWallet_User_UserId(user.getUserId(), pageable);
    }

    public Page<Transaction> getTransactionsBetweenDates(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        return transactionRepository.findByCreatedAtBetween(start, end, pageable);
    }

    public void updateBalance(User user, String transactionType, String amount) {
        Wallet wallet = getBalanceWallet(user);
        BigDecimal currentBalance = wallet.getBalance();
        BigDecimal transactionAmount;

        // Process "ALL" value
        if (amount != null && amount.trim().equalsIgnoreCase("ALL")) {
            transactionAmount = currentBalance;
        } else {
            try {
                assert amount != null;
                transactionAmount = new BigDecimal(amount);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Số tiền không hợp lệ: " + amount);
            }
        }

        // Transactions that decrease the balance (money out)
        if (transactionType.equals("WITHDRAWAL") ||
                transactionType.equals("PAY_DEPOSIT") ||
                transactionType.equals("PAY_REMAINING") ||
                transactionType.equals("OFFSET_FINAL_PAYMENT") ||
                transactionType.equals("REFUND_EXCESS")) {

            // Check sufficient funds - throw our custom exception
            if (currentBalance.compareTo(transactionAmount) < 0) {
                throw new InsufficientBalanceException(
                        "Số dư không đủ để thực hiện giao dịch " + transactionType +
                                ". Số dư hiện tại: " + formatAmount(currentBalance) + " VND, " +
                                "Số tiền cần: " + formatAmount(transactionAmount) + " VND."
                );
            }
            wallet.setBalance(currentBalance.subtract(transactionAmount));
        }
        // Transactions that increase the balance (money in)
        else if (transactionType.equals("TOP_UP") ||
                transactionType.equals("RECEIVE_DEPOSIT") ||
                transactionType.equals("RECEIVE_PAYMENT") ||
                transactionType.equals("REFUND_DEPOSIT") ||
                transactionType.equals("RECEIVE_REFUND")) {

            wallet.setBalance(currentBalance.add(transactionAmount));
        }
        // Unknown transaction type
        else {
            throw new IllegalArgumentException("Unknown transaction type: " + transactionType);
        }

        walletRepository.save(wallet);
        emailService.sendWalletUpdateNotification(user);
    }

    // Add helper method for consistent formatting
    private String formatAmount(BigDecimal amount) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(amount);
    }

    public void addNewTransaction(User user, String transactionType, String amount, Booking updatedBooking) {
        Transaction transaction = new Transaction();
        Wallet wallet = getBalanceWallet(user);
        // Set status to COMPLETED (or adjust if needed)
        Transaction.Status status = Transaction.Status.COMPLETED;
        try {
            // Convert transactionType string to enum
            Transaction.TransactionType type = Transaction.TransactionType.valueOf(transactionType);
            BigDecimal currentBalance = wallet.getBalance();

            // Xử lý amount, nếu là "ALL" thì lấy toàn bộ số dư
            BigDecimal transactionAmount = amount.equalsIgnoreCase("ALL") ? currentBalance : new BigDecimal(amount);


            // For deposit and rental payment transactions, record the booking if provided.
            if (updatedBooking != null) {
                transaction.setBooking(updatedBooking);
            }
            transaction.setTransactionType(type);
            transaction.setStatus(status);
            transaction.setAmount(transactionAmount);
            transaction.setWallet(wallet);
            transaction.setCreatedAt(LocalDateTime.now());
            transactionRepository.save(transaction);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid transaction type: " + transactionType);
        }
    }

    /**
     * Checks if a user's profile is complete enough to book a car
     * @param user The user to check
     * @return true if profile is complete, false otherwise
     */
    public boolean isProfileComplete(User user) {
        // Check for required fields
        if (user.getFullName() == null || user.getFullName().trim().isEmpty()) {
            return false;
        }
        
        if (user.getDob() == null) {
            return false;
        }
        
        if (user.getPhone() == null || user.getPhone().trim().isEmpty()) {
            return false;
        }
        
        if (user.getNationalId() == null || user.getNationalId().trim().isEmpty()) {
            return false;
        }
        
        // Check for address
        if (user.getAddress() == null || 
            user.getAddress().getAddressNumber() == null || 
            user.getAddress().getAddressNumber().trim().isEmpty() ||
            user.getAddress().getWard() == null) {
            return false;
        }
        
        // Check for driving license (if required)
        if (user.getDrivingLicense() == null || user.getDrivingLicense().length == 0) {
            return false;
        }
        
        return true;
    }

    public static class InsufficientBalanceException extends RuntimeException {
        public InsufficientBalanceException(String message) {
            super(message);
        }
    }

}