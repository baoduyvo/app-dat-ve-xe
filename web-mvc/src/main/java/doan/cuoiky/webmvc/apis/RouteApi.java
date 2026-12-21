package doan.cuoiky.webmvc.apis;

import doan.cuoiky.webmvc.dtos.reponse.HeaderPaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.DropoffResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.PickupResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.request.admin.dropoff.DropoffPointCreateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.pickup.PickupPointCreateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteCreateResponse;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteUpdateRequestDTO;
import retrofit2.Call;
import retrofit2.http.*;

public interface RouteApi {

    @GET("api/v1/admin/routes")
    Call<BaseResponse<PaginationResult<RouteResponseDTO>>> getRoutes(
            @Header("Authorization") String token,
            @Query("page") int page,
            @Query("size") int size
    );

    @POST("api/v1/routes")
    Call<BaseResponse<RouteResponseDTO>> createRoute(
            @Header("Authorization") String token,
            @Body RouteCreateResponse body
    );

    @GET("api/v1/routes/{id}")
    Call<BaseResponse<RouteResponseDTO>> getRouteId(
            @Header("Authorization") String token,
            @Path("id") Integer id
    );

    @PUT("api/v1/routes/{id}")
    Call<BaseResponse<RouteResponseDTO>> updateRouteId(
            @Header("Authorization") String token,
            @Path("id") Integer id,
            @Body RouteUpdateRequestDTO body
    );

    @DELETE("api/v1/routes/{id}")
    Call<BaseResponse<Void>> deleteRouteId(
            @Header("Authorization") String token,
            @Path("id") Integer id
    );

    @GET("api/v1/routes/{id}/pick-up-points")
    Call<BaseResponse<HeaderPaginationResult<RouteResponseDTO, PickupResponseDTO>>> getPickUpsRouteId(
            @Header("Authorization") String token,
            @Path("id") Integer id
    );

    @GET("api/v1/routes/{id}/drop-off-points")
    Call<BaseResponse<HeaderPaginationResult<RouteResponseDTO, DropoffResponseDTO>>> getDropOffsRouteId(
            @Header("Authorization") String token,
            @Path("id") Integer id
    );

    @POST("api/v1/routes/{routeId}/pick-up-points")
    Call<BaseResponse<PickupResponseDTO>> createPickUp(
            @Header("Authorization") String token,
            @Body PickupPointCreateRequestDTO body,
            @Path("routeId") Integer routeId
    );

    @POST("api/v1/routes/{routeId}/drop-off-points")
    Call<BaseResponse<DropoffResponseDTO>> createDropoffPoint(
            @Header("Authorization") String token,
            @Body DropoffPointCreateRequestDTO body,
            @Path("routeId") Integer routeId
    );
}
