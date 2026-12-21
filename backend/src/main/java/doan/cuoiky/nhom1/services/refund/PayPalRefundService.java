package doan.cuoiky.nhom1.services.refund;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.paypal.api.payments.*;
import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.PayPalRESTException;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayPalRefundService {

  private final APIContext apiContext;

  private static final BigDecimal USD_TO_VND_RATE = new BigDecimal("25000");

  /** Process refund through PayPal API */
  public boolean processRefund(Refund refund) {
    try {
      // Get sale ID from original payment
      String saleId = extractSaleId(refund);
      if (saleId == null) {
        log.error("Cannot find PayPal sale ID for refund: {}", refund.getId());
        return false;
      }

      // Convert VND to USD
      BigDecimal refundAmountVND = refund.getApprovedAmount();
      BigDecimal refundAmountUSD = convertVNDtoUSD(refundAmountVND);

      // Create refund request
      RefundRequest refundRequest = new RefundRequest();
      Amount amount = new Amount();
      amount.setCurrency("USD");
      amount.setTotal(String.format(Locale.US, "%.2f", refundAmountUSD));
      refundRequest.setAmount(amount);

      // Get the sale and execute refund
      Sale sale = Sale.get(apiContext, saleId);
      DetailedRefund paypalRefund = sale.refund(apiContext, refundRequest);

      // Check refund status
      String state = paypalRefund.getState();
      log.info("PayPal refund state: {} for refund ID: {}", state, refund.getId());

      // PayPal refund states: pending, completed, failed
      if ("completed".equals(state) || "pending".equals(state)) {
        log.info("PayPal refund successful for refund ID: {}", refund.getId());
        return true;
      } else {
        log.error("PayPal refund failed with state: {} for refund ID: {}", state, refund.getId());
        return false;
      }

    } catch (PayPalRESTException e) {
      log.error("PayPal refund error for refund ID: {}", refund.getId(), e);
      log.error("PayPal error details: {}", e.getDetails());
      return false;
    } catch (Exception e) {
      log.error("Error processing PayPal refund for refund ID: {}", refund.getId(), e);
      return false;
    }
  }

  /** Extract sale ID from payment provider response JSON */
  private String extractSaleId(Refund refund) {
    try {
      String providerJson = refund.getPayment().getProviderResponseJson();
      if (providerJson == null) return null;

      ObjectMapper mapper = new ObjectMapper();
      JsonNode root = mapper.readTree(providerJson);

      JsonNode saleIdNode = root.get("saleId");
      if (saleIdNode != null && !saleIdNode.isNull()) {
        return saleIdNode.asText();
      }

      return null;

    } catch (Exception e) {
      log.error("Error extracting sale ID from payment response", e);
      return null;
    }
  }

  /** Convert VND to USD using fixed rate */
  private BigDecimal convertVNDtoUSD(BigDecimal amountVND) {
    return amountVND.divide(USD_TO_VND_RATE, 2, RoundingMode.HALF_UP);
  }

  /** Get refund details from PayPal */
  public com.paypal.api.payments.Refund getRefundDetails(String refundId) {
    try {
      return com.paypal.api.payments.Refund.get(apiContext, refundId);
    } catch (PayPalRESTException e) {
      log.error("Failed to get PayPal refund details: {}", e.getMessage());
      throw new RuntimeException("Failed to get refund details", e);
    }
  }
}
