package doan.cuoiky.nhom1.dtos.request.operator;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OperatorUpdateRequestDTO {

  @Size(max = 255, message = "Name must not exceed 255 characters")
  @Schema(example = "ABC Vehicle Company", defaultValue = "ABC Vehicle Company")
  private String name;

  @Size(max = 255, message = "Slug must not exceed 255 characters")
  @Schema(example = "company-vehicle-abc", defaultValue = "company-vehicle-abc")
  private String slug;

  @Size(max = 100, message = "Business license must not exceed 100 characters")
  @Schema(example = "GP-123456", defaultValue = "GP-123456")
  private String businessLicense;

  @Size(max = 50, message = "Tax code must not exceed 50 characters")
  @Schema(example = "0312345678", defaultValue = "0312345678")
  private String taxCode;

  @Schema(
      example = "123 Nguyen Van Cu Street, District 5, Ho Chi Minh City",
      defaultValue = "123 Nguyen Van Cu Street, District 5, Ho Chi Minh City")
  private String address;

  @Schema(example = "Ho Chi Minh", defaultValue = "Ho Chi Minh")
  private String city;

  @Schema(example = "HCM", defaultValue = "HCM")
  private String state;

  @Schema(example = "Vietnam", defaultValue = "Vietnam")
  private String country;

  @Schema(example = "700000", defaultValue = "700000")
  private String postalCode;

  @Size(max = 20, message = "Phone must not exceed 20 characters")
  @Schema(example = "0901234567", defaultValue = "0901234567")
  private String phone;

  @Size(max = 500, message = "Logo URL must not exceed 500 characters")
  @Schema(
      example = "https://cdn.example.com/logo.png",
      defaultValue = "https://cdn.example.com/logo.png")
  private String logoUrl = "https://cdn.example.com/logo.png";

  @Schema(
      example = "Reputable bus company specializing in the Saigon - Da Lat route.",
      defaultValue = "Reputable bus company specializing in the Saigon - Da Lat route.")
  private String description;
}
