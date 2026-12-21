package doan.cuoiky.nhom1.dtos.reponse.booking_ticket;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponseDTO {

  private String bookingCode;
  private Long bookingId;
  private List<String> seatNumbers;
  private BigDecimal subtotal;
  private BigDecimal discount;
  private BigDecimal total;
  private Instant expiresAt;
}
