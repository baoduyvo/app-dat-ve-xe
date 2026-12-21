package doan.cuoiky.nhom1.dao.entities.group7;

import com.vladmihalcea.hibernate.type.json.JsonType;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import doan.cuoiky.nhom1.shared.enums.payment.DiscountType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "promotions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(name = "promotions_seq", sequenceName = "promotions_seq", allocationSize = 50)
public class Promotion extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "promotions_seq")
  @Column(name = "promotions_id")
  private Long id;

  @Column(name = "code", nullable = false)
  private String code;

  @Column(name = "description")
  private String description;

  @Enumerated(EnumType.STRING)
  @Column(name = "discount_type", nullable = false)
  private DiscountType discountType;

  @Column(name = "discount_value", nullable = false)
  private BigDecimal discountValue;

  @Column(name = "min_order_amount")
  private BigDecimal minOrderAmount;

  @Column(name = "max_discount_amount")
  private BigDecimal maxDiscountAmount;

  @Column(name = "usage_limit")
  private Integer usageLimit;

  @Builder.Default
  @Column(name = "used_count")
  private Integer usedCount = 0;

  @Column(name = "per_user_limit")
  private Integer perUserLimit;

  @Column(name = "valid_from", nullable = false)
  private Instant validFrom;

  @Column(name = "valid_to", nullable = false)
  private Instant validTo;

  @Type(JsonType.class)
  @Column(name = "applicable_routes")
  private List<Long> applicableRoutes; // List of route IDs

  @Type(JsonType.class)
  @Column(name = "applicable_operators")
  private List<Long> applicableOperators; // List of operator IDs

  @Column(name = "is_active")
  private Boolean active;

  @Builder.Default
  @OneToMany(mappedBy = "promotion", cascade = CascadeType.ALL, orphanRemoval = true)
  @Transient
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private List<BookingPromotion> bookingPromotions = new ArrayList<>();
}
