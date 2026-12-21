package doan.cuoiky.nhom1.dtos.request.user;

import static doan.cuoiky.nhom1.shared.constant.RegexPattern.PHONE;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ProfileUpdateRequestDTO {
  @Schema(example = "nguyenvanxe", defaultValue = "nguyenvanxe")
  private String fullName;

  @Pattern(regexp = PHONE, message = "Invalid phone number")
  @Schema(example = "091234567", defaultValue = "091234567")
  private String phoneNumber;
}
