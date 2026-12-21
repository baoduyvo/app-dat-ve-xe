package doan.cuoiky.nhom1.dtos.reponse.trip;

import com.fasterxml.jackson.annotation.JsonInclude;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorResponseDTO;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TripResponseDTO {
  private TripResponse trip;
  private OperatorResponseDTO.OperatorResponse operator;

  @Data
  public static class TripResponse {

    private UUID uuid;
    private Long id;
    private String tripCode;
    private Date departureTime;
    private Date arrivalTime;
    private BigDecimal basePrice;
    private Integer totalSeats;
    private Integer availableSeats;
    private String status;
    private Boolean published;
  }

  @Data
  public static class TripProjectionResponse {

    private String from; // "Hà Nội" hoặc "TP. Hồ Chí Minh"
    private String to; // "Đà Lạt"

    // Trip info
    private Long tripId;
    private String tripUuid;
    private Instant departureDate;
    private String departureTime; // "07:30"
    private String duration; // "7h 30m"
    private String arrivalTime; // "15:00"
    private BigDecimal price; // 280000
    private Integer availableSeats;

    // Operator (Bus company)
    private String operatorsId;
    private String operatorsName; // "Phương Trang"
    private String operatorsLogoUrl;
    private String operatorsDescription;

    // Vehicle info
    private String vehicleType;
  }
}
