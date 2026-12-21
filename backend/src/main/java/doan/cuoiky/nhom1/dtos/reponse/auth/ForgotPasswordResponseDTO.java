package doan.cuoiky.nhom1.dtos.reponse.auth;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForgotPasswordResponseDTO {

  private Integer expiresInMinutes;
}
