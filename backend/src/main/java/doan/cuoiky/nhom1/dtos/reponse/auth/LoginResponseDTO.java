package doan.cuoiky.nhom1.dtos.reponse.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import doan.cuoiky.nhom1.dtos.reponse.user.UserLoginResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponseDTO {

  private TokenResponseDTO token;
  private UserLoginResponseDTO user;
}
