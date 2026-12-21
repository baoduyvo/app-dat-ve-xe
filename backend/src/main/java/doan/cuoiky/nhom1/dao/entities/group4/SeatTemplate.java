package doan.cuoiky.nhom1.dao.entities.group4;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "seats_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SeatTemplate {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seat_template_seq_gen")
  @SequenceGenerator(
      name = "seat_template_seq_gen",
      sequenceName = "seats_templates_seq",
      allocationSize = 1)
  @Column(name = "seats_templates_id")
  private Long id;

  @Column(name = "seat_number")
  private String seatNumber;

  @Column(name = "seat_type")
  private String seatType;

  @Column(name = "floor_number")
  private Integer floorNumber;

  @Column(name = "row_number")
  private Integer rowNumber;

  @Column(name = "column_number")
  private Integer columnNumber;

  @Column(name = "price_multiplier")
  private BigDecimal priceMultiplier;

  @Builder.Default
  @Column(name = "is_available")
  private Boolean isAvailable = true;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "seat_layout_templates_id", nullable = false)
  private SeatLayoutTemplate layout;
}
