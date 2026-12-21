package doan.cuoiky.nhom1.dtos.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatStatusUpdateMessage {

  private Long tripId;
  private String seatNumber;
  private String status; // AVAILABLE, HELD, BOOKED, DISABLED
  private String heldByEmail; // null nếu không phải HELD
  private String heldUntil; // ISO timestamp
  private String messageType; // SEAT_HELD, SEAT_RELEASED, SEAT_BOOKED
}
