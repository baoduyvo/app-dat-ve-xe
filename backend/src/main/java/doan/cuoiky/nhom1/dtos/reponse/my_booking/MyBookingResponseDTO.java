package doan.cuoiky.nhom1.dtos.reponse.my_booking;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MyBookingResponseDTO {

  // Booking info
  private Long bookingId;
  private String bookingCode;
  private String bookingStatus;
  private String paymentStatus;

  // Trip info
  private String operatorName;
  private String operatorLogoUrl;
  private String fromProvince;
  private String toProvince;

  private String departureTime; // "07:30"
  private String departureDate; // "15/11/2025"
  private Instant departureDateTime;

  private PickupBookingDTO pickup;
  private DropoffBookingDTO dropoff;

  // Booking details
  private String seats; // "A01, A02"
  private Integer totalSeats;

  private BigDecimal totalPrice;
  private BigDecimal subtotal;
  private BigDecimal discountAmount;

  // Tickets (for detail view)
  private List<TicketItemDTO> tickets;
  // Passenger info
  private PassengerBookingDTO passenger;
  // Timestamps
  private TimestampsBookingDTO timestamps;

  private String notes;
}
