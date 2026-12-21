package doan.cuoiky.nhom1.services.common.ratelimit;

import doan.cuoiky.nhom1.configs.properties.RateLimitProperties;
import jakarta.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Lấy IP dùng để giới hạn. Không dùng ClientIpUtils vì hàm đó tin X-Forwarded-For do khách gửi, chỉ
 * cần đổi header là vượt được giới hạn.
 */
@Component
@RequiredArgsConstructor
public class ClientIpResolver {

  private static final Pattern IPV4 =
      Pattern.compile("((25[0-5]|2[0-4]\\d|1?\\d?\\d)(\\.(?!$)|$)){4}");
  private static final int IPV6_PREFIX_BYTES = 8;

  private final RateLimitProperties properties;

  /** Rỗng khi đã cấu hình header mà request không có IP hợp lệ trong header đó. */
  public Optional<String> resolve(HttpServletRequest request) {
    String header = properties.getClientIpHeader();
    return normalize(
        StringUtils.hasText(header) ? request.getHeader(header.trim()) : request.getRemoteAddr());
  }

  /** IPv6 tính theo dải /64, vì một nhà mạng thường cấp cho mỗi khách cả dải này. */
  private static Optional<String> normalize(String value) {
    if (value == null) {
      return Optional.empty();
    }
    String ip = value.trim().replaceFirst("%.*$", "");
    // Chỉ nhận IP dạng số, để InetAddress không bao giờ phải tra DNS
    if (!ip.contains(":") && !IPV4.matcher(ip).matches()) {
      return Optional.empty();
    }
    try {
      InetAddress address = InetAddress.getByName(ip);
      byte[] bytes = address.getAddress();
      if (bytes.length == 4) {
        return Optional.of(address.getHostAddress());
      }
      Arrays.fill(bytes, IPV6_PREFIX_BYTES, bytes.length, (byte) 0);
      return Optional.of(InetAddress.getByAddress(bytes).getHostAddress() + "/64");
    } catch (UnknownHostException e) {
      return Optional.empty();
    }
  }
}
