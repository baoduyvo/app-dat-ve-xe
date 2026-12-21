package doan.cuoiky.nhom1.dao.entities.group6;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.vladmihalcea.hibernate.type.json.JsonType;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group3.DropoffPoint;
import doan.cuoiky.nhom1.dao.entities.group3.PickupPoint;
import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group7.BookingPromotion;
import doan.cuoiky.nhom1.dao.entities.group8.Review;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(name = "bookings_seq", sequenceName = "bookings_sequence", allocationSize = 1)
public class Booking extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "bookings_seq")
  @Column(name = "bookings_id")
  private Long id;

  @Column(name = "booking_code")
  private String bookingCode;

  @Type(JsonType.class)
  @Column(name = "seat_numbers")
  private List<String> seatNumbersJson;

  @Column(name = "total_seats")
  private Integer totalSeats;

  @Column(name = "subtotal")
  private BigDecimal subtotal;

  @Column(name = "discount_amount")
  private BigDecimal discountAmount;

  @Column(name = "total_price")
  private BigDecimal totalPrice;

  @Enumerated(EnumType.STRING)
  @Column(name = "status")
  private BookingStatus status;

  @Enumerated(EnumType.STRING)
  @Column(name = "payment_status")
  private TransactionStatus paymentStatus;

  @Column(name = "passenger_name")
  private String passengerName;

  @Column(name = "passenger_phone")
  private String passengerPhone;

  @Column(name = "passenger_email")
  private String passengerEmail;

  @Column(name = "notes")
  private String notes;

  @Column(name = "reserved_at")
  private Instant reservedAt;

  @Column(name = "confirmed_at")
  private Instant confirmedAt;

  @Column(name = "cancelled_at")
  private Instant cancelledAt;

  @Column(name = "expires_at")
  private Instant expiresAt;

  @JsonBackReference
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "trips_id", nullable = false)
  private Trip trip;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "dropoff_points_id")
  private DropoffPoint dropoffPoint;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "pickup_points_id")
  private PickupPoint pickupPoint;

  @Builder.Default
  @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Review> reviews = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Refund> refunds = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<SeatInstance> seatInstances = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Payment> payments = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<BookingPromotion> bookingPromotions = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Ticket> tickets = new ArrayList<>();
}
