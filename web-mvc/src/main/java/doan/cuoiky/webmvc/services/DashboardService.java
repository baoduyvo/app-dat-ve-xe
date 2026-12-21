package doan.cuoiky.webmvc.services;

import doan.cuoiky.webmvc.apis.DashboardApi;
import doan.cuoiky.webmvc.dtos.reponse.admin.DashboardResponseDTO;
import doan.cuoiky.webmvc.config.APIClient;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.config.ApiExecutor;

import doan.cuoiky.webmvc.dtos.reponse.operator.OperatorRevenueResponseDTO;
import org.springframework.stereotype.Service;

@Service("dashboard")
public class DashboardService {

    private final DashboardApi dashboardApi;

    public DashboardService() {
        this.dashboardApi = APIClient.getClient().create(DashboardApi.class);
    }

    public BaseResponse<DashboardResponseDTO> getDashboard() {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(dashboardApi.getAdminDashboard(token));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public BaseResponse<OperatorRevenueResponseDTO> getOperatorDashboard() {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(dashboardApi.getOperatorDashboard(token));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
