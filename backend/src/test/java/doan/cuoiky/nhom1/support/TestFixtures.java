package doan.cuoiky.nhom1.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.dao.entities.group7.Promotion;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
import doan.cuoiky.nhom1.shared.enums.payment.DiscountType;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.RefundStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.enums.trip.TripStatus;
import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.assertj.core.api.ThrowableAssert;

/** Dữ liệu mẫu và hàm kiểm tra dùng chung cho unit test. */
public final class TestFixtures {

  private TestFixtures() {}

  public static User user(long id, String email, String... roles) {
    Set<Role> roleSet = new HashSet<>();
    for (String role : roles) {
      roleSet.add(Role.builder().roleName(role).build());
    }
    return User.builder()
        .id(id)
        .uuid(new UUID(0, id))
        .email(email)
        .fullName("User " + id)
        .phoneNumber("090000000" + id)
        .passwordHash("hash-" + id)
        .isEmailVerified(true)
        .roles(roleSet)
        .build();
  }

  public static Operator operator(long id) {
    return Operator.builder().id(id).uuid(new UUID(1, id)).name("Operator " + id).build();
  }

  public static Route route(long id) {
    return Route.builder()
        .id(id)
        .name("Sai Gon - Da Lat")
        .fromProvince("Sai Gon")
        .toProvince("Da Lat")
        .build();
  }

  public static Trip trip(long id, Instant departure) {
    return Trip.builder()
        .id(id)
        .uuid(new UUID(2, id))
        .route(route(10))
        .operator(operator(20))
        .departureTime(departure)
        .arrivalTime(departure.plus(Duration.ofMinutes(390)))
        .basePrice(new BigDecimal("200000"))
        .status(TripStatus.SCHEDULED)
        .published(true)
        .totalSeats(10)
        .availableSeats(10)
        .build();
  }

  public static SeatInstance seat(String number, SeatInstancesStatus status, String price) {
    return SeatInstance.builder()
        .seatNumber(number)
        .status(status)
        .price(new BigDecimal(price))
        .build();
  }

  public static Booking booking(long id, BookingStatus status, TransactionStatus paymentStatus) {
    return Booking.builder()
        .id(id)
        .bookingCode("BKG-" + id)
        .status(status)
        .paymentStatus(paymentStatus)
        .totalPrice(new BigDecimal("400000"))
        .subtotal(new BigDecimal("400000"))
        .discountAmount(BigDecimal.ZERO)
        .trip(trip(5, inHours(48)))
        .user(user(1, "client@test.vn", "CLIENT"))
        .build();
  }

  public static Payment payment(Booking booking, PaymentStatus status, PaymentMethod method) {
    return Payment.builder()
        .id(70L)
        .booking(booking)
        .amount(new BigDecimal("400000"))
        .status(status)
        .paymentMethod(method)
        .build();
  }

  public static Refund refund(Payment payment, RefundStatus status) {
    return Refund.builder()
        .id(90L)
        .booking(payment.getBooking())
        .payment(payment)
        .requestedAmount(new BigDecimal("400000"))
        .approvedAmount(new BigDecimal("360000"))
        .cancellationFee(new BigDecimal("40000"))
        .requestedByUser(payment.getBooking().getUser())
        .status(status)
        .build();
  }

  /** Mã giảm 10%, đang hiệu lực, không giới hạn. */
  public static Promotion promotion() {
    return Promotion.builder()
        .id(30L)
        .code("SALE10")
        .discountType(DiscountType.PERCENTAGE)
        .discountValue(BigDecimal.TEN)
        .validFrom(inHours(-24))
        .validTo(inHours(24))
        .active(true)
        .build();
  }

  /** Cộng thêm 1 phút để số giờ còn lại không bị tụt xuống khi test chạy chậm. */
  public static Instant inHours(long hours) {
    return Instant.now().plus(Duration.ofHours(hours)).plusSeconds(60);
  }

  public static void assertBusinessError(
      AbstractErrorCode expected, ThrowableAssert.ThrowingCallable call) {
    assertThatThrownBy(call)
        .isInstanceOfSatisfying(
            BusinessException.class, e -> assertThat(e.getErrorCode()).isSameAs(expected));
  }
}
