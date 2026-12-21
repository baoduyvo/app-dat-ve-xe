package doan.cuoiky.webmvc.controllers.operator;

import doan.cuoiky.webmvc.dtos.dto.TripDTO;
import doan.cuoiky.webmvc.dtos.dto.VehicleDTO;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.OperatorTripsResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.OperatorVehiclesResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteCreateResponse;
import doan.cuoiky.webmvc.dtos.request.admin.vehicle.VehicleCreateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.operator.trip.TripCreateRequestDTO;
import doan.cuoiky.webmvc.services.OperatorService;
import doan.cuoiky.webmvc.services.RouteService;
import doan.cuoiky.webmvc.services.TripService;
import doan.cuoiky.webmvc.services.VehicleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/operator/trips")
public class TripController {
    private final RouteService routeService;
    private final OperatorService operatorService;
    private final VehicleService vehicleService;
    private final TripService tripService;

    public TripController(RouteService routeService, OperatorService operatorService, VehicleService vehicleService, TripService tripService) {
        this.routeService = routeService;
        this.operatorService = operatorService;
        this.vehicleService = vehicleService;
        this.tripService = tripService;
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
        BaseResponse<OperatorTripsResponseDTO> res = tripService.getTrips();

        if (res != null) {
            List<TripDTO> rows = res.getData().getTrips();
            model.addAttribute("rows", rows);
            return "operator/trip/trips";
        } else {
            return "redirect:/auth/login?error=1";
        }
    }

    @GetMapping("/create")
    public String createPage(Model model) {
        TripCreateRequestDTO req = new TripCreateRequestDTO();
        DateTimeFormatter fmt =
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

        req.setDepartureTime(LocalDateTime.now().format(fmt));
        req.setArrivalTime(LocalDateTime.now().plusHours(12).format(fmt));
        req.setPublished(true);
        req.setStatus("SCHEDULED");

        model.addAttribute("form", req);
        model.addAttribute("vehicles", vehicleService.getVehicles().getData().getVehicles());
        model.addAttribute("routes", tripService.getRoutesPage(0, 10000).getData().getData());
        model.addAttribute("pageTitle", "Create Trip");
        return "operator/trip/create";
    }

    @PostMapping("/create")
    public String doCreate(
            @ModelAttribute("form") TripCreateRequestDTO form,
            Model model
    ) {
        VehicleDTO vehicle = vehicleService.getVehicles().getData().getVehicles().get(0);
        form.setTotalSeats(vehicle.getTotalSeats());
        form.setAvailableSeats(vehicle.getTotalSeats());
        form.setPublished(true);
        if (tripService.createTrip(form) == null) {
            model.addAttribute("errorMessage", "Create Trip failed");
            return "operator/trip/create";
        }
        model.addAttribute("errorMessage", "Create Trip success");
        return "redirect:/operator/trips";
    }
}
