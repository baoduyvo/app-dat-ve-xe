package doan.cuoiky.nhom1.dao.entities.group3;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "dropoff_points")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(
    name = "dropoff_points_seq",
    sequenceName = "dropoff_points_sequence",
    allocationSize = 1)
public class DropoffPoint extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "dropoff_points_seq")
  @Column(name = "dropoff_points_id")
  private Long id;

  @Column(name = "location_name")
  private String locationName;

  @Column(name = "address")
  private String address;

  @Column(name = "latitude")
  private BigDecimal latitude;

  @Column(name = "longitude")
  private BigDecimal longitude;

  @Column(name = "display_order")
  private Integer displayOrder;

  @Column(name = "is_active")
  private Boolean isActive;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "routes_id", nullable = false)
  private Route route;

  @Builder.Default
  @OneToMany(mappedBy = "dropoffPoint", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Booking> bookings = new ArrayList<>();
}
