package doan.cuoiky.nhom1.dtos.reponse.operator;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OperatorSettingResponseDTO {
  private SettingResponse setting;
  private OperatorResponseDTO.OperatorResponse operator;

  @Data
  public static class SettingResponse {
    private UUID uuid;
    private Long id;
    private Integer cancellationHoursBefore;
    private BigDecimal refundPercentage;
    private Integer bookingBufferMinutes;
    private BigDecimal commissionPercentage;
    private Boolean isAutoConfirmBooking;
    private Boolean isAllowSeatSelection;
  }
}
