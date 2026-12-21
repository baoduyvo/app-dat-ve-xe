package doan.cuoiky.webmvc.controllers.admin;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.DashboardResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.operators.OperatorResponseDTO;
import doan.cuoiky.webmvc.services.DashboardService;

import doan.cuoiky.webmvc.services.OperatorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final DashboardService dashboardService;
    private final OperatorService operatorService;

    public AdminDashboardController(DashboardService dashboardService, OperatorService operatorService) {
        this.dashboardService = dashboardService;
        this.operatorService = operatorService;
    }

    @GetMapping({"/", "/dashboard", ""})
    public String dashboard(Model model) {
        BaseResponse<DashboardResponseDTO> dash = dashboardService.getDashboard();
        model.addAttribute("dash", dash.getData());
        return "admin/dashboard";
    }

    @GetMapping("/operators")
    public String index(
            Model model,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        int currentPage = Math.max(1, page);
        int pageSize = Math.max(1, size);

        int page0 = currentPage - 1;
        BaseResponse<PaginationResult<OperatorResponseDTO>> res = operatorService.getOperators(page0, pageSize);

        if (res != null) {
            PaginationResult<OperatorResponseDTO> pageData = res.getData();
            List<OperatorResponseDTO> rows = res.getData().getData();
            model.addAttribute("rows", rows);
            model.addAttribute("page", currentPage);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("totalPages", pageData.getPageableData().getTotalPage());
            model.addAttribute("totalItems", pageData.getPageableData().getTotalRecord());
            return "admin/operator/operators";
        } else {
            return "redirect:/auth/login?error=1";
        }
    }

    @GetMapping("/operators/{id}/active")
    public String verifyOperator(
            Model model,@PathVariable("id") Long id
    ) {
        if (operatorService.isVerifyOperators(id) == null) {
            model.addAttribute("errorMessage", "Active Operator failed");
        }
        model.addAttribute("errorMessage", "Active Operator success");
        return "redirect:/admin/dashboard";
    }
}
