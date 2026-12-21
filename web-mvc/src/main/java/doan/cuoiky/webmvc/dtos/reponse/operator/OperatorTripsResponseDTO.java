package doan.cuoiky.webmvc.dtos.reponse.operator;

import doan.cuoiky.webmvc.dtos.dto.OperatorDTO;
import doan.cuoiky.webmvc.dtos.dto.TripDTO;
import doan.cuoiky.webmvc.dtos.dto.VehicleDTO;

import java.util.List;

public class OperatorTripsResponseDTO {
    private OperatorDTO operator;
    private List<TripDTO> trips;

    public OperatorDTO getOperator() {
        return operator;
    }

    public void setOperator(OperatorDTO operator) {
        this.operator = operator;
    }

    public List<TripDTO> getTrips() {
        return trips;
    }

    public void setTrips(List<TripDTO> trips) {
        this.trips = trips;
    }
}
