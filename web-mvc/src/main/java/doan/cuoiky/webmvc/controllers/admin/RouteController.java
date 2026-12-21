package doan.cuoiky.webmvc.controllers.admin;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.HeaderPaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.DropoffResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.PickupResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.dropoff.DropoffPointCreateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.pickup.PickupPointCreateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteCreateResponse;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteUpdateRequestDTO;
import doan.cuoiky.webmvc.services.RouteService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/routes")
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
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
        BaseResponse<PaginationResult<RouteResponseDTO>> res = routeService.getRoutesPage(page0, pageSize);

        if (res != null) {
            PaginationResult<RouteResponseDTO> pageData = res.getData();
            List<RouteResponseDTO> rows = res.getData().getData();
            model.addAttribute("rows", rows);
            model.addAttribute("page", currentPage);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("totalPages", pageData.getPageableData().getTotalPage());
            model.addAttribute("totalItems", pageData.getPageableData().getTotalRecord());
            return "admin/route/routes";
        } else {
            return "redirect:/auth/login?error=1";
        }
    }

    @GetMapping("/create")
    public String createPage(Model model) {
        RouteCreateResponse req = new RouteCreateResponse();
        req.setActive(true);
        req.setPopular(true);
        model.addAttribute("form", req);
        model.addAttribute("pageTitle", "Create Route");
        return "admin/route/create";
    }

    @PostMapping("/create")
    public String doCreate(
            @ModelAttribute("form") RouteCreateResponse form,
            Model model
    ) {
        if (routeService.createRoute(form) == null) {
            model.addAttribute("errorMessage", "Create route failed");
            return "admin/route/create";
        }
        model.addAttribute("errorMessage", "Create route success");
        return "redirect:/admin/routes";
    }

    @GetMapping("/edit/{id}")
    public String getRouteIdPage(@PathVariable("id") Integer id, Model model) {
        RouteUpdateRequestDTO req = new RouteUpdateRequestDTO();
        RouteResponseDTO res = routeService.getRouteId(id).getData();
        if (res != null) {
            if (res.getRoute() != null) {
                req.setName(res.getRoute().getName());
                req.setFromProvince(res.getRoute().getFromProvince());
                req.setFromCity(res.getRoute().getFromCity());
                req.setToProvince(res.getRoute().getToProvince());
                req.setToCity(res.getRoute().getToCity());
                req.setDistanceKm(res.getRoute().getDistanceKm());
                req.setEstimatedDurationMinutes(
                        res.getRoute().getEstimatedDurationMinutes()
                );
                req.setActive(res.getRoute().getIsActive());
                req.setPopular(res.getRoute().getIsPopular());
            }
            model.addAttribute("id", id);
            model.addAttribute("form", req);
            model.addAttribute("pageTitle", "Edit Route");
            return "admin/route/edit";
        }
        return "redirect:/admin/routes";
    }

    @PostMapping("/update/{id}")
    public String doUpdate(
            @ModelAttribute("form") RouteUpdateRequestDTO form,
            @PathVariable("id") Integer id,
            Model model
    ) {
        if (routeService.updateRoute(id, form) == null) {
            model.addAttribute("errorMessage", "Update route failed");
            return "admin/route/create";
        }
        model.addAttribute("errorMessage", "Update route success");
        return "redirect:/admin/routes";
    }

    @GetMapping("/delete/{id}")
    public String deleteRouteId(@PathVariable("id") Integer id, Model model) {
        if (routeService.deleteRouteId(id).getData() == null) {
            model.addAttribute("errorMessage", "Delete route success");
        }
        return "redirect:/admin/routes";
    }

    @GetMapping("/{id}/pick-ups")
    public String getPickUpsRouteId(
            @PathVariable("id") Integer id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        BaseResponse<HeaderPaginationResult<RouteResponseDTO, PickupResponseDTO>> data = routeService.getPickUpsRouteId(id);
        if (data.getData() == null) {

            model.addAttribute("errorMessage", "Get Pick Ups success");
            return "redirect:/admin/routes";
        }
        model.addAttribute("id", id);
        model.addAttribute("route", data.getData().getContext().getRoute());
        model.addAttribute("pickups", data.getData().getData().getData());
        return "admin/route/pickup_point/pickups";
    }

    @GetMapping("/{id}/pick-ups/create")
    public String createPickup(
            Model model,
            @PathVariable("id") Integer id
    ) {

        PickupPointCreateRequestDTO req = new PickupPointCreateRequestDTO();
        req.setActive(true);
        model.addAttribute("id", id);
        model.addAttribute("form", req);
        model.addAttribute("pageTitle", "Create Pick-up");
        return "admin/route/pickup_point/create";
    }

    @PostMapping("/{id}/pick-ups/create")
    public String doCreate(
            @PathVariable("id") Integer id,
            @ModelAttribute("form") PickupPointCreateRequestDTO form,
            Model model
    ) {
        if (routeService.createPickup(form, id) == null) {
            model.addAttribute("errorMessage", "Create pick-up-point failed");
            return "redirect:/admin/routes/" + id + "/pick-ups";
        }
        model.addAttribute("errorMessage", "Create pick-up-point success");
        return "redirect:/admin/routes";
    }

    @GetMapping("/{id}/drop-offs")
    public String getDropOffsRouteId(
            @PathVariable("id") Integer id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        BaseResponse<HeaderPaginationResult<RouteResponseDTO, DropoffResponseDTO>> data = routeService.getDropOffsRouteId(id);
        if (data.getData() == null) {

            model.addAttribute("errorMessage", "Get Pick Ups success");
            return "redirect:/admin/routes";
        }
        model.addAttribute("route", data.getData().getContext().getRoute());
        model.addAttribute("dropoffs", data.getData().getData().getData());
        return "admin/route/dropoff_point/dropoffs";
    }

    @GetMapping("/{id}/drop-offs/create")
    public String createDropoff(
            Model model,
            @PathVariable("id") Integer id
    ) {

        DropoffPointCreateRequestDTO req = new DropoffPointCreateRequestDTO();
        req.setActive(true);
        model.addAttribute("id", id);
        model.addAttribute("form", req);
        model.addAttribute("pageTitle", "Create Drop-off-point");
        return "admin/route/dropoff_point/create";
    }

    @PostMapping("/{id}/drop-offs/create")
    public String doCreate(
            @PathVariable("id") Integer id,
            @ModelAttribute("form") DropoffPointCreateRequestDTO form,
            Model model
    ) {
        if (routeService.createDropoff(form, id) == null) {
            model.addAttribute("errorMessage", "Create Drop-off-point failed");
            return "redirect:/admin/routes/" + id + "/dropoff";
        }
        model.addAttribute("errorMessage", "Create Drop-off-point success");
        return "redirect:/admin/routes";
    }
}
