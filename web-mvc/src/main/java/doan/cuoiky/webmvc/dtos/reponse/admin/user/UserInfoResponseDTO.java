package doan.cuoiky.webmvc.dtos.reponse.admin.user;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserInfoResponseDTO {
    @JsonProperty("user")
    private UserResponseDTO user;

    public UserResponseDTO getUser() {
        return user;
    }
    public void setUser(UserResponseDTO user) {}
}
