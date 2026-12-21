package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dtos.reponse.points.PointProjection;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatLayoutProjection;
import doan.cuoiky.nhom1.dtos.reponse.trip.TripSearchProjection;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long>, JpaSpecificationExecutor<Trip> {

  @Query(
      """
            SELECT t
            FROM Trip t
            JOIN t.operator o
            WHERE t.id = :tripId
              AND t.operator.id = :opId
            """)
  Optional<Trip> findByTripIdAndOperatorId(@Param("tripId") Long tripId, @Param("opId") Long opId);

  @Query(
      nativeQuery = true,
      value = """
            SELECT * FROM trips WHERE operators_id = :opId
            """)
  List<Trip> findByTripOperatorId(@Param("opId") Long opId);

  @Query(
      value =
          """
            SELECT
                r.from_province        AS routesFromProvince,
                r.to_province          AS routesToProvince,

                t.trips_id             AS tripsId,
                t.uuid                 AS tripsUuid,
                t.departure_time       AS tripsDepartureDate,
                TO_CHAR(
                    t.departure_time AT TIME ZONE 'Asia/Ho_Chi_Minh',
                    'HH24:MI'
                ) AS tripsDepartureTime,
                TO_CHAR(
                    t.arrival_time - t.departure_time,
                    'HH24:MI'
                ) AS tripsDuration,
                TO_CHAR(
                    t.arrival_time AT TIME ZONE 'Asia/Ho_Chi_Minh',
                    'HH24:MI'
                ) AS tripsArrivalTime,
                t.base_price           AS tripsBasePrice,
                t.available_seats      AS tripsAvailableSeats,

                o.operators_id         AS operatorsId,
                o.name                 AS operatorsName,
                o.logo_url             AS operatorsLogoUrl,
                o.description          AS operatorsDescription,

                v.vehicle_type         AS vehiclesType,

                json_agg(
                    jsonb_build_object(
                        'id', p.pickup_points_id,
                        'name', p.location_name,
                        'address', p.address,
                        'order', p.display_order
                    )
                    ORDER BY p.display_order
                ) FILTER (WHERE p.pickup_points_id IS NOT NULL) AS pickupPoints,

                json_agg(
                    jsonb_build_object(
                        'id', d.dropoff_points_id,
                        'name', d.location_name,
                        'address', d.address,
                        'order', d.display_order
                    )
                    ORDER BY d.display_order
                ) FILTER (WHERE d.dropoff_points_id IS NOT NULL) AS dropoffPoints

            FROM routes r
            JOIN trips t ON t.routes_id = r.routes_id
            JOIN operators o ON t.operators_id = o.operators_id
            JOIN vehicles v ON t.vehicles_id = v.vehicles_id
            LEFT JOIN pickup_points p
                   ON p.routes_id = r.routes_id
                  AND p.is_active = TRUE
                  AND p.is_deleted = FALSE
            LEFT JOIN dropoff_points d
                   ON d.routes_id = r.routes_id
                  AND d.is_active = TRUE
                  AND d.is_deleted = FALSE
            WHERE r.from_province = :fromProvince
              AND r.to_province   = :toProvince
              AND t.departure_time BETWEEN :fromDate AND :toDate
              AND r.is_active = TRUE
              AND r.is_deleted = FALSE
              AND t.is_deleted = FALSE
              AND t.status = 'SCHEDULED'
              AND t.published = TRUE
              AND t.available_seats > 0
            GROUP BY
                r.from_province, r.to_province,
                t.trips_id, t.uuid, t.departure_time, t.arrival_time,
                t.base_price, t.available_seats,
                o.operators_id, o.name, o.logo_url, o.description,
                v.vehicle_type
            ORDER BY t.departure_time
            """,
      nativeQuery = true)
  List<TripSearchProjection> searchTrips(
      @Param("fromProvince") String fromProvince,
      @Param("toProvince") String toProvince,
      @Param("fromDate") LocalDateTime fromDate,
      @Param("toDate") LocalDateTime toDate);

  @Query(
      value =
          """
              SELECT
                  si.seat_instances_id AS seatInstanceId,
                  s.seat_number        AS seatNumber,
                  s.seat_type          AS seatType,
                  s.floor_number       AS floorNumber,
                  s.row_number         AS rowNumber,
                  s.column_number      AS columnNumber,

                  si.price             AS price,
                  si.status            AS status,
                  si.held_until        AS heldUntil,

                  t.trips_id           AS tripId,
                  v.floor_count        AS floorCount,

                  CASE
                      WHEN si.status = 'HELD' AND si.user_id = :userId THEN true
                      ELSE false
                  END AS isHeldByMe

              FROM trips t
              JOIN vehicles v ON t.vehicles_id = v.vehicles_id
              JOIN seat_instances si ON si.trips_id = t.trips_id
              JOIN seats s ON si.seats_id = s.seats_id
              WHERE t.trips_id = :tripId
              ORDER BY s.floor_number, s.row_number, s.column_number
            """,
      nativeQuery = true)
  List<SeatLayoutProjection> findSeatLayoutByTripId(
      @Param("tripId") Long tripId, @Param("userId") Long userId);

  @Query(
      """
                SELECT v.floorCount
                FROM Trip t
                JOIN t.vehicle v
                WHERE t.id = :tripId
            """)
  Integer findFloorCountByTripId(@Param("tripId") Long tripId);

  @Query(
      value =
          """
            SELECT DISTINCT ON (p.location_name)
                p.pickup_points_id AS id,
                p.location_name    AS locationName,
                p.display_order    AS order,
                p.address          AS address
            FROM trips t
            JOIN routes r
                   ON t.routes_id = r.routes_id
            JOIN pickup_points p
                   ON p.routes_id = r.routes_id
            WHERE t.trips_id = :tripId
              AND p.is_deleted = FALSE
            ORDER BY p.location_name, p.display_order, p.pickup_points_id
            """,
      nativeQuery = true)
  List<PointProjection> findPickupPointsByTripId(@Param("tripId") Long tripId);

  @Query(
      value =
          """
            SELECT DISTINCT ON (d.location_name)
                d.dropoff_points_id AS id,
                d.location_name    AS locationName,
                d.display_order    AS order,
                d.address          AS address
            FROM trips t
            JOIN routes r
                   ON t.routes_id = r.routes_id
            JOIN dropoff_points d
                   ON d.routes_id = r.routes_id
            WHERE t.trips_id = :tripId
              AND d.is_deleted = FALSE
            ORDER BY d.location_name, d.display_order, d.dropoff_points_id
            """,
      nativeQuery = true)
  List<PointProjection> findDropOffsByTripId(@Param("tripId") Long tripId);

  @Query(
      "SELECT t FROM Trip t "
          + "WHERE t.departureTime < :now "
          + "AND t.status IN ('ACTIVE', 'SCHEDULED') "
          + "ORDER BY t.departureTime ASC")
  List<Trip> findTripsToComplete(@Param("now") Instant now);

  /** Get popular route IDs based on booking count (last 30 days) */
  @Query(
      value =
          """
            SELECT r.routes_id
            FROM routes r
            JOIN trips t ON t.routes_id = r.routes_id
            LEFT JOIN bookings b ON b.trips_id = t.trips_id
                AND b.status IN ('CONFIRMED', 'COMPLETED')
                AND b.created_at >= :since
            WHERE r.is_active = true
              AND r.is_deleted = false
              AND t.is_deleted = false
              AND t.status = 'SCHEDULED'
              AND t.published = true
            GROUP BY r.routes_id
            HAVING COUNT(b.bookings_id) > 0
            ORDER BY COUNT(b.bookings_id) DESC
            LIMIT :limit
            """,
      nativeQuery = true)
  List<Long> findPopularRouteIds(@Param("since") Instant since, @Param("limit") int limit);

  /** Get featured route IDs by nearest departure time */
  @Query(
      value =
          """
        SELECT r.routes_id
        FROM routes r
        JOIN trips t ON t.routes_id = r.routes_id
        WHERE r.is_active = true
          AND r.is_deleted = false
          AND t.is_deleted = false
          AND t.status = 'SCHEDULED'
          AND t.published = true
          AND t.departure_time >= :now
        GROUP BY r.routes_id
        ORDER BY MIN(t.departure_time) ASC
        LIMIT :limit
        """,
      nativeQuery = true)
  List<Long> findFeaturedRouteIds(@Param("now") Instant now, @Param("limit") int limit);
}
