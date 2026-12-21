package doan.cuoiky.nhom1.shared.error;

import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.error.auth.RoleErrorCode;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.shared.error.booking.BookingErrorCode;
import doan.cuoiky.nhom1.shared.error.booking.SeatErrorCode;
import doan.cuoiky.nhom1.shared.error.booking.TicketErrorCode;
import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import doan.cuoiky.nhom1.shared.error.common.CommonErrorCode;
import doan.cuoiky.nhom1.shared.error.common.EmailErrorCode;
import doan.cuoiky.nhom1.shared.error.common.ErrorCode;
import doan.cuoiky.nhom1.shared.error.common.StorageErrorCode;
import doan.cuoiky.nhom1.shared.error.operator.OperatorErrorCode;
import doan.cuoiky.nhom1.shared.error.operator.OperatorSettingErrorCode;
import doan.cuoiky.nhom1.shared.error.operator.VehicleErrorCode;
import doan.cuoiky.nhom1.shared.error.payment.PaymentErrorCode;
import doan.cuoiky.nhom1.shared.error.payment.PromotionErrorCode;
import doan.cuoiky.nhom1.shared.error.payment.RefundErrorCode;
import doan.cuoiky.nhom1.shared.error.trip.DropoffPointErrorCode;
import doan.cuoiky.nhom1.shared.error.trip.PickupPointErrorCode;
import doan.cuoiky.nhom1.shared.error.trip.RouteErrorCode;
import doan.cuoiky.nhom1.shared.error.trip.TripErrorCode;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;

class ErrorCodeTest {

  static Stream<Arguments> allErrorCodes() {
    return Stream.of(
        Arguments.of("Auth", codes(AuthErrorCode.values(), AuthErrorCode::get)),
        Arguments.of("User", codes(UserErrorCode.values(), UserErrorCode::get)),
        Arguments.of("Role", codes(RoleErrorCode.values(), RoleErrorCode::get)),
        Arguments.of("Ticket", codes(TicketErrorCode.values(), TicketErrorCode::get)),
        Arguments.of("Seat", codes(SeatErrorCode.values(), SeatErrorCode::get)),
        Arguments.of("Booking", codes(BookingErrorCode.values(), BookingErrorCode::get)),
        Arguments.of("Promotion", codes(PromotionErrorCode.values(), PromotionErrorCode::get)),
        Arguments.of("Payment", codes(PaymentErrorCode.values(), PaymentErrorCode::get)),
        Arguments.of("Refund", codes(RefundErrorCode.values(), RefundErrorCode::get)),
        Arguments.of("Storage", codes(StorageErrorCode.values(), StorageErrorCode::get)),
        Arguments.of("Common", codes(CommonErrorCode.values(), CommonErrorCode::get)),
        Arguments.of("Email", codes(EmailErrorCode.values(), EmailErrorCode::get)),
        Arguments.of("Route", codes(RouteErrorCode.values(), RouteErrorCode::get)),
        Arguments.of("Pickup", codes(PickupPointErrorCode.values(), PickupPointErrorCode::get)),
        Arguments.of("Dropoff", codes(DropoffPointErrorCode.values(), DropoffPointErrorCode::get)),
        Arguments.of("Trip", codes(TripErrorCode.values(), TripErrorCode::get)),
        Arguments.of("Operator", codes(OperatorErrorCode.values(), OperatorErrorCode::get)),
        Arguments.of(
            "OperatorSetting",
            codes(OperatorSettingErrorCode.values(), OperatorSettingErrorCode::get)),
        Arguments.of("Vehicle", codes(VehicleErrorCode.values(), VehicleErrorCode::get)));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("allErrorCodes")
  void everyErrorHasCodeStatusAndMessage(String name, List<AbstractErrorCode> codes) {
    assertThat(codes)
        .isNotEmpty()
        .allSatisfy(
            code -> {
              assertThat(code.getCode()).isNotBlank();
              assertThat(code.getMessage()).isNotBlank();
              assertThat(code.getStatus().isError()).isTrue();
            });
  }

  @Test
  void formatsMessageArguments() {
    AbstractErrorCode code = new AbstractErrorCode("X.1", HttpStatus.BAD_REQUEST, "Ghe %s") {};
    ErrorCode formatted = code.withFormattedMessage("A1");
    assertThat(formatted.getMessage()).isEqualTo("Ghe A1");
    assertThat(formatted.getCode()).isEqualTo("X.1");
    assertThat(formatted.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
  }

  private static <E> List<AbstractErrorCode> codes(
      E[] values, Function<E, AbstractErrorCode> getter) {
    return Stream.of(values).map(getter).toList();
  }
}
