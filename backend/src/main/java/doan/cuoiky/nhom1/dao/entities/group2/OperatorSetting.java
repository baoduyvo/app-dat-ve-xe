package doan.cuoiky.nhom1.dao.entities.group2;

import com.fasterxml.jackson.annotation.JsonIgnore;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "operator_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(
    name = "operator_settings_seq",
    sequenceName = "operator_settings_sequence",
    allocationSize = 1)
public class OperatorSetting extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "operator_settings_seq")
  @Column(name = "operator_settings_id")
  private Long id;

  @Column(name = "cancellation_hours_before")
  private Integer cancellationHoursBefore;

  @Column(name = "refund_percentage")
  private BigDecimal refundPercentage;

  @Column(name = "booking_buffer_minutes")
  private Integer bookingBufferMinutes;

  @Column(name = "commission_percentage")
  private BigDecimal commissionPercentage;

  @Column(name = "is_auto_confirm_booking")
  private Boolean isAutoConfirmBooking;

  @Column(name = "is_allow_seat_selection")
  private Boolean isAllowSeatSelection;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "operators_id", nullable = false)
  @JsonIgnore
  private Operator operator;
}
