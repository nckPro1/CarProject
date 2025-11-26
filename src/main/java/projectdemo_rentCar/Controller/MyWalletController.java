package projectdemo_rentCar.Controller;

import projectdemo_rentCar.Entity.Booking;
import projectdemo_rentCar.Entity.Transaction;
import projectdemo_rentCar.Entity.User;
import projectdemo_rentCar.Entity.Wallet;
import projectdemo_rentCar.Repository.UserRepository;
import projectdemo_rentCar.Service.UserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.text.DecimalFormat;
@Controller

public class MyWalletController {
    private final UserService userService;
    private final UserRepository userRepository;

    public MyWalletController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @GetMapping("/myWallet")
    public String myWallet(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "5") int size,
                           Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof UserDetails userDetails) {
            User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);

            if (user != null) {
                Wallet wallet = userService.getBalanceWallet(user);
                Page<Transaction> transactionPage;

                if (fromDate != null && toDate != null) {
                    transactionPage = userService.getTransactionsBetweenDates(fromDate.atStartOfDay(), toDate.atTime(23, 59), PageRequest.of(page, size));
                } else {
                    transactionPage = userService.getTransaction(user, PageRequest.of(page, size));
                }

                model.addAttribute("fullName", user.getFullName());
                model.addAttribute("role", user.getRole().name());
                model.addAttribute("user", user);
                model.addAttribute("walletBalance", formatAmount(wallet.getBalance()));
                model.addAttribute("wallet",wallet);
                model.addAttribute("transactions", transactionPage.getContent());
                model.addAttribute("currentPage", page);
                model.addAttribute("pageSize", size);

                model.addAttribute("totalPages", transactionPage.getTotalPages());
                model.addAttribute("fromDate", fromDate);
                model.addAttribute("toDate", toDate);
            }
        }
        return "wallet";
    }

    @PostMapping("/updateWallet")
    public String updateWallet(@RequestParam String transactionType,
                               @RequestParam String amount,
                               @AuthenticationPrincipal User user,
                               RedirectAttributes redirectAttributes) {
        try {
            Booking booking = null;
            BigDecimal zero = BigDecimal.ZERO;
            BigDecimal balance = userService.getBalanceWallet(user).getBalance();
            BigDecimal amountValue;
            
            // Convert amount string to BigDecimal
            if ("ALL".equalsIgnoreCase(amount)) {
                amountValue = balance;
            } else {
                try {
                    amountValue = new BigDecimal(amount);
                } catch (NumberFormatException e) {
                    redirectAttributes.addFlashAttribute("error", "Invalid amount!");
                    return "redirect:/myWallet";
                }
            }

            // Check for zero balance withdrawal
            if (balance.compareTo(zero) == 0 && transactionType.equals("WITHDRAWAL")) {
                redirectAttributes.addFlashAttribute("error", "Your wallet balance is 0. Please add funds first!");
                return "redirect:/myWallet";
            }
            
            // Extra validation for withdrawal amount
            if (transactionType.equals("WITHDRAWAL") && amountValue.compareTo(balance) > 0) {
                redirectAttributes.addFlashAttribute("error", "Insufficient balance! You can withdraw up to " + 
                    formatAmount(balance) + " VND.");
                return "redirect:/myWallet";
            }

            // Perform transaction
            userService.addNewTransaction(user, transactionType.trim().toUpperCase(), amount, booking);
            userService.updateBalance(user, transactionType, amount);
            
            // Specific success messages based on transaction type
            if (transactionType.equals("WITHDRAWAL")) {
                redirectAttributes.addFlashAttribute("success", "Withdrawal successful! Withdrawn " + 
                    formatAmount(amountValue) + " VND from your wallet.");
            } else if (transactionType.equals("TOP_UP")) {
                redirectAttributes.addFlashAttribute("success", "Top-up successful! Added " + 
                    formatAmount(amountValue) + " VND to your wallet.");
            } else {
                redirectAttributes.addFlashAttribute("success", "Transaction successful!");
            }
        } catch (UserService.InsufficientBalanceException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "An error occurred: " + e.getMessage());
        }
        return "redirect:/myWallet";
    }

    // Add helper method for consistent formatting
    private String formatAmount(BigDecimal amount) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(amount);
    }
}
