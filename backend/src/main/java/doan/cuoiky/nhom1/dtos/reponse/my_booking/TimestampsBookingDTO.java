package doan.cuoiky.nhom1.dtos.reponse.my_booking;

import java.time.Instant;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimestampsBookingDTO {

  private Instant reservedAt;
  private Instant confirmedAt;
  private Instant cancelledAt;
}
