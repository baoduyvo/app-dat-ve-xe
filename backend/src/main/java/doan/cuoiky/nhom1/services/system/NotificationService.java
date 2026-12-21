package doan.cuoiky.nhom1.services.system;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.dao.entities.group9.Notification;
import doan.cuoiky.nhom1.dao.repositories.NotificationRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

  private final NotificationRepository notificationRepo;

  public void sendBookingConfirmed(Booking booking) {
    Notification n =
        Notification.builder()
            .user(booking.getUser())
            .type("BOOKING_CONFIRMED")
            .title("Đặt vé thành công")
            .message("Booking " + booking.getBookingCode() + " đã được xác nhận")
            .sendAt(Instant.now())
            .isRead(false)
            .build();

    notificationRepo.save(n);
  }

  public void sendPaymentFailed(Booking booking) {
    Notification n =
        Notification.builder()
            .user(booking.getUser())
            .type("PAYMENT_FAILED")
            .title("Thanh toán thất bại")
            .message("Booking " + booking.getBookingCode() + " thanh toán thất bại")
            .sendAt(Instant.now())
            .isRead(false)
            .build();

    notificationRepo.save(n);
  }

  public void sendRefundRequested(Refund refund) {
    log.info("Sending refund request notification to admin for refund ID: {}", refund.getId());
    // Implement email/SMS/push notification to admin
    // Email template: "New refund request for booking {bookingCode}"
  }

  public void sendRefundCompleted(Refund refund) {
    log.info("Sending refund completed notification for refund ID: {}", refund.getId());
    // Send to user
    // Email template: "Your refund of {amount} has been processed successfully"
  }

  public void sendRefundRejected(Refund refund) {
    log.info("Sending refund rejected notification for refund ID: {}", refund.getId());
    // Send to user
    // Email template: "Your refund request has been rejected. Reason: {reason}"
  }

  public void sendRefundFailed(Refund refund) {
    log.info("Sending refund failed notification for refund ID: {}", refund.getId());
    // Send to user and admin
    // Email template: "Refund processing failed. Please contact support."
  }

  public void sendBookingCancelled(Booking booking) {
    log.info("Sending booking cancellation notification for booking ID: {}", booking.getId());
    // Email template: "Your booking {bookingCode} has been cancelled"
    // Include trip details, cancellation policy, etc.
  }
}
