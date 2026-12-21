package doan.cuoiky.webmvc.dtos.reponse.operator;

import doan.cuoiky.webmvc.dtos.dto.OperatorDTO;
import doan.cuoiky.webmvc.dtos.dto.VehicleDTO;

import java.util.List;

public class OperatorVehiclesResponseDTO {
    private OperatorDTO operator;
    private List<VehicleDTO> vehicles;

    public OperatorDTO getOperator() {
        return operator;
    }

    public void setOperator(OperatorDTO operator) {
        this.operator = operator;
    }

    public List<VehicleDTO> getVehicles() {
        return vehicles;
    }

    public void setVehicles(List<VehicleDTO> vehicles) {
        this.vehicles = vehicles;
    }
}
