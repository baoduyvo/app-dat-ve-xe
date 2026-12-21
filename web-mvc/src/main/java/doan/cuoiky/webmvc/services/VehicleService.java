package doan.cuoiky.webmvc.services;

import doan.cuoiky.webmvc.apis.VehicleApi;
import doan.cuoiky.webmvc.config.APIClient;
import doan.cuoiky.webmvc.config.ApiExecutor;
import doan.cuoiky.webmvc.dtos.dto.SeatLayoutTemplateDTO;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.operator.OperatorVehiclesResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.seat.SeatReponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.vehicle.VehicleOperatorResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.vehicle.VehicleCreateRequestDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("vehicle")
public class VehicleService {

    private final VehicleApi vehicleApi;

    public VehicleService() {
        this.vehicleApi = APIClient
                .getClient()
                .create(VehicleApi.class);
    }

    public BaseResponse<OperatorVehiclesResponseDTO> getVehicles() {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(vehicleApi.getOperatorVehicles(token));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<List<SeatLayoutTemplateDTO>> getVehiclesOptions() {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(vehicleApi.getVehiclesOptions(token));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<VehicleOperatorResponseDTO> createVehicle(VehicleCreateRequestDTO request) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(vehicleApi.createVehicle(token, request));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<List<SeatReponseDTO>> getSeatsVehiclesId(Long id) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(vehicleApi.getSeatVehiclesId(token, id));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<VehicleOperatorResponseDTO> getVehiclesId(Long id) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(vehicleApi.getVehiclesId(token, id));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
