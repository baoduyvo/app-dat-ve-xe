package doan.cuoiky.nhom1.dtos.reponse.my_booking;

import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelMyBookingResponseDTO {

  private Long bookingId;
  private BigDecimal refundAmount;
  private BigDecimal cancellationFee;
  private BookingStatus status;
}
