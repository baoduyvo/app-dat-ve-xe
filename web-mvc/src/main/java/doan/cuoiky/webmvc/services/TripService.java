package doan.cuoiky.webmvc.services;

import doan.cuoiky.webmvc.apis.OperatordApi;
import doan.cuoiky.webmvc.apis.TripApi;
import doan.cuoiky.webmvc.config.APIClient;
import doan.cuoiky.webmvc.config.ApiExecutor;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.PageableData;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.OperatorTripsResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.trip.TripOperatorResponseDTO;
import doan.cuoiky.webmvc.dtos.request.operator.trip.TripCreateRequestDTO;
import org.springframework.stereotype.Service;

@Service("trip")
public class TripService {

    private final TripApi tripApi;
    private final OperatordApi operatordApi;

    public TripService() {
        this.tripApi = APIClient
                .getClient()
                .create(TripApi.class);
        this.operatordApi = APIClient
                .getClient()
                .create(OperatordApi.class);
    }

    public BaseResponse<PaginationResult<RouteResponseDTO>> getRoutesPage(int page0, int size) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(operatordApi.getRoutes(token, page0, size));
        } catch (Exception e) {
            e.printStackTrace();

            PaginationResult<RouteResponseDTO> page = new PaginationResult<>();
            page.setPageableData(new PageableData()); // ← CHỈ DÒNG NÀY

            BaseResponse<PaginationResult<RouteResponseDTO>> res = new BaseResponse<>();
            res.setData(page);
            return res;
        }

    }

    public BaseResponse<OperatorTripsResponseDTO> getTrips() {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(tripApi.getOperatorTrips(token));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<TripOperatorResponseDTO> createTrip(TripCreateRequestDTO request) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(tripApi.createTrip(token, request));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
