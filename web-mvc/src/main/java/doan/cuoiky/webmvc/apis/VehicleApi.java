package doan.cuoiky.webmvc.apis;

import doan.cuoiky.webmvc.dtos.dto.SeatLayoutTemplateDTO;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.OperatorVehiclesResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.seat.SeatReponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.vehicle.VehicleOperatorResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.vehicle.VehicleCreateRequestDTO;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

public interface VehicleApi {

    @GET("api/v1/operators/vehicles")
    Call<BaseResponse<OperatorVehiclesResponseDTO>> getOperatorVehicles(
            @Header("Authorization") String token
    );

    @GET("api/v1/vehicles/options")
    Call<BaseResponse<List<SeatLayoutTemplateDTO>>> getVehiclesOptions(
            @Header("Authorization") String token
    );

    @POST("api/v1/vehicles")
    Call<BaseResponse<VehicleOperatorResponseDTO>> createVehicle(
            @Header("Authorization") String token,
            @Body VehicleCreateRequestDTO request
    );

    @GET("api/v1/vehicles/{id}/seats")
    Call<BaseResponse<List<SeatReponseDTO>>> getSeatVehiclesId(
            @Header("Authorization") String token,
            @Path("id") Long id
    );

    @GET("api/v1/vehicles/{id}")
    Call<BaseResponse<VehicleOperatorResponseDTO>> getVehiclesId(
            @Header("Authorization") String token,
            @Path("id") Long id
    );
}
