package doan.cuoiky.nhom1.configs.integrations.vn_pay;

import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.configs.properties.VNPayProperties;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VNPayVerifierTest {
  private final VNPayProperties properties = new VNPayProperties();
  private final VNPayVerifier verifier = new VNPayVerifier(properties);

  @BeforeEach
  void setUp() {
    properties.setHashSecret("bi-mat");
  }

  @Test
  void hmacMatchesKnownVector() {
    // Test case 2 trong RFC 4231
    assertThat(verifier.hmacSHA512("Jefe", "what do ya want for nothing?"))
        .startsWith("164b7a7bfcf819e2e395fbe73b56e0a387bd64222e831fd610270cd7ea250554");
  }

  @Test
  void hmacWithEmptyKeyReturnsEmptyString() {
    assertThat(verifier.hmacSHA512("", "x")).isEmpty();
  }

  @Test
  void acceptsOnlyUntouchedParams() {
    Map<String, String> params = new HashMap<>();
    params.put("vnp_TxnRef", "1");
    params.put("vnp_Amount", "40000000");
    params.put("vnp_BankCode", "");
    params.put("vnp_SecureHashType", "HMACSHA512");
    params.put("vnp_SecureHash", verifier.hmacSHA512("bi-mat", "vnp_Amount=40000000&vnp_TxnRef=1"));
    assertThat(verifier.verify(params)).isTrue();
    params.put("vnp_Amount", "100");
    assertThat(verifier.verify(params)).isFalse();
  }

  @Test
  void missingSignatureIsRejected() {
    assertThat(verifier.verify(Map.of("vnp_TxnRef", "1"))).isFalse();
  }
}
