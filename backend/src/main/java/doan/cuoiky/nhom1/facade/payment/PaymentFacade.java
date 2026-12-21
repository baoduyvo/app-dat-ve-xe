package doan.cuoiky.nhom1.facade.payment;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentCallbackResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentUrlResponseDTO;
import doan.cuoiky.nhom1.dtos.request.payment.PaymentRequestDTO;
import java.util.Map;

public interface PaymentFacade {

  BaseResponse<PaymentUrlResponseDTO> createPaymentUrl(PaymentRequestDTO request, String clientIp);

  BaseResponse<PaymentDetailResponseDTO> getPaymentDetail(Long paymentId);

  BaseResponse<PaymentDetailResponseDTO> getPaymentDetailByBookingId(Long bookingId);

  BaseResponse<PaymentCallbackResponseDTO> handleVNPayCallback(Map<String, String> params);

  BaseResponse<PaymentCallbackResponseDTO> handlePayPalCallback(
      String paymentId, String payerId, Long bookingId);

  BaseResponse<PaymentCallbackResponseDTO> handlePayPalCancel(Long bookingId);
}
