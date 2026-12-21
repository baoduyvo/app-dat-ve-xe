package doan.cuoiky.nhom1.dao.entities.group8;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(name = "reviews_seq", sequenceName = "reviews_sequence", allocationSize = 1)
public class Review extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "reviews_seq")
  @Column(name = "reviews_id")
  private Long id;

  @Column(name = "rating_overall", nullable = false)
  private Integer ratingOverall;

  @Column(name = "rating_driver")
  private Integer ratingDriver;

  @Column(name = "rating_vehicle")
  private Integer ratingVehicle;

  @Column(name = "rating_service")
  private Integer ratingService;

  @Column(name = "comment")
  private String comment;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "images")
  private String images;

  @Column(name = "verified_purchase")
  private Boolean verifiedPurchase;

  @Column(name = "visible")
  private Boolean visible;

  @Column(name = "helpful_count")
  private Integer helpfulCount;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "operators_id", nullable = false)
  private Operator operator;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "trips_id", nullable = false)
  private Trip trip;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "bookings_id", nullable = false)
  private Booking booking;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;
}
