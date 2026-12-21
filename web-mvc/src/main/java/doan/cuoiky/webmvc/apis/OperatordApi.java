package doan.cuoiky.webmvc.apis;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.DashboardResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.OperatorRevenueResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.operators.OperatorResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteCreateResponse;
import doan.cuoiky.webmvc.dtos.request.operator.OperatorCreateRequestDTO;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface OperatordApi {

    @Multipart
    @POST("api/v1/operators/register")
    Call<BaseResponse<OperatorResponseDTO>> register(
            @Header("Authorization") String token,
            @Part("name") RequestBody name,
            @Part("slug") RequestBody slug,
            @Part("businessLicense") RequestBody businessLicense,
            @Part("taxCode") RequestBody taxCode,
            @Part("address") RequestBody address,
            @Part("city") RequestBody city,
            @Part("state") RequestBody state,
            @Part("country") RequestBody country,
            @Part("postalCode") RequestBody postalCode,
            @Part("phone") RequestBody phone,
            @Part("email") RequestBody email,
            @Part("description") RequestBody description,

            @Part MultipartBody.Part file
    );

    @GET("api/v1/admin/operators")
    Call<BaseResponse<PaginationResult<OperatorResponseDTO>>> getOperators(
            @Header("Authorization") String token,
            @Query("page") int page,
            @Query("size") int size
    );


    @POST("api/v1/admin/operators/{id}/verify")
    Call<BaseResponse<OperatorResponseDTO>> isActiveOperators(
            @Header("Authorization") String token,
            @Path("id") Long id
    );


    @GET("api/v1/operators/routes")
    Call<BaseResponse<PaginationResult<RouteResponseDTO>>> getRoutes(
            @Header("Authorization") String token,
            @Query("page") int page,
            @Query("size") int size
    );

}
