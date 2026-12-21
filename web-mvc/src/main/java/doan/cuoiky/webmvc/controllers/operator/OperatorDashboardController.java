package doan.cuoiky.webmvc.controllers.operator;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.DashboardResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.OperatorRevenueResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.booking.BookingStatus;
import doan.cuoiky.webmvc.dtos.reponse.operator.booking.OperatorBookingListResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.booking.PageResponse;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteCreateResponse;
import doan.cuoiky.webmvc.dtos.request.operator.OperatorCreateRequestDTO;
import doan.cuoiky.webmvc.services.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Controller
@RequestMapping("/operator")
public class OperatorDashboardController {

    private final DashboardService dashboardService;
    private final RouteService routeService;
    private final OperatorService operatorService;
    private final TripService tripService;
    private final BookingService bookingService;

    public OperatorDashboardController(DashboardService dashboardService, RouteService routeService, OperatorService operatorService, TripService tripService, BookingService bookingService) {
        this.dashboardService = dashboardService;
        this.routeService = routeService;
        this.operatorService = operatorService;
        this.tripService = tripService;
        this.bookingService = bookingService;
    }

    @GetMapping({"/", "/dashboard", ""})
    public String dashboard(Model model) {
        BaseResponse<OperatorRevenueResponseDTO> dash = dashboardService.getOperatorDashboard();
        model.addAttribute("dash", dash.getData());
        return "operator/dashboard";
    }

    @GetMapping("/routes")
    public String routes(
            Model model,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        int currentPage = Math.max(1, page);
        int pageSize = Math.max(1, size);

        int page0 = currentPage - 1;
        BaseResponse<PaginationResult<RouteResponseDTO>> res = tripService.getRoutesPage(page0, pageSize);

        if (res != null) {
            PaginationResult<RouteResponseDTO> pageData = res.getData();
            List<RouteResponseDTO> rows = res.getData().getData();
            model.addAttribute("rows", rows);
            model.addAttribute("page", currentPage);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("totalPages", pageData.getPageableData().getTotalPage());
            model.addAttribute("totalItems", pageData.getPageableData().getTotalRecord());
            return "operator/route/routes";
        } else {
            return "redirect:/auth/login?error=1";
        }
    }

    @GetMapping("/register")
    public String registerOperator(Model model) {
        OperatorCreateRequestDTO req = new OperatorCreateRequestDTO();
        model.addAttribute("form", req);
        return "operator/operator/register";
    }

    @PostMapping("/register")
    public String doRegisterOperator(
            Model model,
            @ModelAttribute("form") OperatorCreateRequestDTO form,
            @RequestParam("file") MultipartFile file
    ) {
        if (file == null || file.isEmpty()) {
            return "redirect:/operator/register";
        }
        if (operatorService.register(form, file) == null) {
            model.addAttribute("errorMessage", "Register operator failed");
            return "redirect:/operator/register";
        }
        model.addAttribute("errorMessage", "Register operator success");
        return "redirect:/operator";
    }

    @GetMapping("/bookings")
    public String bookings(
            Model model,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {

        Integer currentPage = (page == null || page < 1) ? null : page - 1;
        Integer pageSize    = (size == null || size < 1) ? null : size;
        LocalDate from = fromDate == null
                ? null
                : fromDate;
        LocalDate to = toDate == null
                ? null
                : fromDate;
        BaseResponse<List<OperatorBookingListResponseDTO>> response =
                bookingService.getOperatorBookings(
                        status,
                        from,
                        to,
                        keyword != null && !keyword.isBlank() ? keyword : null,
                        currentPage,
                        pageSize
                );

        if (response == null || response.getData() == null) {
            return "redirect:/auth/login?error=1";
        }

        List<OperatorBookingListResponseDTO> pageData = response.getData();

        model.addAttribute("rows", pageData);
        model.addAttribute("totalPages", response.getPagination().getTotalPage());
        model.addAttribute("totalItems", response.getPagination().getTotalRecord());

        // giữ lại filter trên UI
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);

        return "operator/booking/bookings";
    }


}
