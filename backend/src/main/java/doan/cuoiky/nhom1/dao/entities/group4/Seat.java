package doan.cuoiky.nhom1.dao.entities.group4;

import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "seats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(name = "seats_seq", sequenceName = "seats_sequence", allocationSize = 1)
public class Seat extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seats_seq")
  @Column(name = "seats_id")
  private Long id;

  @Column(name = "seat_number", nullable = false)
  private String seatNumber;

  @Column(name = "seat_type", nullable = false)
  private String seatType;

  @Column(name = "floor_number")
  private Integer floorNumber;

  @Column(name = "row_number")
  private Integer rowNumber;

  @Column(name = "column_number")
  private Integer columnNumber;

  @Column(name = "price_multiplier")
  private BigDecimal priceMultiplier;

  @Column(name = "is_available")
  private Boolean isAvailable;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "vehicles_id", nullable = false)
  private Vehicle vehicle;

  @Builder.Default
  @OneToMany(mappedBy = "seat", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<SeatInstance> seatInstances = new ArrayList<>();
}
