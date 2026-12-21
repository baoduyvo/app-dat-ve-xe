package doan.cuoiky.nhom1.dao.specifications;

import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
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
public class TripSpecification {

  private static final String FIELD_ROUTE = "route";
  private static final String FIELD_DEPARTURE_TIME = "departureTime";
  private static final String FIELD_FROM_PROVINCE = "fromProvince";
  private static final String FIELD_TO_PROVINCE = "toProvince";
  private static final ZoneId ZONE_VN = ZoneId.of("Asia/Ho_Chi_Minh");

  private final List<Specification<Trip>> specifications = new ArrayList<>();

  public static TripSpecification builder() {
    return new TripSpecification();
  }

  /* ========= From Province ========= */
  public TripSpecification withFromProvince(String fromProvince) {
    if (!StringUtils.hasText(fromProvince)) {
      return this;
    }

    specifications.add(
        (root, query, cb) -> {
          query.distinct(true);
          Join<Trip, Route> routeJoin = root.join(FIELD_ROUTE, JoinType.INNER);
          return cb.equal(
              cb.lower(routeJoin.get(FIELD_FROM_PROVINCE)), fromProvince.trim().toLowerCase());
        });

    return this;
  }

  /* ========= To Province ========= */
  public TripSpecification withToProvince(String toProvince) {
    if (!StringUtils.hasText(toProvince)) {
      return this;
    }

    specifications.add(
        (root, query, cb) -> {
          query.distinct(true);
          Join<Trip, Route> routeJoin = root.join(FIELD_ROUTE, JoinType.INNER);
          return cb.equal(
              cb.lower(routeJoin.get(FIELD_TO_PROVINCE)), toProvince.trim().toLowerCase());
        });

    return this;
  }

  /* ========= Departure Time Range ========= */
  public TripSpecification withDepartureTimeRange(LocalDate fromDate, LocalDate toDate) {
    if (fromDate == null && toDate == null) {
      return this;
    }

    specifications.add(
        (root, query, cb) -> {
          List<Predicate> predicates = new ArrayList<>();

          if (fromDate != null) {
            Instant fromInstant = fromDate.atStartOfDay(ZONE_VN).toInstant();
            predicates.add(cb.greaterThanOrEqualTo(root.get(FIELD_DEPARTURE_TIME), fromInstant));
          }

          if (toDate != null) {
            Instant toInstant = toDate.atTime(LocalTime.MAX).atZone(ZONE_VN).toInstant();
            predicates.add(cb.lessThanOrEqualTo(root.get(FIELD_DEPARTURE_TIME), toInstant));
          }

          return cb.and(predicates.toArray(new Predicate[0]));
        });

    return this;
  }

  /* ========= Fetch Joins để tránh N+1 ========= */
  public TripSpecification withFetchJoins() {
    specifications.add(
        (root, query, cb) -> {
          // Chỉ apply fetch khi query entity, không apply khi count
          if (query.getResultType() != Long.class && query.getResultType() != long.class) {
            root.fetch("route", JoinType.LEFT);
            root.fetch("operator", JoinType.LEFT);
            root.fetch("vehicle", JoinType.LEFT);
          }
          return cb.conjunction();
        });
    return this;
  }

  /* ========= Operator ID (Optional - nếu cần filter theo operator) ========= */
  public TripSpecification withOperatorId(Long operatorId) {
    if (operatorId == null) {
      return this;
    }

    specifications.add(
        (root, query, cb) -> {
          Join<Object, Object> operatorJoin = root.join("operator", JoinType.INNER);
          return cb.equal(operatorJoin.get("id"), operatorId);
        });

    return this;
  }

  /* ========= Trip Status (Optional - nếu cần filter theo status) ========= */
  public TripSpecification withStatus(String status) {
    if (!StringUtils.hasText(status)) {
      return this;
    }

    specifications.add((root, query, cb) -> cb.equal(root.get("status"), status));

    return this;
  }

  /* ========= Available Seats (Optional - chỉ lấy trip còn chỗ) ========= */
  public TripSpecification withAvailableSeats() {
    specifications.add((root, query, cb) -> cb.greaterThan(root.get("availableSeats"), 0));

    return this;
  }

  /* ========= Build ========= */
  public Specification<Trip> build() {
    return (root, query, cb) ->
        cb.and(
            specifications.stream()
                .map(s -> s.toPredicate(root, query, cb))
                .toArray(Predicate[]::new));
  }
}
