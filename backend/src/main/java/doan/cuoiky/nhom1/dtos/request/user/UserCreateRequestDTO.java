package doan.cuoiky.nhom1.dtos.request.user;

import static doan.cuoiky.nhom1.shared.constant.RegexPattern.*;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import doan.cuoiky.nhom1.shared.json.EmailDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserCreateRequestDTO {
  @NotBlank(message = "Please Enter Email")
  @Pattern(regexp = EMAIL, message = "Invalid Email")
  @Schema(example = "vexeviet@gmail.com", defaultValue = "vexeviet@gmail.com")
  @JsonDeserialize(using = EmailDeserializer.class)
  private String email;

  @Schema(example = "nguyenvanxe", defaultValue = "nguyenvanxe")
  private String fullName;

  @NotBlank(message = "Phone number cannot be blank")
  @Pattern(regexp = PHONE, message = "Invalid phone number")
  @Schema(example = "091234567", defaultValue = "091234567")
  private String phone;

  @NotNull(message = "Please Enter Password")
  @Pattern(
      regexp = PASSWORD,
      message =
          "Password must be at least 8 characters, including uppercase, lowercase, numbers and special characters")
  @Schema(example = "Abcd1234!", defaultValue = "Abcd1234!")
  private String password;

  @NotNull(message = "Role is required")
  @Schema(example = "CLIENT", description = "User role: ADMIN | OPERATOR | CLIENT | DRIVER")
  private String role;
}
