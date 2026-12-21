package doan.cuoiky.nhom1.dao.entities.group5;

import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group8.Review;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import doan.cuoiky.nhom1.shared.enums.trip.TripStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "trips")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Trip extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "trips_seq")
  @SequenceGenerator(name = "trips_seq", sequenceName = "trips_seq", allocationSize = 1)
  @Column(name = "trips_id")
  private Long id;

  @Column(name = "trip_code")
  private String tripCode;

  @Column(name = "departure_time")
  private Instant departureTime;

  @Column(name = "arrival_time")
  private Instant arrivalTime;

  @Column(name = "base_price")
  private BigDecimal basePrice;

  @Column(name = "total_seats")
  private Integer totalSeats;

  @Column(name = "available_seats")
  private Integer availableSeats;

  @Enumerated(EnumType.STRING)
  @Column(name = "status")
  private TripStatus status;

  @Column(name = "published")
  private Boolean published;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "operators_id")
  private Operator operator;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "routes_id")
  private Route route;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "vehicles_id")
  private Vehicle vehicle;

  @Builder.Default
  @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Booking> bookings = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<SeatInstance> seatInstances = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<TripAssignment> tripAssignments = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Review> reviews = new ArrayList<>();
}
