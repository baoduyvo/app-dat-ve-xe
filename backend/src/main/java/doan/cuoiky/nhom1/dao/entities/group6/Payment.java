package doan.cuoiky.nhom1.dao.entities.group6;

import com.vladmihalcea.hibernate.type.json.JsonType;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(name = "payments_seq", sequenceName = "payments_sequence", allocationSize = 1)
public class Payment extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payments_seq")
  @Column(name = "payments_id")
  private Long id;

  @Column(name = "transaction_id")
  private String transactionId;

  @Column(name = "amount")
  private BigDecimal amount;

  @Enumerated(EnumType.STRING)
  @Column(name = "status")
  private PaymentStatus status;

  @Enumerated(EnumType.STRING)
  @Column(name = "payment_method")
  private PaymentMethod paymentMethod;

  @Column(name = "provider_transaction_id")
  private String providerTransactionId;

  @Type(JsonType.class)
  @Column(name = "provider_response")
  private String providerResponseJson;

  @Column(name = "error_code")
  private String errorCode;

  @Column(name = "error_message")
  private String errorMessage;

  @Column(name = "paid_at")
  private Instant paidAt;

  @Column(name = "refunded_at")
  private Instant refundedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "bookings_id", nullable = false)
  private Booking booking;

  @Builder.Default
  @OneToMany(mappedBy = "payment", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Refund> refunds = new ArrayList<>();
}
