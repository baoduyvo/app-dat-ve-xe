package doan.cuoiky.webmvc.controllers.admin;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.PickupResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.pickup.PickupPointCreateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.pickup.PickupPointUpdateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteCreateResponse;
import doan.cuoiky.webmvc.dtos.request.admin.routes.RouteUpdateRequestDTO;
import doan.cuoiky.webmvc.services.PickupPointService;
import doan.cuoiky.webmvc.services.RouteService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/pick-ups")
public class PickupController {

    private final PickupPointService pickupPointService;

    public PickupController(PickupPointService pickupPointService) {
        this.pickupPointService = pickupPointService;
    }


    @GetMapping("/edit/{id}")
    public String PickupPointUpdateRequestDTO(@PathVariable("id") Integer id, Model model) {
        PickupPointUpdateRequestDTO req = new PickupPointUpdateRequestDTO();
        PickupResponseDTO res = pickupPointService.getPickupId(id).getData();
        if (res != null) {
            if (res.getPickup() != null) {
               req.setLocationName(res.getPickup().getLocationName());
               req.setAddress(res.getPickup().getAddress());
               req.setDisplayOrder(res.getPickup().getDisplayOrder());
               req.setLatitude(res.getPickup().getLatitude());
               req.setLongitude(res.getPickup().getLongitude());
                req.setActive(res.getPickup().getActive());
            }
            model.addAttribute("id", id);
            model.addAttribute("form", req);
            model.addAttribute("pageTitle", "Edit Pickup Point");
            return "admin/route/pickup_point/edit";
        }
        return "redirect:/admin/routes";
    }
    @PostMapping("/update/{id}")
    public String doUpdate(
            @ModelAttribute("form") PickupPointUpdateRequestDTO form,
            @PathVariable("id") Integer id,
            Model model
    ) {
        if (pickupPointService.updatePickup(id, form) == null) {
            model.addAttribute("errorMessage", "Update pick-up point failed");
        }
        model.addAttribute("errorMessage", "Update pick-up point success");
        return "redirect:/admin/routes";
    }
    @GetMapping("/delete/{id}")
    public String deletePickupPointId(@PathVariable("id") Integer id, Model model) {
        if (pickupPointService.deletePickupPointId(id).getData() == null) {
            model.addAttribute("errorMessage", "Delete pick-up point success");
        }
        return "redirect:/admin/routes";
    }






}
