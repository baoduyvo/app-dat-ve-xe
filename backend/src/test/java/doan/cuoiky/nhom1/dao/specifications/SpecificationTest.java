package doan.cuoiky.nhom1.dao.specifications;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dtos.request.my_booking.MyBookingFilterRequestDTO;
import doan.cuoiky.nhom1.dtos.request.operator_booking.OperatorBookingSearchRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripSearchRequestDTO;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.jpa.domain.Specification;

/** Kiểm tra điều kiện lọc được dựng đúng; câu SQL thật không chạy ở đây. */
@SuppressWarnings({"unchecked", "rawtypes"})
class SpecificationTest {
  private static final LocalDate DAY = LocalDate.of(2026, 1, 15);
  // 0h ngày 15/01 giờ Việt Nam
  private static final Instant DAY_START = Instant.parse("2026-01-14T17:00:00Z");
  private static final Instant DAY_END = Instant.parse("2026-01-15T16:59:59.999999999Z");

  private final Root root = mock(Root.class, RETURNS_DEEP_STUBS);
  private final CriteriaQuery query = mock(CriteriaQuery.class);
  private final CriteriaBuilder cb = mock(CriteriaBuilder.class);

  @Test
  void tripFilters() {
    build(
        TripSpecification.builder()
            .withFromProvince(" Sai Gon ")
            .withToProvince("Da Lat")
            .withDepartureTimeRange(DAY, DAY)
            .withOperatorId(20L)
            .withStatus("SCHEDULED")
            .withAvailableSeats()
            .build());
    verify(cb).equal(any(), eq((Object) "sai gon"));
    verify(cb).equal(any(), eq((Object) "da lat"));
    verify(cb).equal(any(), eq((Object) 20L));
    verify(cb).equal(any(), eq((Object) "SCHEDULED"));
    verify(cb).greaterThan(any(), eq((Comparable) 0));
    verifyDayRange();
    assertThat(predicateCount()).isEqualTo(6);
  }

  @Test
  void bookingFiltersOfOperator() {
    build(
        OperatorBookingSpecification.builder()
            .withOperator(20L)
            .withStatus(BookingStatus.PENDING)
            .withPaymentStatus(TransactionStatus.PAID)
            .withDepartureTime(DAY, DAY)
            .withKeyword(" Ben Xe ")
            .build());
    verify(cb).equal(any(), eq((Object) 20L));
    verify(cb).equal(any(), eq((Object) BookingStatus.PENDING));
    verify(cb).equal(any(), eq((Object) TransactionStatus.PAID));
    verify(cb, times(4)).like(any(), eq("%ben xe%"));
    verifyDayRange();
    assertThat(predicateCount()).isEqualTo(5);
  }

  @Test
  void bookingFiltersOfClient() {
    build(
        MyBookingSpecification.builder()
            .withUserId(1L)
            .withStatus(BookingStatus.PENDING)
            .withPaymentStatus(TransactionStatus.PAID)
            .withDepartureDateRange(DAY, DAY)
            .withFromProvince("Sai")
            .withToProvince("Lat")
            .withOperatorId(20L)
            .withKeyword("Xe")
            .withPriceRange(1.0, 2.0)
            .build());
    verify(cb).equal(any(), eq((Object) 1L));
    verify(cb).equal(any(), eq((Object) 20L));
    verify(cb).like(any(), eq("%sai%"));
    verify(cb).like(any(), eq("%lat%"));
    verify(cb, times(3)).like(any(), eq("%xe%"));
    verify(cb).greaterThanOrEqualTo(any(), eq((Comparable) 1.0));
    verify(cb).lessThanOrEqualTo(any(), eq((Comparable) 2.0));
    verifyDayRange();
    assertThat(predicateCount()).isEqualTo(9);
  }

  @Test
  void emptyFiltersAddNoCondition() {
    build(
        TripSpecification.builder()
            .withFromProvince(null)
            .withToProvince(" ")
            .withDepartureTimeRange(null, null)
            .withOperatorId(null)
            .withStatus("")
            .build());
    build(
        OperatorBookingSpecification.builder()
            .withStatus(null)
            .withPaymentStatus(null)
            .withDepartureTime(null, null)
            .withKeyword("")
            .build());
    build(
        MyBookingSpecification.builder()
            .withUserId(null)
            .withStatus(null)
            .withPaymentStatus(null)
            .withDepartureDateRange(null, null)
            .withFromProvince("")
            .withToProvince("")
            .withOperatorId(null)
            .withKeyword("")
            .withPriceRange(null, null)
            .build());
    verify(cb, times(3)).and(new Predicate[0]);
    verifyNoMoreInteractions(cb);
  }

  @Test
  void openEndedRanges() {
    build(TripSpecification.builder().withDepartureTimeRange(DAY, null).build());
    build(OperatorBookingSpecification.builder().withDepartureTime(DAY, null).build());
    build(MyBookingSpecification.builder().withDepartureDateRange(DAY, null).build());
    build(MyBookingSpecification.builder().withPriceRange(1.0, null).build());
    verify(cb, never()).lessThanOrEqualTo(any(), any(Comparable.class));
    build(TripSpecification.builder().withDepartureTimeRange(null, DAY).build());
    build(OperatorBookingSpecification.builder().withDepartureTime(null, DAY).build());
    build(MyBookingSpecification.builder().withDepartureDateRange(null, DAY).build());
    build(MyBookingSpecification.builder().withPriceRange(null, 2.0).build());
    verify(cb, times(4)).lessThanOrEqualTo(any(), any(Comparable.class));
    verify(cb, times(4)).greaterThanOrEqualTo(any(), any(Comparable.class));
  }

  @Test
  void fetchJoinsAreSkippedForCountQuery() {
    Specification trips = TripSpecification.builder().withFetchJoins().build();
    Specification bookings = MyBookingSpecification.builder().withFetchJoins().build();
    when(query.getResultType()).thenReturn(Long.class);
    build(trips);
    build(bookings);
    when(query.getResultType()).thenReturn(long.class);
    build(trips);
    build(bookings);
    verify(root, never()).fetch(anyString(), any());
    when(query.getResultType()).thenReturn(Trip.class);
    build(trips);
    build(bookings);
    verify(root).fetch("route", JoinType.LEFT);
    verify(root).fetch("tickets", JoinType.LEFT);
  }

  @Test
  void requestsBuildSpecifications() {
    build(new TripSearchRequestDTO().specification());
    build(new MyBookingFilterRequestDTO().specification());
    build(new OperatorBookingSearchRequestDTO().specification());
    verify(cb, times(2)).conjunction();
  }

  private void build(Specification specification) {
    specification.toPredicate(root, query, cb);
  }

  private void verifyDayRange() {
    verify(cb).greaterThanOrEqualTo(any(), eq((Comparable) DAY_START));
    verify(cb).lessThanOrEqualTo(any(), eq((Comparable) DAY_END));
  }

  /** Số điều kiện trong lệnh and() cuối cùng, tức là số bộ lọc được áp dụng. */
  private int predicateCount() {
    ArgumentCaptor<Predicate[]> predicates = ArgumentCaptor.forClass(Predicate[].class);
    verify(cb, Mockito.atLeastOnce()).and(predicates.capture());
    return predicates.getValue().length;
  }
}
