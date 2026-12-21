package doan.cuoiky.nhom1.dao.entities.group4;

import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "vehicles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Vehicle extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "vehicles_seq")
  @SequenceGenerator(name = "vehicles_seq", sequenceName = "vehicles_seq", allocationSize = 1)
  @Column(name = "vehicles_id")
  private Long id;

  @Column(name = "plate_number")
  private String plateNumber;

  @Column(name = "vehicle_type")
  private String vehicleType;

  @Column(name = "brand")
  private String brand;

  @Column(name = "model")
  private String model;

  @Column(name = "manufacture_year")
  private Integer manufactureYear;

  @Column(name = "total_seats")
  private Integer totalSeats;

  @Column(name = "floor_count")
  private Integer floorCount;

  @Column(name = "amenities")
  @JdbcTypeCode(SqlTypes.JSON)
  private Map<String, Object> amenitiesJson;

  @Column(name = "seat_map_config")
  @JdbcTypeCode(SqlTypes.JSON)
  private Map<String, Object> seatMapConfigJson;

  @Column(name = "active")
  private Boolean active;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "operators_id")
  private Operator operator;

  @Builder.Default
  @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Trip> trips = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Seat> seats = new ArrayList<>();
}
