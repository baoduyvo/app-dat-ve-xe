package doan.cuoiky.nhom1.dao.entities.group2;

import com.fasterxml.jackson.annotation.JsonIgnore;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group8.Review;
import doan.cuoiky.nhom1.dao.entities.shared.Address;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "operators")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Operator extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "operators_seq")
  @SequenceGenerator(name = "operators_seq", sequenceName = "operators_seq", allocationSize = 1)
  @Column(name = "operators_id")
  private Long id;

  @Column(name = "name")
  private String name;

  @Column(name = "slug")
  private String slug;

  @Column(name = "business_license")
  private String businessLicense;

  @Column(name = "tax_code")
  private String taxCode;

  @Embedded private Address address;

  @Column(name = "phone")
  private String phone;

  @Column(name = "email")
  private String email;

  @Column(name = "logo_url")
  private String logoUrl;

  @Column(name = "description")
  private String description;

  @Column(name = "rating")
  private BigDecimal rating;

  @Column(name = "total_reviews")
  private Integer totalReviews;

  @Column(name = "total_trips")
  private Integer totalTrips;

  @Column(name = "verification_status")
  private String verificationStatus;

  @Builder.Default
  @Column(name = "is_active")
  private Boolean isActive = false;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id")
  @JsonIgnore
  private User user;

  @Builder.Default
  @OneToMany(mappedBy = "operator", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OperatorSetting> operatorSettings = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "operator", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Driver> drivers = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "operator", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Vehicle> vehicles = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "operator", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Trip> trips = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "operator", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Review> reviews = new ArrayList<>();
}
