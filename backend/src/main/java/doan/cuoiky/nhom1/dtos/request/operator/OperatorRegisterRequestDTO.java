package doan.cuoiky.nhom1.dtos.request.operator;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class OperatorRegisterRequestDTO {

  @NotBlank
  @Size(max = 255)
  @Schema(example = "ABC Vehicle Company", defaultValue = "ABC Vehicle Company")
  private String name;

  @NotBlank
  @Size(max = 255)
  @Schema(example = "abc-vehicle-company", defaultValue = "abc-vehicle-company")
  private String slug;

  @NotBlank
  @Size(max = 100)
  @Schema(example = "GP-123456", defaultValue = "GP-123456")
  private String businessLicense;

  @NotBlank
  @Size(max = 50)
  @Schema(example = "0101234567", defaultValue = "0101234567")
  private String taxCode;

  // ===== Địa chỉ chi tiết =====
  @Schema(example = "123 Nguyen Trai, District 1", defaultValue = "123 Nguyen Trai, District 1")
  private String address;

  @Size(max = 100)
  @Schema(example = "Ho Chi Minh City", defaultValue = "Ho Chi Minh City")
  private String city;

  @Size(max = 100)
  @Schema(example = "Ho Chi Minh", defaultValue = "Ho Chi Minh")
  private String state;

  @Size(max = 100)
  @Schema(example = "Vietnam", defaultValue = "Vietnam")
  private String country;

  @Size(max = 20)
  @Schema(example = "700000", defaultValue = "700000")
  private String postalCode;

  @NotBlank
  @Size(max = 20)
  @Schema(example = "0909123456", defaultValue = "0909123456")
  private String phone;

  @Email
  @Size(max = 255)
  @Schema(example = "contact@abcvehicle.com", defaultValue = "contact@abcvehicle.com")
  private String email;

  @Size(max = 500)
  @Schema(
      example = "https://cdn.example.com/logos/abc.png",
      defaultValue = "https://cdn.example.com/logos/abc.png")
  private String logoUrl;

  @Schema(
      example = "ABC Vehicle Company specializes in interprovincial bus services.",
      defaultValue = "ABC Vehicle Company specializes in interprovincial bus services.")
  private String description;
}
