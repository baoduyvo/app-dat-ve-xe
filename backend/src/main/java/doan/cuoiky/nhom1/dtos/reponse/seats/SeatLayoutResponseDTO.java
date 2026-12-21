package doan.cuoiky.nhom1.dtos.reponse.seats;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SeatLayoutResponseDTO {

  private Long tripId;
  private Integer floorCount;
  private List<FloorDTO> floors;

  @Data
  public static class FloorDTO {
    private Integer floorNumber;
    private List<SeatDTO> seats;
  }

  @Data
  public static class SeatDTO {
    private Long seatInstanceId;
    private String seatNumber;
    private String seatType;
    private Integer rowNumber;
    private Integer columnNumber;
    private BigDecimal price;
    private String status;
    private Instant heldUntil;
    private boolean isHeldByMe;
  }
}
