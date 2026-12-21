package doan.cuoiky.nhom1.dao.entities.group8;

import com.vladmihalcea.hibernate.type.json.JsonType;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "loyalty_tiers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(
    name = "loyalty_tiers_seq",
    sequenceName = "loyalty_tiers_sequence",
    allocationSize = 1)
public class LoyaltyTier extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "loyalty_tiers_seq")
  @Column(name = "loyalty_tiers_id")
  private Long id;

  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "min_points", nullable = false)
  private Integer minPoints;

  @Column(name = "max_points")
  private Integer maxPoints;

  @Column(name = "discount_percentage")
  private BigDecimal discountPercentage;

  @Type(JsonType.class)
  @Column(name = "benefits")
  private String benefits;

  @Builder.Default
  @OneToMany(mappedBy = "loyaltyTier", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<UserLoyalty> userLoyalties = new ArrayList<>();
}
