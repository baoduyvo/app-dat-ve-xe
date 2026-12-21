package doan.cuoiky.nhom1.dtos.reponse.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RefreshTokenResponseDTO {

  private String newAccessToken;
  private String refreshToken;
}
