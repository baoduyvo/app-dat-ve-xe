package doan.cuoiky.nhom1.dtos.request.operator;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OperatorCreateRequestDTO {
  @Size(max = 255, message = "Name must not exceed 255 characters")
  @Schema(example = "ABC Vehicle Company", defaultValue = "ABC Vehicle Company")
  private String name;

  @Size(max = 255, message = "Slug must not exceed 255 characters")
  @Schema(example = "company-vehicle-abc", defaultValue = "company-vehicle-abc")
  private String slug;

  @Size(max = 100, message = "Business license must not exceed 100 characters")
  @Schema(example = "123456789", defaultValue = "123456789")
  private String businessLicense;

  @Size(max = 50, message = "Tax code must not exceed 50 characters")
  @Schema(example = "987654321", defaultValue = "987654321")
  private String taxCode;

  @Schema(
      example = "123 Nguyen Van Cu Street, District 5, Ho Chi Minh City",
      defaultValue = "123 Nguyen Van Cu Street, District 5, Ho Chi Minh City")
  private String address;

  @Size(max = 100, message = "City must not exceed 100 characters")
  @Schema(example = "Ho Chi Minh", defaultValue = "Ho Chi Minh")
  private String city;

  @Size(max = 100, message = "State must not exceed 100 characters")
  @Schema(example = "District 5", defaultValue = "District 5")
  private String state;

  @Size(max = 100, message = "Country must not exceed 100 characters")
  @Schema(example = "Vietnam", defaultValue = "Vietnam")
  private String country;

  @Size(max = 20, message = "Postal code must not exceed 20 characters")
  @Schema(example = "700000", defaultValue = "700000")
  private String postalCode;

  @Size(max = 20, message = "Phone number must not exceed 20 characters")
  @Schema(example = "0909123456", defaultValue = "0909123456")
  private String phone;

  @NotBlank(message = "Email is required")
  @Email(message = "Email is invalid")
  @Size(max = 255, message = "Email must not exceed 255 characters")
  @Schema(example = "test@mail.vn", defaultValue = "test@mail.vn")
  private String email;

  @Schema(
      example = "High-quality transportation company",
      defaultValue = "High-quality transportation company")
  private String description;
}
