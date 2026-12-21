package doan.cuoiky.nhom1.dao.entities.group3;

import doan.cuoiky.nhom1.dao.entities.group2.Driver;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "routes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(name = "routes_seq", sequenceName = "routes_sequence", allocationSize = 1)
public class Route extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "routes_seq")
  @Column(name = "routes_id")
  private Long id;

  @Column(name = "name")
  private String name;

  @Column(name = "from_province")
  private String fromProvince;

  @Column(name = "from_city")
  private String fromCity;

  @Column(name = "to_province")
  private String toProvince;

  @Column(name = "to_city")
  private String toCity;

  @Column(name = "distance_km")
  private BigDecimal distanceKm;

  @Column(name = "estimated_duration_minutes")
  private Integer estimatedDurationMinutes;

  @Column(name = "is_popular")
  private Boolean isPopular;

  @Column(name = "is_active")
  private Boolean isActive;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "drivers_id")
  private Driver driver;

  @Builder.Default
  @OneToMany(mappedBy = "route", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<PickupPoint> pickupPoints = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "route", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<DropoffPoint> dropoffPoints = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "route", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Trip> trips = new ArrayList<>();
}
