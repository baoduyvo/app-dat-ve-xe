package doan.cuoiky.nhom1.dao.specifications;

import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group3.DropoffPoint;
import doan.cuoiky.nhom1.dao.entities.group3.PickupPoint;
import doan.cuoiky.nhom1.dao.entities.group3.Route;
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
public class MyBookingSpecification {

  private static final String FIELD_TRIP = "trip";
  private static final String FIELD_ROUTE = "route";
  private static final String FIELD_OPERATOR = "operator";
  private static final String FIELD_USER = "user";
  private static final String FIELD_STATUS = "status";
  private static final String FIELD_PAYMENT_STATUS = "paymentStatus";
  private static final String FIELD_DEPARTURE_TIME = "departureTime";
  private static final ZoneId ZONE_VN = ZoneId.of("Asia/Ho_Chi_Minh");
  private static final String FIELD_PICKUP_POINT = "pickupPoints";
  private static final String FIELD_DROPOFF_POINT = "dropoffPoints";

  private final List<Specification<Booking>> specifications = new ArrayList<>();

  public static MyBookingSpecification builder() {
    return new MyBookingSpecification();
  }

  /* ========= User ID (BẮT BUỘC) ========= */
  public MyBookingSpecification withUserId(Long userId) {
    if (userId == null) {
      return this;
    }

    specifications.add((root, query, cb) -> cb.equal(root.get(FIELD_USER).get("id"), userId));

    return this;
  }

  /* ========= Booking Status ========= */
  public MyBookingSpecification withStatus(BookingStatus status) {
    if (status == null) {
      return this;
    }

    specifications.add((root, query, cb) -> cb.equal(root.get(FIELD_STATUS), status));

    return this;
  }

  /* ========= Payment Status ========= */
  public MyBookingSpecification withPaymentStatus(TransactionStatus paymentStatus) {
    if (paymentStatus == null) {
      return this;
    }

    specifications.add(
        (root, query, cb) -> cb.equal(root.get(FIELD_PAYMENT_STATUS), paymentStatus));

    return this;
  }

  /* ========= Departure Date Range ========= */
  public MyBookingSpecification withDepartureDateRange(LocalDate fromDate, LocalDate toDate) {
    if (fromDate == null && toDate == null) {
      return this;
    }

    specifications.add(
        (root, query, cb) -> {
          Join<Booking, Trip> tripJoin = root.join(FIELD_TRIP, JoinType.INNER);
          List<Predicate> predicates = new ArrayList<>();

          if (fromDate != null) {
            Instant fromInstant = fromDate.atStartOfDay(ZONE_VN).toInstant();
            predicates.add(
                cb.greaterThanOrEqualTo(tripJoin.get(FIELD_DEPARTURE_TIME), fromInstant));
          }

          if (toDate != null) {
            Instant toInstant = toDate.atTime(LocalTime.MAX).atZone(ZONE_VN).toInstant();
            predicates.add(cb.lessThanOrEqualTo(tripJoin.get(FIELD_DEPARTURE_TIME), toInstant));
          }

          return cb.and(predicates.toArray(new Predicate[0]));
        });

    return this;
  }

  /* ========= From Province ========= */
  /* ========= From Province ========= */
  public MyBookingSpecification withFromProvince(String fromProvince) {
    if (!StringUtils.hasText(fromProvince)) {
      return this;
    }

    String keyword = "%" + fromProvince.trim().toLowerCase() + "%";

    specifications.add(
        (root, query, cb) -> {
          query.distinct(true);

          Join<Booking, Trip> tripJoin = root.join(FIELD_TRIP, JoinType.INNER);
          Join<Trip, Route> routeJoin = tripJoin.join(FIELD_ROUTE, JoinType.INNER);

          return cb.like(cb.lower(routeJoin.get("fromProvince")), keyword);
        });

    return this;
  }

  /* ========= To Province ========= */
  /* ========= To Province ========= */
  public MyBookingSpecification withToProvince(String toProvince) {
    if (!StringUtils.hasText(toProvince)) {
      return this;
    }

    String keyword = "%" + toProvince.trim().toLowerCase() + "%";

    specifications.add(
        (root, query, cb) -> {
          query.distinct(true);

          Join<Booking, Trip> tripJoin = root.join(FIELD_TRIP, JoinType.INNER);
          Join<Trip, Route> routeJoin = tripJoin.join(FIELD_ROUTE, JoinType.INNER);

          return cb.like(cb.lower(routeJoin.get("toProvince")), keyword);
        });

    return this;
  }

  /* ========= Operator ID ========= */
  public MyBookingSpecification withOperatorId(Long operatorId) {
    if (operatorId == null) {
      return this;
    }

    specifications.add(
        (root, query, cb) -> {
          Join<Booking, Trip> tripJoin = root.join(FIELD_TRIP, JoinType.INNER);
          Join<Trip, Operator> operatorJoin = tripJoin.join(FIELD_OPERATOR, JoinType.INNER);
          return cb.equal(operatorJoin.get("id"), operatorId);
        });

    return this;
  }

  /* ========= Keyword Search ========= */
  public MyBookingSpecification withKeyword(String keyword) {
    if (!StringUtils.hasText(keyword)) {
      return this;
    }

    final String like = "%" + keyword.trim().toLowerCase() + "%";

    specifications.add(
        (root, query, cb) -> {
          query.distinct(true);

          Join<Booking, Trip> tripJoin = root.join(FIELD_TRIP, JoinType.INNER);
          Join<Trip, Operator> operatorJoin = tripJoin.join(FIELD_OPERATOR, JoinType.LEFT);
          Join<Trip, Route> routeJoin = tripJoin.join(FIELD_ROUTE, JoinType.LEFT);
          Join<Route, PickupPoint> pickupJoin = routeJoin.join(FIELD_PICKUP_POINT, JoinType.LEFT);
          Join<Route, DropoffPoint> dropoffJoin =
              routeJoin.join(FIELD_DROPOFF_POINT, JoinType.LEFT);

          return cb.or(
              // Operator
              cb.like(cb.lower(operatorJoin.get("name")), like),
              // Pickup
              cb.like(cb.lower(pickupJoin.get("locationName")), like),
              // Dropoff
              cb.like(cb.lower(dropoffJoin.get("locationName")), like));
        });

    return this;
  }

  /* ========= Price Range ========= */
  public MyBookingSpecification withPriceRange(Double minPrice, Double maxPrice) {
    if (minPrice == null && maxPrice == null) {
      return this;
    }

    specifications.add(
        (root, query, cb) -> {
          List<Predicate> predicates = new ArrayList<>();

          if (minPrice != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("totalPrice"), minPrice));
          }

          if (maxPrice != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("totalPrice"), maxPrice));
          }

          return cb.and(predicates.toArray(new Predicate[0]));
        });

    return this;
  }

  /* ========= Fetch Joins (Avoid N+1) ========= */
  public MyBookingSpecification withFetchJoins() {
    specifications.add(
        (root, query, cb) -> {
          if (query.getResultType() != Long.class && query.getResultType() != long.class) {
            root.fetch(FIELD_TRIP, JoinType.LEFT);
            root.fetch("pickupPoint", JoinType.LEFT);
            root.fetch("dropoffPoint", JoinType.LEFT);
            root.fetch("tickets", JoinType.LEFT);
            // Không fetch user vì đã filter theo userId rồi
          }
          return cb.conjunction();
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
