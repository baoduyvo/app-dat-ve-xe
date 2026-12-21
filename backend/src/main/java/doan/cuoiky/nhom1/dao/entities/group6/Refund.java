package doan.cuoiky.nhom1.dao.entities.group6;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import doan.cuoiky.nhom1.shared.enums.payment.RefundStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "refunds")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(name = "refunds_seq", sequenceName = "refunds_sequence", allocationSize = 1)
public class Refund extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "refunds_seq")
  @Column(name = "refunds_id")
  private Long id;

  @Column(name = "requested_amount")
  private BigDecimal requestedAmount;

  @Column(name = "approved_amount")
  private BigDecimal approvedAmount;

  @Column(name = "cancellation_fee")
  private BigDecimal cancellationFee;

  @Enumerated(EnumType.STRING)
  @Column(name = "status")
  private RefundStatus status;

  @Column(name = "reason")
  private String reason;

  @Column(name = "description")
  private String description;

  @Column(name = "requested_at")
  private Instant requestedAt;

  @Column(name = "processed_at")
  private Instant processedAt;

  @Column(name = "completed_at")
  private Instant completedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "bookings_id", nullable = false)
  private Booking booking;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "payments_id", nullable = false)
  private Payment payment;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "requested_by", nullable = false)
  private User requestedByUser;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "processed_by")
  private User processedByUser;
}
