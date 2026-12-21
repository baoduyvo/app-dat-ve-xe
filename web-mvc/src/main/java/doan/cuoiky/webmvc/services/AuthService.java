package doan.cuoiky.webmvc.services;

import doan.cuoiky.webmvc.apis.AuthApi;
import doan.cuoiky.webmvc.config.APIClient;
import doan.cuoiky.webmvc.config.ApiExecutor;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.auth.LoginResponseDTO;
import doan.cuoiky.webmvc.dtos.request.auth.LoginRequestDTO;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthApi authAPIs;

    public AuthService() {
        this.authAPIs = APIClient
                .getClient()
                .create(AuthApi.class);
    }

    public BaseResponse<LoginResponseDTO> login(String email, String password) {
        try {
            LoginRequestDTO request = new LoginRequestDTO(email, password);
            BaseResponse<LoginResponseDTO> res = ApiExecutor.execute(authAPIs.login(request));
            return res;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean logout() {
        try {
            String token = ApiExecutor.bearer();
            if (ApiExecutor.execute(authAPIs.logout(token)).getData() == true) {
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
