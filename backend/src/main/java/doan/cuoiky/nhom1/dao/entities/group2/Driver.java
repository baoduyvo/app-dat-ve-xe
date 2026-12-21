package doan.cuoiky.nhom1.dao.entities.group2;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.entities.group5.TripAssignment;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "drivers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(name = "drivers_seq", sequenceName = "drivers_sequence", allocationSize = 1)
public class Driver extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "drivers_seq")
  @Column(name = "drivers_id")
  private Long id;

  @Column(name = "full_name", nullable = false)
  private String fullName;

  @Column(name = "phone", nullable = false)
  private String phone;

  @Column(name = "license_number", nullable = false)
  private String licenseNumber;

  @Column(name = "license_type")
  private String licenseType;

  @Column(name = "license_expiry")
  private Instant licenseExpiry;

  @Column(name = "id_card")
  private String idCard;

  @Column(name = "date_of_birth")
  private Instant dateOfBirth;

  @Column(name = "address")
  private String address;

  @Column(name = "experience_years")
  private Integer experienceYears;

  @Column(name = "rating")
  private BigDecimal rating;

  @Column(name = "total_trips")
  private Integer totalTrips;

  @Column(name = "is_verified")
  private Boolean isVerified;

  @Column(name = "is_active")
  private Boolean isActive;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "operators_id", nullable = false)
  private Operator operator;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Builder.Default
  @OneToMany(mappedBy = "driver", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<TripAssignment> tripAssignments = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "driver", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Route> routes = new ArrayList<>();
}
