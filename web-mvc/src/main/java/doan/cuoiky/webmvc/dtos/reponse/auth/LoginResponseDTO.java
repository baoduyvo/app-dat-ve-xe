package doan.cuoiky.webmvc.dtos.reponse.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import doan.cuoiky.webmvc.dtos.dto.UserDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.user.UserInfoResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.user.UserResponseDTO;

public class LoginResponseDTO {
    private TokenResponseDTO token;
    private UserDTO user;

    public TokenResponseDTO getToken() {
        return token;
    }

    public void setToken(TokenResponseDTO token) {
        this.token = token;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }
}
