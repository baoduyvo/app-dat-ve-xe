package doan.cuoiky.nhom1.dtos.mapper.payment;

import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentUrlResponseDTO;
import doan.cuoiky.nhom1.dtos.request.payment.PaymentRequestDTO;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

  @Mapping(target = "url", ignore = true)
  PaymentUrlResponseDTO toPaymentUrlResponse(PaymentRequestDTO paymentRequest, String url);

  @AfterMapping
  default void setUrl(@MappingTarget PaymentUrlResponseDTO response, String url) {
    response.setUrl(url);
  }

  @Mapping(target = "bookingId", source = "payment.booking.id")
  @Mapping(target = "bookingCode", source = "payment.booking.bookingCode")
  @Mapping(
      target = "amount",
      expression = "java(payment.getAmount() != null ? payment.getAmount().longValue() : null)")
  @Mapping(target = "status", expression = "java(payment.getStatus().name())")
  @Mapping(target = "paymentMethod", expression = "java(payment.getPaymentMethod().name())")
  @Mapping(target = "transactionId", source = "payment.transactionId")
  @Mapping(target = "providerTransactionId", source = "payment.providerTransactionId")
  @Mapping(
      target = "paidAt",
      expression = "java(payment.getPaidAt() != null ? payment.getPaidAt().toString() : null)")
  @Mapping(
      target = "refundedAt",
      expression =
          "java(payment.getRefundedAt() != null ? payment.getRefundedAt().toString() : null)")
  PaymentDetailResponseDTO toPaymentDetailResponseDTO(Payment payment);
}
