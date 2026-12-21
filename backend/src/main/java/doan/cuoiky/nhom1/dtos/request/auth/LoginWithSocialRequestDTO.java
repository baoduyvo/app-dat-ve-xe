package doan.cuoiky.nhom1.dtos.request.auth;

import doan.cuoiky.nhom1.shared.enums.auth.SocialProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginWithSocialRequestDTO {
  @NotBlank(message = "${token.required}")
  private String token; // ID token for Google/Apple, phone number for WhatsApp

  @NotNull(message = "${provider.required}")
  private SocialProvider provider; // GOOGLE, FACEBOOK, APPLE

  /** Chỉ dùng cho Apple: Apple chỉ đưa tên cho app ở lần đăng nhập đầu, không có trong token. */
  @Size(max = 50, message = "{fullName.size}")
  private String fullName;

  /** Chỉ dùng cho Apple: chuỗi gốc app đã tạo khi yêu cầu đăng nhập, nếu có. */
  private String nonce;
}
