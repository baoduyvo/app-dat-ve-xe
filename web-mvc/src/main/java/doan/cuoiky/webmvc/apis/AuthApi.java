package doan.cuoiky.webmvc.apis;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.auth.LoginResponseDTO;
import doan.cuoiky.webmvc.dtos.request.auth.LoginRequestDTO;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;

public interface AuthApi {

    @POST("api/v1/auth/login")
    Call<BaseResponse<LoginResponseDTO>> login(
            @Body LoginRequestDTO body
    );

    @PUT("api/v1/auth/logout")
    Call<BaseResponse<Boolean>> logout(
            @Header("Authorization") String bearerToken
    );


}
