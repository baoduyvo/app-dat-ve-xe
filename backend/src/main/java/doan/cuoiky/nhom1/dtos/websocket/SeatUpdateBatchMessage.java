package doan.cuoiky.nhom1.dtos.websocket;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatUpdateBatchMessage {

  private Long tripId;
  private List<SeatStatusUpdateMessage> seats;
  private String action; // HOLD, RELEASE, BOOK
}
