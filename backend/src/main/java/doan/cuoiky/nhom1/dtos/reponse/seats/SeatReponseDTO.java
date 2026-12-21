package doan.cuoiky.nhom1.dtos.reponse.seats;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SeatReponseDTO {
  private SeatReponse seat;

  @Data
  public static class SeatReponse {
    private UUID uuid;
    private Long id;
    private String seatNumber;
    private String seatType;
    private Integer floorNumber;
    private Integer rowNumber;
    private Integer columnNumber;
    private BigDecimal priceMultiplier;
    private Boolean isAvailable;
  }
}
