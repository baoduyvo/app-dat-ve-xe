package doan.cuoiky.nhom1.dtos.request.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RefreshTokenRequestDTO {
  private String refreshToken;
}
