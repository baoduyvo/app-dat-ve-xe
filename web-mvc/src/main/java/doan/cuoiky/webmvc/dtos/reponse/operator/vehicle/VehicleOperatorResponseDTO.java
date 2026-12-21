package doan.cuoiky.webmvc.dtos.reponse.operator.vehicle;

import doan.cuoiky.webmvc.dtos.dto.OperatorDTO;
import doan.cuoiky.webmvc.dtos.dto.VehicleDTO;

public class VehicleOperatorResponseDTO {
    private OperatorDTO operator;
    private VehicleDTO vehicle;

    public OperatorDTO getOperator() {
        return operator;
    }

    public void setOperator(OperatorDTO operator) {
        this.operator = operator;
    }

    public VehicleDTO getVehicle() {
        return vehicle;
    }

    public void setVehicle(VehicleDTO vehicle) {
        this.vehicle = vehicle;
    }
}
