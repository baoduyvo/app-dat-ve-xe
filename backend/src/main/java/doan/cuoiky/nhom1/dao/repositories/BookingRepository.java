package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository
    extends JpaRepository<Booking, Long>, JpaSpecificationExecutor<Booking> {

  @Query(
      """
            SELECT DISTINCT b
            FROM Booking b
            LEFT JOIN FETCH b.tickets t
            LEFT JOIN FETCH b.trip tr
            LEFT JOIN FETCH tr.route r
            LEFT JOIN FETCH tr.operator o
            LEFT JOIN FETCH b.pickupPoint pp
            LEFT JOIN FETCH b.dropoffPoint dp
            WHERE b.user.id = :userId
              AND b.status = :status
              ORDER BY b.createdAt DESC
            """)
  List<Booking> findMyBookings(@Param("userId") Long userId, @Param("status") BookingStatus status);

  @Query(
      """
            SELECT DISTINCT b
            FROM Booking b
            LEFT JOIN FETCH b.tickets t
            LEFT JOIN FETCH b.trip tr
            LEFT JOIN FETCH tr.route r
            LEFT JOIN FETCH tr.operator o
            LEFT JOIN FETCH b.pickupPoint pp
            LEFT JOIN FETCH b.dropoffPoint dp
            WHERE b.id = :bookingId
              AND b.user.id = :userId
            """)
  Optional<Booking> findByIdAndUserId(
      @Param("bookingId") Long bookingId, @Param("userId") Long userId);

  // Get all bookings for an operator
  @Query(
      """
                SELECT b FROM Booking b
                JOIN b.trip t
                WHERE t.operator.id = :operatorId
                ORDER BY b.createdAt DESC
            """)
  Page<Booking> findByOperatorId(@Param("operatorId") Long operatorId, Pageable pageable);

  @Query(
      """
                SELECT b FROM Booking b
                JOIN b.trip t
                WHERE t.id = :tripId
                ORDER BY b.createdAt DESC
            """)
  List<Booking> findByTripId(@Param("tripId") Long tripId);

  // Get bookings by operator and status
  @Query(
      """
                SELECT b FROM Booking b
                JOIN b.trip t
                WHERE t.operator.id = :operatorId
                AND b.status = :status
                ORDER BY b.createdAt DESC
            """)
  Page<Booking> findByOperatorIdAndStatus(
      @Param("operatorId") Long operatorId,
      @Param("status") BookingStatus status,
      Pageable pageable);

  // Get bookings by operator and date range
  @Query(
      """
                SELECT b FROM Booking b
                JOIN b.trip t
                WHERE t.operator.id = :operatorId
                AND t.departureTime BETWEEN :fromDate AND :toDate
                ORDER BY b.createdAt DESC
            """)
  Page<Booking> findByOperatorIdAndDateRange(
      @Param("operatorId") Long operatorId,
      @Param("fromDate") Instant fromDate,
      @Param("toDate") Instant toDate,
      Pageable pageable);

  // Get bookings by operator, status and date range
  @Query(
      """
                SELECT b FROM Booking b
                JOIN b.trip t
                WHERE t.operator.id = :operatorId
                AND b.status = :status
                AND t.departureTime BETWEEN :fromDate AND :toDate
                ORDER BY b.createdAt DESC
            """)
  Page<Booking> findByOperatorIdAndStatusAndDateRange(
      @Param("operatorId") Long operatorId,
      @Param("status") BookingStatus status,
      @Param("fromDate") Instant fromDate,
      @Param("toDate") Instant toDate,
      Pageable pageable);

  // Search bookings by keyword (booking code, passenger name, phone)
  @Query(
      """
                SELECT b FROM Booking b
                JOIN b.trip t
                WHERE t.operator.id = :operatorId
                AND (:status IS NULL OR b.status = :status)
                AND (:fromDate IS NULL OR :toDate IS NULL OR t.departureTime BETWEEN :fromDate AND :toDate)
                AND (
                    LOWER(b.bookingCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(b.passengerName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(b.passengerPhone) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(b.passengerEmail) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
                ORDER BY b.createdAt DESC
            """)
  Page<Booking> findByOperatorIdAndSearchKeyword(
      @Param("operatorId") Long operatorId,
      @Param("status") BookingStatus status,
      @Param("fromDate") Instant fromDate,
      @Param("toDate") Instant toDate,
      @Param("keyword") String keyword,
      Pageable pageable);

  // Get bookings by operator and specific trip
  @Query(
      """
                SELECT b FROM Booking b
                JOIN b.trip t
                WHERE t.operator.id = :operatorId
                AND t.id = :tripId
                ORDER BY b.createdAt DESC
            """)
  List<Booking> findByOperatorIdAndTripId(
      @Param("operatorId") Long operatorId, @Param("tripId") Long tripId);

  // Get booking statistics for operator dashboard
  @Query(
      """
                SELECT
                    COUNT(b) as totalBookings,
                    SUM(CASE WHEN b.status = 'CONFIRMED' THEN 1 ELSE 0 END) as confirmedBookings,
                    SUM(CASE WHEN b.status = 'PENDING' THEN 1 ELSE 0 END) as pendingBookings,
                    SUM(CASE WHEN b.status = 'CANCELLED' THEN 1 ELSE 0 END) as cancelledBookings,
                    SUM(CASE WHEN b.paymentStatus = 'PAID' THEN b.totalPrice ELSE 0 END) as totalRevenue
                FROM Booking b
                JOIN b.trip t
                WHERE t.operator.id = :operatorId
                AND t.departureTime BETWEEN :fromDate AND :toDate
            """)
  Object[] getOperatorBookingStatistics(
      @Param("operatorId") Long operatorId,
      @Param("fromDate") Instant fromDate,
      @Param("toDate") Instant toDate);

  List<Booking> findByStatusAndExpiresAtBefore(BookingStatus status, Instant expiresAt);
}
