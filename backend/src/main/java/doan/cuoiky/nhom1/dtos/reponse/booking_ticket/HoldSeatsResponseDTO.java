package doan.cuoiky.nhom1.dtos.reponse.booking_ticket;

import java.time.Instant;
import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HoldSeatsResponseDTO {

  /** Thời điểm kết thúc hold ghế */
  private Instant heldUntil;

  /** Thời gian còn lại (seconds) mà ghế còn được giữ */
  private long expiresInSeconds;

  private List<String> seats;
}
