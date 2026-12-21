package doan.cuoiky.webmvc.dtos.reponse.admin.point;

import doan.cuoiky.webmvc.dtos.dto.PickupDTO;
import doan.cuoiky.webmvc.dtos.dto.RouteDTO;

public class PickupResponseDTO {
    private PickupDTO pickup;

    public PickupDTO getPickup() {
        return pickup;
    }

    public void setPickup(PickupDTO pickup) {
        this.pickup = pickup;
    }
}
