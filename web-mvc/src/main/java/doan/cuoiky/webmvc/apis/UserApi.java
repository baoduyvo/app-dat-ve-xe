package doan.cuoiky.webmvc.apis;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.PageableData;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.user.UserResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.user.UserRolesResponse;
import doan.cuoiky.webmvc.dtos.request.admin.users.AdminCreateUserRequestDTO;
import retrofit2.Call;
import retrofit2.http.*;

public interface UserApi {

    @POST("api/v1/admin/users")
    Call<BaseResponse<Void>> createAdminUser(
            @Header("Authorization") String bearerToken,
            @Body AdminCreateUserRequestDTO body
    );

    @GET("api/v1/admin/users")
    Call<BaseResponse<PaginationResult<UserRolesResponse>>> getListUsers(
            @Header("Authorization") String token,
            @Query("page") int page,
            @Query("size") int size
    );
}
