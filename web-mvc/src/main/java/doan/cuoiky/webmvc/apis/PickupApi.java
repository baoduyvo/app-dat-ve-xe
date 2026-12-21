package doan.cuoiky.webmvc.apis;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.PickupResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.pickup.PickupPointUpdateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteCreateResponse;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteUpdateRequestDTO;
import retrofit2.Call;
import retrofit2.http.*;

public interface PickupApi {


    @GET("api/v1/pick-up-points/{id}")
    Call<BaseResponse<PickupResponseDTO>> getPickupId(
            @Header("Authorization") String token,
            @Path("id") Integer id
    );

    @PUT("api/v1/pick-up-points/{id}")
    Call<BaseResponse<PickupResponseDTO>> updatePickupId(
            @Header("Authorization") String token,
            @Path("id") Integer id,
            @Body PickupPointUpdateRequestDTO body
    );

    @DELETE("api/v1/pick-up-points/{id}")
    Call<BaseResponse<Void>> deletePickupPointId(
            @Header("Authorization") String token,
            @Path("id") Integer id
    );


}
