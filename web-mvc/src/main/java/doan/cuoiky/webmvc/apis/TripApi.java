package doan.cuoiky.webmvc.apis;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.operator.OperatorTripsResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.trip.TripOperatorResponseDTO;
import doan.cuoiky.webmvc.dtos.request.operator.trip.TripCreateRequestDTO;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface TripApi {

    @GET("api/v1/operators/trips")
    Call<BaseResponse<OperatorTripsResponseDTO>> getOperatorTrips(
            @Header("Authorization") String token
    );

    @POST("api/v1/trips")
    Call<BaseResponse<TripOperatorResponseDTO>> createTrip(
            @Header("Authorization") String token,
            @Body TripCreateRequestDTO request
    );
}
