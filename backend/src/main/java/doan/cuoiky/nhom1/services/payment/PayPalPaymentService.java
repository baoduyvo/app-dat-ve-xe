package doan.cuoiky.nhom1.services.payment;

import com.paypal.api.payments.Amount;
import com.paypal.api.payments.Links;
import com.paypal.api.payments.Payer;
import com.paypal.api.payments.PaymentExecution;
import com.paypal.api.payments.RedirectUrls;
import com.paypal.api.payments.Transaction;
import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.PayPalRESTException;
import doan.cuoiky.nhom1.configs.properties.PayPalProperties;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.repositories.PaymentRepository;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.error.payment.PaymentErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** PayPal Payment Service Handles PayPal-specific payment operations */
@Slf4j
@Service
@RequiredArgsConstructor
public class PayPalPaymentService {

  private final APIContext apiContext;
  private final PayPalProperties payPalProperties;
  private final PaymentRepository paymentRepository;

  private static final BigDecimal USD_TO_VND_RATE = new BigDecimal("25000");

  /** Create PayPal payment and return approval URL */
  @Transactional
  public String createPayPalPayment(Booking booking, BigDecimal amountVND, String description) {
    try {
      // Convert VND to USD (PayPal doesn't support VND)
      BigDecimal amountUSD = convertVNDtoUSD(amountVND);

      // Create payment record in database
      Payment payment = createPaymentRecord(booking, amountVND);

      // Create PayPal payment
      com.paypal.api.payments.Payment paypalPayment =
          buildPayPalPayment(amountUSD, description, booking.getId());

      com.paypal.api.payments.Payment createdPayment = paypalPayment.create(apiContext);

      // Update payment with PayPal payment ID
      payment.setProviderTransactionId(createdPayment.getId());
      paymentRepository.save(payment);

      // Extract approval URL
      String approvalUrl = extractApprovalUrl(createdPayment);

      log.info(
          "PayPal payment created: paymentId={}, bookingId={}",
          createdPayment.getId(),
          booking.getId());

      return approvalUrl;

    } catch (PayPalRESTException e) {
      log.error("PayPal payment creation failed: {}", e.getMessage(), e);
      throw new BusinessException(PaymentErrorCode.PAYMENT_PROVIDER_ERROR.get());
    }
  }

  /** Execute PayPal payment after user approval */
  @Transactional
  public com.paypal.api.payments.Payment executePayment(String paymentId, String payerId) {
    try {
      com.paypal.api.payments.Payment payment = new com.paypal.api.payments.Payment();
      payment.setId(paymentId);

      PaymentExecution paymentExecution = new PaymentExecution();
      paymentExecution.setPayerId(payerId);

      com.paypal.api.payments.Payment executedPayment =
          payment.execute(apiContext, paymentExecution);

      log.info(
          "PayPal payment executed: paymentId={}, state={}", paymentId, executedPayment.getState());

      return executedPayment;

    } catch (PayPalRESTException e) {
      log.error("PayPal payment execution failed: {}", e.getMessage(), e);
      throw new BusinessException(PaymentErrorCode.PAYMENT_EXECUTION_FAILED.get());
    }
  }

  /** Get PayPal payment details */
  public com.paypal.api.payments.Payment getPaymentDetails(String paymentId) {
    try {
      return com.paypal.api.payments.Payment.get(apiContext, paymentId);
    } catch (PayPalRESTException e) {
      log.error("Failed to get PayPal payment details: {}", e.getMessage(), e);
      throw new BusinessException(PaymentErrorCode.PAYMENT_NOT_FOUND.get());
    }
  }

  private Payment createPaymentRecord(Booking booking, BigDecimal amountVND) {
    Payment payment =
        Payment.builder()
            .booking(booking)
            .amount(amountVND)
            .status(PaymentStatus.PENDING)
            .paymentMethod(PaymentMethod.PAYPAL)
            .transactionId(UUID.randomUUID().toString())
            .build();

    return paymentRepository.save(payment);
  }

  private com.paypal.api.payments.Payment buildPayPalPayment(
      BigDecimal amountUSD, String description, Long bookingId) {

    // Setup amount
    Amount amount = new Amount();
    amount.setCurrency("USD");
    amount.setTotal(String.format(Locale.US, "%.2f", amountUSD));

    // Setup transaction
    Transaction transaction = new Transaction();
    transaction.setDescription(description);
    transaction.setAmount(amount);

    List<Transaction> transactions = new ArrayList<>();
    transactions.add(transaction);

    // Setup payer
    Payer payer = new Payer();
    payer.setPaymentMethod("paypal");

    // Setup payment
    com.paypal.api.payments.Payment payment = new com.paypal.api.payments.Payment();
    payment.setIntent("sale");
    payment.setPayer(payer);
    payment.setTransactions(transactions);

    // Setup redirect URLs
    RedirectUrls redirectUrls = new RedirectUrls();
    redirectUrls.setCancelUrl(payPalProperties.getCancelUrl() + "?bookingId=" + bookingId);
    redirectUrls.setReturnUrl(
        payPalProperties.getReturnUrl() + "?bookingId=" + bookingId + "&paypalAmount=" + amountUSD);
    payment.setRedirectUrls(redirectUrls);

    return payment;
  }

  private String extractApprovalUrl(com.paypal.api.payments.Payment payment) {
    for (Links link : payment.getLinks()) {
      if ("approval_url".equals(link.getRel())) {
        return link.getHref();
      }
    }

    throw new BusinessException(PaymentErrorCode.PAYMENT_URL_GENERATION_FAILED.get());
  }

  /** Convert VND to USD using fixed rate In production, use real-time exchange rate API */
  private BigDecimal convertVNDtoUSD(BigDecimal amountVND) {
    return amountVND.divide(USD_TO_VND_RATE, 2, RoundingMode.HALF_UP);
  }
}
