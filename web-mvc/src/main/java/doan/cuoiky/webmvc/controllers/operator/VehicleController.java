package doan.cuoiky.webmvc.controllers.operator;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import doan.cuoiky.webmvc.dtos.dto.VehicleDTO;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.operator.OperatorVehiclesResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.seat.SeatReponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.vehicle.VehicleCreateRequestDTO;
import doan.cuoiky.webmvc.services.RouteService;
import doan.cuoiky.webmvc.services.VehicleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/operator/vehicles")
public class VehicleController {
    private final RouteService routeService;
    private final VehicleService vehicleService;

    public VehicleController(RouteService routeService, VehicleService vehicleService) {
        this.routeService = routeService;
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public String index(
            Model model,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        int currentPage = Math.max(1, page);
        int pageSize = Math.max(1, size);

        int page0 = currentPage - 1;
        BaseResponse<OperatorVehiclesResponseDTO> res = vehicleService.getVehicles();

        if (res != null) {
            List<VehicleDTO> rows = res.getData().getVehicles();
            model.addAttribute("rows", rows);
            return "operator/vehicle/vehicles";
        } else {
            return "redirect:/auth/login?error=1";
        }
    }

    @GetMapping("/create")
    public String createPage(Model model) {
        VehicleCreateRequestDTO req = new VehicleCreateRequestDTO();
        req.setActive(true);
        req.setOptionId(1L);
        req.setVehicleType("Bus");
        model.addAttribute("form", req);
        model.addAttribute("options", vehicleService.getVehiclesOptions().getData());
        model.addAttribute("pageTitle", "Create Vehicle");
        return "operator/vehicle/create";
    }

    @PostMapping("/create")
    public String doCreate(
            @ModelAttribute("form") VehicleCreateRequestDTO form,
            Model model,
            @RequestParam(required = false) List<String> amenitiesJson,
            @RequestParam String seatMapConfigJson
    ) throws JsonProcessingException {
        Map<String, Object> amenities = new HashMap<>();
        if (amenitiesJson != null) {
            for (String key : amenitiesJson) {
                amenities.put(key, true);
            }
        }
        form.setAmenities(amenities);
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> seatMap =
                mapper.readValue(seatMapConfigJson, new TypeReference<>() {});
        form.setSeatMapConfig(seatMap);
        if (vehicleService.createVehicle(form) == null) {
            model.addAttribute("errorMessage", "Create vehicle failed");
            return "operator/vehicle/create";
        }
        model.addAttribute("errorMessage", "Create vehicle success");
        return "redirect:/operator/vehicles";
    }


    @GetMapping("/{id}/seats")
    public String seatsPage(Model model,@PathVariable("id") Long id) {
        List<SeatReponseDTO> seats = vehicleService.getSeatsVehiclesId(id).getData();
        model.addAttribute("seats", seats);
        model.addAttribute("pageTitle", "Create Seats");
        return "operator/vehicle/seat/seats";
    }
}
