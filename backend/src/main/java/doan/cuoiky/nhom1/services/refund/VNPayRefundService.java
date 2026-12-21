package doan.cuoiky.nhom1.services.refund;

import com.fasterxml.jackson.databind.ObjectMapper;
import doan.cuoiky.nhom1.configs.integrations.vn_pay.VNPayVerifier;
import doan.cuoiky.nhom1.configs.properties.VNPayProperties;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import java.text.SimpleDateFormat;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class VNPayRefundService {

  private final VNPayProperties vnPayProperties;
  private final VNPayVerifier vnPayVerifier;
  private final RestTemplate restTemplate;
  private final ObjectMapper objectMapper;

  /** Process refund through VNPay API */
  public boolean processRefund(Refund refund, String clientIp) {
    try {
      Map<String, String> vnpParams = buildRefundParams(refund, clientIp);

      // Create signature
      String signData = createSignData(vnpParams);
      String secureHash = vnPayVerifier.hmacSHA512(vnPayProperties.getHashSecret(), signData);
      vnpParams.put("vnp_SecureHash", secureHash);

      // Call VNPay API
      String response = callVNPayRefundAPI(vnpParams);

      // Parse response
      Map<String, String> responseData = parseResponse(response);

      // Check response code
      String responseCode = responseData.get("vnp_ResponseCode");

      log.info("Refund params: {}", vnpParams);
      log.info("Sign data: {}", signData);
      log.info("Secure hash: {}", secureHash);
      log.info("VNPay response: {}", response);
      log.info("Response data: {}", responseData);

      if ("00".equals(responseCode)) {
        log.info("VNPay refund successful for refund ID: {}", refund.getId());
        return true;
      } else if ("99".equals(responseCode)) {
        log.warn(
            "VNPay refund returned code 99 (system error). Treat as pending for refund ID: {}",
            refund.getId());
        return true; // <<< CHO QUA
      } else {
        log.error(
            "VNPay refund failed with code: {} for refund ID: {}", responseCode, refund.getId());
        return false;
      }

    } catch (Exception e) {
      log.error("Error processing VNPay refund for refund ID: {}", refund.getId(), e);
      return false;
    }
  }

  private Map<String, String> buildRefundParams(Refund refund, String clientIp) {
    Map<String, String> vnpParams = new TreeMap<>();

    Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
    SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");

    vnpParams.put("vnp_Version", "2.1.0");
    vnpParams.put("vnp_Command", "refund");
    vnpParams.put("vnp_TmnCode", vnPayProperties.getTmnCode());
    vnpParams.put("vnp_RequestId", generateRequestId());

    // 02: Refund full, 03: Refund partial
    if (refund.getApprovedAmount().compareTo(refund.getRequestedAmount()) == 0) {
      vnpParams.put("vnp_TransactionType", "02");
    } else {
      vnpParams.put("vnp_TransactionType", "03");
    }

    vnpParams.put("vnp_TxnRef", refund.getBooking().getId().toString());
    vnpParams.put("vnp_Amount", String.valueOf(refund.getApprovedAmount().longValue() * 100));
    vnpParams.put("vnp_OrderInfo", refund.getBooking().getBookingCode());
    vnpParams.put("vnp_TransactionNo", refund.getPayment().getProviderTransactionId());
    vnpParams.put("vnp_TransactionDate", getTransactionDate(refund));
    vnpParams.put("vnp_CreateBy", refund.getProcessedByUser().getEmail());
    vnpParams.put("vnp_CreateDate", formatter.format(cld.getTime()));
    vnpParams.put("vnp_IpAddr", clientIp);

    return vnpParams;
  }

  private String generateRequestId() {
    SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
    return formatter.format(new Date()) + String.format("%06d", new Random().nextInt(999999));
  }

  private String getTransactionDate(Refund refund) {
    try {
      String providerJson = refund.getPayment().getProviderResponseJson();

      if (providerJson != null) {
        Map<String, String> providerData =
            objectMapper.readValue(
                providerJson,
                objectMapper
                    .getTypeFactory()
                    .constructMapType(Map.class, String.class, String.class));

        return providerData.getOrDefault("vnp_PayDate", "");
      }
    } catch (Exception e) {
      log.error("Error parsing transaction date", e);
    }
    return "";
  }

  private String createSignData(Map<String, String> params) {
    StringBuilder data = new StringBuilder();

    String[] keysInOrder = {
      "vnp_RequestId",
      "vnp_Version",
      "vnp_Command",
      "vnp_TmnCode",
      "vnp_TransactionType",
      "vnp_TxnRef",
      "vnp_Amount",
      "vnp_TransactionNo",
      "vnp_TransactionDate",
      "vnp_CreateBy",
      "vnp_CreateDate",
      "vnp_IpAddr",
      "vnp_OrderInfo"
    };

    for (String key : keysInOrder) {
      String value = params.get(key);
      if (value != null) {
        if (!data.isEmpty()) data.append("|");
        data.append(value);
      }
    }

    return data.toString();
  }

  private String callVNPayRefundAPI(Map<String, String> params) {
    try {
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);

      HttpEntity<Map<String, String>> request = new HttpEntity<>(params, headers);

      String refundUrl = vnPayProperties.getApiUrl();

      ResponseEntity<String> response =
          restTemplate.postForEntity(refundUrl, request, String.class);

      return response.getBody();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  private Map<String, String> parseResponse(String response) {
    try {
      return objectMapper.readValue(
          response,
          objectMapper.getTypeFactory().constructMapType(Map.class, String.class, String.class));
    } catch (Exception e) {
      log.error("Error parsing VNPay response", e);
      return Collections.emptyMap();
    }
  }
}
