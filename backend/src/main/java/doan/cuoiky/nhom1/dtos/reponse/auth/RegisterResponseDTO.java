package doan.cuoiky.nhom1.dtos.reponse.auth;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponseDTO {

  private UUID uuid;
  private String fullName;
  private String email;
  private String phoneNumber;
  private boolean emailVerified;
}
