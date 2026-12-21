package doan.cuoiky.nhom1.dao.entities.group6;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(name = "tickets_seq", sequenceName = "tickets_sequence", allocationSize = 1)
public class Ticket extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tickets_seq")
  @Column(name = "tickets_id")
  private Long id;

  @Column(name = "ticket_code", nullable = false)
  private String ticketCode;

  @Column(name = "seat_number", nullable = false)
  private String seatNumber;

  @Column(name = "qr_code_data", nullable = false)
  private String qrCodeData;

  @Column(name = "qr_code_image_url")
  private String qrCodeImageUrl;

  @Column(name = "passenger_name", nullable = false)
  private String passengerName;

  @Column(name = "passenger_phone")
  private String passengerPhone;

  @Column(name = "is_used")
  private Boolean isUsed;

  @Column(name = "issued_at")
  private Instant issuedAt;

  @Column(name = "used_at")
  private Instant usedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "bookings_id", nullable = false)
  private Booking booking;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "checked_in_by")
  private User user;
}
