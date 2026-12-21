package doan.cuoiky.nhom1.dtos.reponse.my_booking;

import java.time.Instant;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketItemDTO {

  private Long ticketId;
  private String ticketCode;
  private String ticketUuid;

  private String seatNumber;
  private String qrCodeData;
  private String qrCodeImageUrl;

  private Boolean isUsed;
  private Instant usedAt;
  private Instant issuedAt;
}
