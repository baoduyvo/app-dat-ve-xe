package doan.cuoiky.webmvc.services;

import doan.cuoiky.webmvc.apis.RouteApi;
import doan.cuoiky.webmvc.config.APIClient;
import doan.cuoiky.webmvc.config.ApiExecutor;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.HeaderPaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.PageableData;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.DropoffResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.PickupResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.dropoff.DropoffPointCreateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.pickup.PickupPointCreateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteCreateResponse;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteUpdateRequestDTO;
import org.springframework.stereotype.Service;

@Service("route")
public class RouteService {

    private final RouteApi routeApi;

    public RouteService() {
        this.routeApi = APIClient
                .getClient()
                .create(RouteApi.class);
    }

    public BaseResponse<PaginationResult<RouteResponseDTO>> getRoutesPage(int page0, int size) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(routeApi.getRoutes(token, page0, size));
        } catch (Exception e) {
            e.printStackTrace();

            PaginationResult<RouteResponseDTO> page = new PaginationResult<>();
            page.setPageableData(new PageableData()); // ← CHỈ DÒNG NÀY

            BaseResponse<PaginationResult<RouteResponseDTO>> res = new BaseResponse<>();
            res.setData(page);
            return res;
        }

    }


    public BaseResponse<RouteResponseDTO> createRoute(RouteCreateResponse req) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(routeApi.createRoute(token, req));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<RouteResponseDTO> getRouteId(Integer id) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(routeApi.getRouteId(token, id));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<RouteResponseDTO> updateRoute(Integer id, RouteUpdateRequestDTO req) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(routeApi.updateRouteId(token, id, req));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<Void> deleteRouteId(Integer id) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(routeApi.deleteRouteId(token, id));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<HeaderPaginationResult<RouteResponseDTO, PickupResponseDTO>> getPickUpsRouteId(Integer id) {
        try {
            String token = ApiExecutor.bearer();
            BaseResponse<HeaderPaginationResult<RouteResponseDTO, PickupResponseDTO>> data = ApiExecutor.execute(routeApi.getPickUpsRouteId(token, id));
            return data;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<HeaderPaginationResult<RouteResponseDTO, DropoffResponseDTO>> getDropOffsRouteId(Integer id) {
        try {
            String token = ApiExecutor.bearer();
            BaseResponse<HeaderPaginationResult<RouteResponseDTO, DropoffResponseDTO>> data = ApiExecutor.execute(routeApi.getDropOffsRouteId(token, id));
            return data;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<PickupResponseDTO> createPickup(PickupPointCreateRequestDTO req, Integer id) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(routeApi.createPickUp(token, req, id));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<DropoffResponseDTO> createDropoff(DropoffPointCreateRequestDTO req, Integer id) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(routeApi.createDropoffPoint(token, req, id));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
