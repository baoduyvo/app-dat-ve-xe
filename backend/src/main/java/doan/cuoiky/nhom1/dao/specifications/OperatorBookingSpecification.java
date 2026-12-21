package doan.cuoiky.nhom1.dao.specifications;

import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group3.DropoffPoint;
import doan.cuoiky.nhom1.dao.entities.group3.PickupPoint;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OperatorBookingSpecification {

  private static final String FIELD_TRIP = "trip";
  private static final String FIELD_OPERATOR = "operator";
  private static final String FIELD_STATUS = "status";
  private static final String FIELD_PAYMENT_STATUS = "paymentStatus";
  private static final String FIELD_DEPARTURE_TIME = "departureTime";

  private final List<Specification<Booking>> specifications = new ArrayList<>();

  public static OperatorBookingSpecification builder() {
    return new OperatorBookingSpecification();
  }

  /* ========= Operator (BẮT BUỘC) ========= */
  public OperatorBookingSpecification withOperator(Long operatorId) {
    specifications.add(
        (root, query, cb) -> {
          query.distinct(true);
          Join<Booking, Trip> tripJoin = root.join(FIELD_TRIP, JoinType.INNER);
          Join<Trip, Operator> operatorJoin = tripJoin.join(FIELD_OPERATOR, JoinType.INNER);
          return cb.equal(operatorJoin.get("id"), operatorId);
        });
    return this;
  }

  /* ========= Booking Status ========= */
  public OperatorBookingSpecification withStatus(BookingStatus status) {
    if (status == null) return this;

    specifications.add((root, query, cb) -> cb.equal(root.get(FIELD_STATUS), status));

    return this;
  }

  /* ========= Payment Status ========= */
  public OperatorBookingSpecification withPaymentStatus(TransactionStatus paymentStatus) {
    if (paymentStatus == null) return this;

    specifications.add(
        (root, query, cb) -> cb.equal(root.get(FIELD_PAYMENT_STATUS), paymentStatus));

    return this;
  }

  /* ========= Departure Time ========= */
  public OperatorBookingSpecification withDepartureTime(LocalDate fromDate, LocalDate toDate) {

    if (fromDate == null && toDate == null) return this;

    ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");

    specifications.add(
        (root, query, cb) -> {
          Join<Object, Object> trip = root.join("trip", JoinType.INNER);

          List<Predicate> predicates = new ArrayList<>();

          if (fromDate != null) {
            Instant fromInstant = fromDate.atStartOfDay(zone).toInstant();

            predicates.add(cb.greaterThanOrEqualTo(trip.get("departureTime"), fromInstant));
          }

          if (toDate != null) {
            Instant toInstant = toDate.atTime(LocalTime.MAX).atZone(zone).toInstant();

            predicates.add(cb.lessThanOrEqualTo(trip.get("departureTime"), toInstant));
          }

          return cb.and(predicates.toArray(new Predicate[0]));
        });

    return this;
  }

  /* ========= Keyword (Booking + Pickup + Dropoff) ========= */
  public OperatorBookingSpecification withKeyword(String keyword) {
    if (!StringUtils.hasText(keyword)) {
      return this;
    }

    String like = "%" + keyword.trim().toLowerCase() + "%";

    specifications.add(
        (root, query, cb) -> {
          query.distinct(true);

          Join<Booking, DropoffPoint> dropoffJoin = root.join("dropoffPoint", JoinType.LEFT);

          Join<Booking, PickupPoint> pickupJoin = root.join("pickupPoint", JoinType.LEFT);

          return cb.or(
              // Booking fields
              // cb.like(cb.lower(root.get("bookingCode")), like),
              // cb.like(cb.lower(root.get("passengerName")), like),
              // cb.like(cb.lower(root.get("passengerPhone")), like),

              // DropoffPoint fields
              cb.like(cb.lower(dropoffJoin.get("locationName")), like),
              cb.like(cb.lower(dropoffJoin.get("address")), like),

              // PickupPoint fields
              cb.like(cb.lower(pickupJoin.get("locationName")), like),
              cb.like(cb.lower(pickupJoin.get("address")), like));
        });

    return this;
  }

  /* ========= Build ========= */
  public Specification<Booking> build() {
    return (root, query, cb) ->
        cb.and(
            specifications.stream()
                .map(s -> s.toPredicate(root, query, cb))
                .toArray(Predicate[]::new));
  }
}
