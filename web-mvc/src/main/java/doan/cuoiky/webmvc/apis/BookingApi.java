package doan.cuoiky.webmvc.apis;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.booking.BookingStatus;
import doan.cuoiky.webmvc.dtos.reponse.operator.booking.OperatorBookingListResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.booking.PageResponse;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

public interface BookingApi {

    @GET("/api/v1/operator/bookings")
    Call<BaseResponse<List<OperatorBookingListResponseDTO>>> getOperatorBookings(
            @Header("Authorization") String token,
            @Query("status") BookingStatus status,
            @Query("fromDate") String fromDate,
            @Query("toDate") String toDate,
            @Query("searchKeyword") String searchKeyword,
            @Query("page") Integer page,
            @Query("size") Integer size
    );


}
