package doan.cuoiky.nhom1.dtos.reponse.user;

import java.util.UUID;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginResponseDTO {

  private UUID uuid;
  private String email;
  private String role;
  private String userName;
  private String fullName;
  private String avatarUrl;
  private String phoneNumber;
  private Boolean isActive;
}
