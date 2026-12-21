package doan.cuoiky.nhom1.dao.entities.group8;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "user_loyalty")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(
    name = "user_loyalty_seq",
    sequenceName = "user_loyalty_sequence",
    allocationSize = 1)
public class UserLoyalty {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_loyalty_seq")
  @Column(name = "user_loyalty_id")
  private Long id;

  @Column(name = "current_points")
  private Integer currentPoints;

  @Column(name = "lifetime_points")
  private Integer lifetimePoints;

  @Column(name = "total_spent")
  private BigDecimal totalSpent;

  @Column(name = "total_trips")
  private Integer totalTrips;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "loyalty_tiers_id", nullable = false)
  private LoyaltyTier loyaltyTier;
}
