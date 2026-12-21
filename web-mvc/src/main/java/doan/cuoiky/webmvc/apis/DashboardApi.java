package doan.cuoiky.webmvc.apis;

import doan.cuoiky.webmvc.dtos.reponse.admin.DashboardResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.operator.OperatorRevenueResponseDTO;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;

public interface DashboardApi {

    @GET("api/v1/admin/dashboard")
    Call<BaseResponse<DashboardResponseDTO>> getAdminDashboard(
            @Header("Authorization") String token
    );

    @GET("api/v1/operators/dashboard")
    Call<BaseResponse<OperatorRevenueResponseDTO>> getOperatorDashboard(
            @Header("Authorization") String token
    );
}
