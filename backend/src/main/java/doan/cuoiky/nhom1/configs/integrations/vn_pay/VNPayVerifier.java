package doan.cuoiky.nhom1.configs.integrations.vn_pay;

import doan.cuoiky.nhom1.configs.properties.VNPayProperties;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VNPayVerifier {

  private final VNPayProperties vnPayProperties;

  public boolean verify(Map<String, String> params) {
    String vnpSecureHash = params.get("vnp_SecureHash");
    if (vnpSecureHash == null) return false;

    Map<String, String> filteredParams = new HashMap<>(params);
    filteredParams.remove("vnp_SecureHash");
    filteredParams.remove("vnp_SecureHashType");

    List<String> fieldNames = new ArrayList<>(filteredParams.keySet());
    Collections.sort(fieldNames);

    StringBuilder hashData = new StringBuilder();
    for (String fieldName : fieldNames) {
      String fieldValue = filteredParams.get(fieldName);

      if (fieldValue != null && !fieldValue.isEmpty()) {
        hashData
            .append(fieldName)
            .append('=')
            .append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII));

        if (!fieldName.equals(fieldNames.get(fieldNames.size() - 1))) {
          hashData.append('&');
        }
      }
    }

    String calculatedHash = hmacSHA512(vnPayProperties.getHashSecret(), hashData.toString());
    return calculatedHash.equals(vnpSecureHash);
  }

  public String hmacSHA512(String key, String data) {
    try {
      Mac hmac512 = Mac.getInstance("HmacSHA512");
      SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(), "HmacSHA512");
      hmac512.init(secretKey);
      byte[] result = hmac512.doFinal(data.getBytes(StandardCharsets.UTF_8));

      StringBuilder sb = new StringBuilder();
      for (byte b : result) {
        sb.append(String.format("%02x", b));
      }
      return sb.toString();
    } catch (Exception e) {
      return "";
    }
  }
}
