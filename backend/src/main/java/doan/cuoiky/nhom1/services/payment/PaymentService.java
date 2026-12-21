package doan.cuoiky.nhom1.services.payment;

import com.fasterxml.jackson.databind.ObjectMapper;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.repositories.PaymentRepository;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.error.payment.PaymentErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Core Payment Service Handles common payment operations across all payment methods */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

  private final PaymentRepository paymentRepository;
  private final ObjectMapper objectMapper;

  @Transactional(readOnly = true)
  public Payment getPaymentOrThrow(Long id) {
    return paymentRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(PaymentErrorCode.PAYMENT_NOT_FOUND.get()));
  }

  @Transactional(readOnly = true)
  public Payment getPaymentByBookingIdOrThrow(Long bookingId) {
    return paymentRepository
        .findFirstByBookingIdOrderByCreatedAtDesc(bookingId)
        .orElseThrow(() -> new BusinessException(PaymentErrorCode.PAYMENT_NOT_FOUND.get()));
  }

  /** Mark payment as successful Works for both VNPay and PayPal */
  @Transactional
  public void markSuccess(Payment payment, Map<String, String> providerData) {
    if (payment.getStatus() == PaymentStatus.SUCCESS) {
      log.warn("Payment {} already marked as SUCCESS", payment.getId());
      return;
    }

    payment.setStatus(PaymentStatus.SUCCESS);
    payment.setPaidAt(Instant.now());

    // Extract transaction ID from provider data
    String transactionId = extractTransactionId(providerData);
    if (transactionId != null) {
      payment.setProviderTransactionId(transactionId);
    }

    payment.setProviderResponseJson(toJson(providerData));

    paymentRepository.save(payment);
    log.info("Payment {} marked as SUCCESS", payment.getId());
  }

  /** Mark payment as failed Works for both VNPay and PayPal */
  @Transactional
  public void markFailed(Payment payment, Map<String, String> providerData) {
    if (payment.getStatus() == PaymentStatus.FAILED) {
      log.warn("Payment {} already marked as FAILED", payment.getId());
      return;
    }

    payment.setStatus(PaymentStatus.FAILED);

    // Extract error code if available
    String errorCode = extractErrorCode(providerData);
    if (errorCode != null) {
      payment.setErrorCode(errorCode);
    }

    payment.setProviderResponseJson(toJson(providerData));

    paymentRepository.save(payment);
    log.info("Payment {} marked as FAILED", payment.getId());
  }

  /** Extract transaction ID from provider response Supports both VNPay and PayPal formats */
  private String extractTransactionId(Map<String, String> providerData) {
    // VNPay format
    String vnpTransactionNo = providerData.get("vnp_TransactionNo");
    if (vnpTransactionNo != null) {
      return vnpTransactionNo;
    }

    // PayPal format
    String paypalTransactionNo = providerData.get("transactionNo");
    if (paypalTransactionNo != null) {
      return paypalTransactionNo;
    }

    // PayPal Sale ID
    return providerData.get("saleId");
  }

  /** Extract error code from provider response */
  private String extractErrorCode(Map<String, String> providerData) {
    // VNPay format
    String vnpResponseCode = providerData.get("vnp_ResponseCode");
    if (vnpResponseCode != null) {
      return vnpResponseCode;
    }

    // PayPal/generic format
    return providerData.get("errorCode");
  }

  private String toJson(Object obj) {
    try {
      return objectMapper.writeValueAsString(obj);
    } catch (Exception e) {
      log.error("Failed to convert object to JSON", e);
      return "{}";
    }
  }
}
