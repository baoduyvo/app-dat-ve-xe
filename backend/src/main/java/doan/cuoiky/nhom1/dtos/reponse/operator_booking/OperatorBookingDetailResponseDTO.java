package doan.cuoiky.nhom1.dtos.reponse.operator_booking;

import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperatorBookingDetailResponseDTO {

  private Long id;
  private String bookingCode;

  // Passenger info
  private String passengerName;
  private String passengerPhone;
  private String passengerEmail;

  // Trip info
  private Long tripId;
  private String routeName;
  private String departureLocation;
  private String arrivalLocation;
  private String departureTime;
  private String arrivalTime;

  // Vehicle info
  private String vehicleType;
  private String licensePlate;

  // Booking details
  private Integer totalSeats;
  private List<String> seatNumbers;
  private Long subtotal;
  private Long discountAmount;
  private Long totalPrice;

  // Status
  private String status;
  private String paymentStatus;

  // Pickup/Dropoff points
  private String pickupPointName;
  private String pickupPointAddress;

  private String dropoffPointName;
  private String dropoffPointAddress;

  // Timestamps
  private String reservedAt;
  private String confirmedAt;
  private String cancelledAt;
  private String expiresAt;

  // Notes
  private String notes;

  // Payment info
  private List<PaymentInfoDTO> payments;

  // Refund info (if any)
  private RefundInfoDTO refund;
}
