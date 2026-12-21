package doan.cuoiky.nhom1.dtos.request.auth;

import doan.cuoiky.nhom1.shared.constant.RegexPattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyOTPRequestDTO {

  @NotBlank(message = "${phone.required}")
  @Pattern(regexp = RegexPattern.PHONE, message = "${phone.invalid}")
  private String phoneNumber;

  @NotBlank(message = "${otp.required}")
  @Size(min = 6, max = 6, message = "${otp.length}")
  @Pattern(regexp = RegexPattern.OTP, message = "${otp.invalid}")
  private String otp;

  private String email;
}
