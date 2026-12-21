package doan.cuoiky.nhom1.dtos.reponse.operator_booking;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperatorBookingListResponseDTO {

  private Long id;
  private String bookingCode;

  // Passenger info
  private String passengerName;
  private String passengerPhone;
  private String passengerEmail;

  // Trip info
  private Long tripId;
  private String routeName;
  private String departureTime;
  private String arrivalTime;

  // Booking details
  private Integer totalSeats;
  private String seatNumbers; // "A1, A2, A3"
  private Long totalPrice;

  // Status
  private String status;
  private String paymentStatus;

  // Pickup/Dropoff points
  private String pickupPointName;
  private String dropoffPointName;

  // Timestamps
  private String reservedAt;
  private String confirmedAt;
}
