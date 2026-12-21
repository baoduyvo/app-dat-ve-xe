package doan.cuoiky.nhom1.dtos.request.my_booking;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelMyBookingRequestDTO {

  private String reason;

  private String description;
}
