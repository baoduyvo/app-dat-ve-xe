package doan.cuoiky.nhom1.dtos.reponse.user;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {
  private Info user;

  @Data
  public static class UserRolesResponse {
    private UserResponseDTO.Info user;
    private String roleName;
  }

  @Data
  public static class Info {
    private UUID uuid;
    private Long id;
    private String email;
    private String role;
    private String userName;
    private String fullName;
    private String avatarUrl;
    private String phoneNumber;
    private Boolean isActive;
  }
}
