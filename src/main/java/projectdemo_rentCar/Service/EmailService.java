package projectdemo_rentCar.Service;

import projectdemo_rentCar.Entity.Booking;
import projectdemo_rentCar.Entity.Car;
import projectdemo_rentCar.Entity.User;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final String EMAIL_STYLE =
            "<style>" +
                    "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                    ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                    ".header { color: #2c3e50; border-bottom: 2px solid #3498db; padding-bottom: 10px; }" +
                    ".content { background-color: #f9f9f9; padding: 20px; border-radius: 5px; margin: 20px 0; }" +
                    ".footer { color: #7f8c8d; font-size: 0.9em; margin-top: 20px; }" +
                    "</style>";

    private final JavaMailSender mailSender;
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    public void sendPasswordResetEmail(String email, String resetLink) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("Rent-a-car Password Reset");

            String emailContent =
                    "<html>" +
                            EMAIL_STYLE +
                            "<body>" +
                            "<div class='container'>" +
                            "<h2 class='header'>Password Reset Request</h2>" +
                            "<div class='content'>" +
                            "<p>We have just received a password reset request for " + email + ".</p>" +
                            "<p>Please <a href='" + resetLink + "' style='color: #3498db;'>click here</a> to reset your password.</p>" +
                            "<p>For your security, the link will expire in 24 hours or immediately after you reset your password.</p>" +
                            "</div>" +
                            "<div class='footer'>" +
                            "<p>If you did not request this password reset, please ignore this email.</p>" +
                            "</div>" +
                            "</div>" +
                            "</body>" +
                            "</html>";

            helper.setText(emailContent, true);
            mailSender.send(message);
            log.info("Password reset email sent to: {}", email);
        } catch (Exception e) {
            log.error("Failed to send password reset email: {}", e.getMessage());
        }
    }

    @Async
    public void sendCarBookedNotification(User owner, Car car, LocalDateTime bookingTime) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(owner.getEmail());
            helper.setSubject("Your car has been booked");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String formattedTime = bookingTime.format(formatter);

            String emailContent =
                    "<html>" +
                            EMAIL_STYLE +
                            "<body>" +
                            "<div class='container'>" +
                            "<h2 class='header'>Car Booking Confirmation</h2>" +
                            "<div class='content'>" +
                            "<p>Congratulations! Your car " + car.getBrand() + " " + car.getModel() + " has been booked at " + formattedTime + ".</p>" +
                            "<p>Please go to your wallet to check if the deposit has been paid and go to your car's details page to confirm the deposit.</p>" +
                            "</div>" +
                            "<div class='footer'>" +
                            "<p>Thank you for using our service!</p>" +
                            "</div>" +
                            "</div>" +
                            "</body>" +
                            "</html>";

            helper.setText(emailContent, true);
            mailSender.send(message);
            log.info("Car booked notification sent to owner: {}", owner.getEmail());
        } catch (Exception e) {
            log.error("Failed to send car booked notification: {}", e.getMessage());
        }
    }

    @Async
    public void sendBookingCancelledNotification(User owner, Car car, LocalDateTime cancellationTime) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(owner.getEmail());
            helper.setSubject("A booking with your car has been cancelled");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String formattedTime = cancellationTime.format(formatter);

            String emailContent =
                    "<html>" +
                            EMAIL_STYLE +
                            "<body>" +
                            "<div class='container'>" +
                            "<h2 class='header'>Booking Cancellation Notice</h2>" +
                            "<div class='content'>" +
                            "<p>Please be informed that a booking with your car " + car.getBrand() + " " + car.getModel() + " has been cancelled at " + formattedTime + ".</p>" +
                            "<p>The deposit will be returned to the customer's wallet.</p>" +
                            "</div>" +
                            "<div class='footer'>" +
                            "<p>If you have any questions, please contact our support team.</p>" +
                            "</div>" +
                            "</div>" +
                            "</body>" +
                            "</html>";

            helper.setText(emailContent, true);
            mailSender.send(message);
            log.info("Booking cancellation notification sent to owner: {}", owner.getEmail());
        } catch (Exception e) {
            log.error("Failed to send booking cancellation notification: {}", e.getMessage());
        }
    }

    @Async
    public void sendCarReturnNotification(User owner, Booking booking) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(owner.getEmail());
            helper.setSubject("Your car has been returned");

            Car car = booking.getCar();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String formattedTime = LocalDateTime.now().format(formatter);

            String emailContent =
                    "<html>" +
                            EMAIL_STYLE +
                            "<body>" +
                            "<div class='container'>" +
                            "<h2 class='header'>Car Return Notification</h2>" +
                            "<div class='content'>" +
                            "<p>Please be informed that your car " + car.getBrand() + " " + car.getModel() + " has been returned at " + formattedTime + ".</p>" +
                            "<p>Please go to your wallet to check if the remaining payment has been paid and go to your car's details page to confirm the payment.</p>" +
                            "</div>" +
                            "<div class='footer'>" +
                            "<p>Thank you for using our service!</p>" +
                            "</div>" +
                            "</div>" +
                            "</body>" +
                            "</html>";

            helper.setText(emailContent, true);
            mailSender.send(message);
            log.info("Car return notification sent to owner: {}", owner.getEmail());
        } catch (Exception e) {
            log.error("Failed to send car return notification: {}", e.getMessage());
        }
    }

    @Async
    public void sendWalletUpdateNotification(User user) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(user.getEmail());
            helper.setSubject("There's an update to your wallet");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String formattedTime = LocalDateTime.now().format(formatter);

            String emailContent =
                    "<html>" +
                            EMAIL_STYLE +
                            "<body>" +
                            "<div class='container'>" +
                            "<h2 class='header'>Wallet Update</h2>" +
                            "<div class='content'>" +
                            "<p>Please be informed that your wallet's balance has been updated at " + formattedTime + ".</p>" +
                            "<p>Please go to your wallet and view the transactions for more details.</p>" +
                            "</div>" +
                            "<div class='footer'>" +
                            "<p>Thank you!</p>" +
                            "</div>" +
                            "</div>" +
                            "</body>" +
                            "</html>";

            helper.setText(emailContent, true);
            mailSender.send(message);
            log.info("Wallet update notification sent to user: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send wallet update notification: {}", e.getMessage());
        }
    }
}


