package doan.cuoiky.nhom1.dtos.request.auth;

import doan.cuoiky.nhom1.shared.constant.RegexPattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendOTPRequestDTO {

  @NotBlank(message = "${phone.required}")
  @Pattern(regexp = RegexPattern.PHONE, message = "${phone.invalid}")
  private String phoneNumber;
}
