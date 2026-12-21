package doan.cuoiky.webmvc.services;

import doan.cuoiky.webmvc.apis.DropoffApi;
import doan.cuoiky.webmvc.apis.PickupApi;
import doan.cuoiky.webmvc.apis.RouteApi;
import doan.cuoiky.webmvc.config.APIClient;
import doan.cuoiky.webmvc.config.ApiExecutor;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.DropoffResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.PickupResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.dropoff.DropoffPointUpdateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.pickup.PickupPointUpdateRequestDTO;
import org.springframework.stereotype.Service;

@Service("dropoff")
public class DropoffService {
    private final DropoffApi dropoffApi;
    private final RouteApi routeApi;
    public DropoffService() {
        this.dropoffApi = APIClient
                .getClient()
                .create(DropoffApi.class);
        this.routeApi = APIClient
                .getClient()
                .create(RouteApi.class);

    }

    public BaseResponse<DropoffResponseDTO> getDropoffId(Integer id) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(dropoffApi.getDropoffId(token, id));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<DropoffResponseDTO> updateDropoff(Integer id, DropoffPointUpdateRequestDTO req) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(dropoffApi.updateDropoffId(token, id, req));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<Void> deleteDropoffId(Integer id) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(dropoffApi.deleteDropoffId(token, id));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}
