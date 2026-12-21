package doan.cuoiky.nhom1.dao.entities.group5;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group4.Seat;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "seat_instances")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(
    name = "seat_instances_seq",
    sequenceName = "seat_instances_sequence",
    allocationSize = 1)
public class SeatInstance extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seat_instances_seq")
  @Column(name = "seat_instances_id")
  private Long id;

  @Column(name = "seat_number")
  private String seatNumber;

  @Enumerated(EnumType.STRING)
  @Column(name = "status")
  private SeatInstancesStatus status;

  @Column(name = "held_until")
  private Instant heldUntil;

  @Column(name = "price")
  private BigDecimal price;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "trips_id")
  private Trip trip;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "seats_id")
  private Seat seat;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "bookings_id")
  private Booking booking;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id")
  private User user;
}
