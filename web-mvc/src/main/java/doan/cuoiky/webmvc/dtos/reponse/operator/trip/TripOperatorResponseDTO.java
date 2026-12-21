package doan.cuoiky.webmvc.dtos.reponse.operator.trip;

import doan.cuoiky.webmvc.dtos.dto.OperatorDTO;
import doan.cuoiky.webmvc.dtos.dto.TripDTO;
import doan.cuoiky.webmvc.dtos.dto.VehicleDTO;

public class TripOperatorResponseDTO {
    private OperatorDTO operator;
    private TripDTO trip;

    public OperatorDTO getOperator() {
        return operator;
    }

    public void setOperator(OperatorDTO operator) {
        this.operator = operator;
    }

    public TripDTO getTrip() {
        return trip;
    }

    public void setTrip(TripDTO trip) {
        this.trip = trip;
    }
}
