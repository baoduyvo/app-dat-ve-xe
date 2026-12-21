package doan.cuoiky.nhom1.facade.operator_booking;

import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.operator;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.mapper.booking.OperatorBookingMapper;
import doan.cuoiky.nhom1.dtos.request.operator_booking.OperatorBookingSearchRequestDTO;
import doan.cuoiky.nhom1.services.booking.OperatorBookingService;
import doan.cuoiky.nhom1.services.operator.OperatorService;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

class OperatorBookingFacadeImplTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @Mock OperatorBookingService bookingService;
  @Mock OperatorService operatorService;

  @Spy OperatorBookingMapper operatorBookingMapper = Mappers.getMapper(OperatorBookingMapper.class);

  @InjectMocks OperatorBookingFacadeImpl facade;

  private final Booking booking = booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID);

  @BeforeEach
  void setUp() {
    loginAs(facade, userRepository, user(7, "op@test.vn", "OPERATOR"));
    when(operatorService.getOperatorByUserIdOrThrow(7L)).thenReturn(operator(20));
  }

  @Test
  void listWithPaging() {
    OperatorBookingSearchRequestDTO request = new OperatorBookingSearchRequestDTO();
    request.setPage(2);
    when(bookingService.getOperatorBookings(20L, request))
        .thenReturn(new PageImpl<>(List.of(booking), PageRequest.of(1, 10), 25));
    var response = facade.getOperatorBookings(request);
    assertThat(response.getData()).extracting("bookingCode").containsExactly("BKG-1");
    assertThat(response.getPagination().getPageNumber()).isEqualTo(2);
    assertThat(response.getPagination().getTotalPage()).isEqualTo(3);
    assertThat(response.getPagination().getTotalRecord()).isEqualTo(25);
  }

  @Test
  void detailAndTripBookings() {
    when(bookingService.getOperatorBookingDetail(20L, 1L)).thenReturn(booking);
    when(bookingService.getOperatorBookingsByTrip(20L, 5L)).thenReturn(List.of(booking));
    assertThat(facade.getOperatorBookingDetail(1L).getData().getId()).isEqualTo(1L);
    assertThat(facade.getBookingsByTrip(5L).getData()).hasSize(1);
  }

  @Test
  void statisticsDefaultToLastThirtyDays() {
    ArgumentCaptor<Instant> from = ArgumentCaptor.forClass(Instant.class);
    ArgumentCaptor<Instant> to = ArgumentCaptor.forClass(Instant.class);
    when(bookingService.getOperatorBookingStatistics(eq(20L), from.capture(), to.capture()))
        .thenReturn(new Object[] {10L, 6L, 1L, 3L, new BigDecimal("900000")});
    var data = facade.getBookingStatistics(null, null).getData();
    assertThat(data.getTotalBookings()).isEqualTo(10);
    assertThat(data.getTotalRevenue()).isEqualByComparingTo("900000");
    assertThat(data.getConfirmationRate()).isEqualTo(60.0);
    assertThat(data.getCancellationRate()).isEqualTo(30.0);
    assertThat(Duration.between(from.getValue(), to.getValue()).toDays()).isEqualTo(30);
  }

  @Test
  void statisticsWithoutDataAreZero() {
    when(bookingService.getOperatorBookingStatistics(20L, Instant.EPOCH, Instant.MAX))
        .thenReturn(null, new Object[0], new Object[] {new Object[] {0L, null, null, null, null}});
    for (int i = 0; i < 3; i++) {
      var data = facade.getBookingStatistics(Instant.EPOCH, Instant.MAX).getData();
      assertThat(data.getTotalBookings()).isZero();
      assertThat(data.getConfirmationRate()).isZero();
      assertThat(data.getCancellationRate()).isZero();
    }
  }

  @Test
  void statisticsRowReturnedByJpaIsNested() {
    Object[] row = {10L, 6L, 1L, 3L, new BigDecimal("900000")};
    when(bookingService.getOperatorBookingStatistics(20L, Instant.EPOCH, Instant.MAX))
        .thenReturn(new Object[] {row});
    assertThat(facade.getBookingStatistics(Instant.EPOCH, Instant.MAX).getData().getTotalBookings())
        .isEqualTo(10);
  }
}
