package doan.cuoiky.nhom1.dtos.request.booking_ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookingRequestDTO {

  @NotNull private Long tripId;

  @NotNull private List<String> seatNumbers;

  @NotNull private Long pickupPointId;

  @NotNull private Long dropoffPointId;

  @NotBlank private String passengerName;

  @NotBlank private String passengerPhone;

  @NotBlank private String passengerEmail;

  private String promotionCode;
}
