package doan.cuoiky.webmvc.apis;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.DropoffResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.PickupResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.dropoff.DropoffPointUpdateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.pickup.PickupPointUpdateRequestDTO;
import retrofit2.Call;
import retrofit2.http.*;

public interface DropoffApi {


    @GET("api/v1/drop-off-points/{id}")
    Call<BaseResponse<DropoffResponseDTO>> getDropoffId(
            @Header("Authorization") String token,
            @Path("id") Integer id
    );

    @PUT("api/v1/drop-off-points/{id}")
    Call<BaseResponse<DropoffResponseDTO>> updateDropoffId(
            @Header("Authorization") String token,
            @Path("id") Integer id,
            @Body DropoffPointUpdateRequestDTO body
    );

    @DELETE("api/v1/drop-off-points/{id}")
    Call<BaseResponse<Void>> deleteDropoffId(
            @Header("Authorization") String token,
            @Path("id") Integer id
    );


}
