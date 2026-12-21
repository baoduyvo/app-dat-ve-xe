package doan.cuoiky.webmvc.services;

import doan.cuoiky.webmvc.apis.DropoffApi;
import doan.cuoiky.webmvc.apis.PickupApi;
import doan.cuoiky.webmvc.apis.RouteApi;
import doan.cuoiky.webmvc.apis.UserApi;
import doan.cuoiky.webmvc.dtos.dto.DropoffDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.DropoffResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.PickupResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.PickupPointReponseDTO;
import doan.cuoiky.webmvc.config.APIClient;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.config.ApiExecutor;

import doan.cuoiky.webmvc.dtos.request.admin.pickup.PickupPointUpdateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteCreateResponse;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteUpdateRequestDTO;
import org.springframework.stereotype.Service;
import retrofit2.Response;

@Service("pickup")
public class PickupPointService {
    private final PickupApi pickupApi;
    private final RouteApi routeApi;
    public PickupPointService() {
        this.pickupApi = APIClient
                .getClient()
                .create(PickupApi.class);
        this.routeApi = APIClient
                .getClient()
                .create(RouteApi.class);

    }

    public BaseResponse<PickupResponseDTO> getPickupId(Integer id) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(pickupApi.getPickupId(token, id));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<PickupResponseDTO> updatePickup(Integer id, PickupPointUpdateRequestDTO req) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(pickupApi.updatePickupId(token, id, req));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<Void> deletePickupPointId(Integer id) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(pickupApi.deletePickupPointId(token, id));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}
