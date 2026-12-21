package doan.cuoiky.webmvc.controllers.admin;

import doan.cuoiky.webmvc.dtos.reponse.admin.point.DropoffResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.point.PickupResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.dropoff.DropoffPointUpdateRequestDTO;
import doan.cuoiky.webmvc.dtos.request.admin.pickup.PickupPointUpdateRequestDTO;
import doan.cuoiky.webmvc.services.DropoffService;
import doan.cuoiky.webmvc.services.PickupPointService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/drop-offs")
public class DropoffController {

    private final DropoffService dropoffService;

    public DropoffController(DropoffService dropoffService) {
        this.dropoffService = dropoffService;
    }


    @GetMapping("/edit/{id}")
    public String DropoffPointUpdateRequestDTO(@PathVariable("id") Integer id, Model model) {
        DropoffPointUpdateRequestDTO req = new DropoffPointUpdateRequestDTO();
        DropoffResponseDTO res = dropoffService.getDropoffId(id).getData();
        if (res != null) {
            if (res.getDropoff() != null) {
               req.setLocationName(res.getDropoff().getLocationName());
               req.setAddress(res.getDropoff().getAddress());
               req.setDisplayOrder(res.getDropoff().getDisplayOrder());
               req.setLatitude(res.getDropoff().getLatitude());
               req.setLongitude(res.getDropoff().getLongitude());
                req.setActive(res.getDropoff().getActive());
            }
            model.addAttribute("id", id);
            model.addAttribute("form", req);
            model.addAttribute("pageTitle", "Edit Dropoff Point");
            return "admin/route/dropoff_point/edit";
        }
        return "redirect:/admin/routes";
    }
    @PostMapping("/update/{id}")
    public String doUpdate(
            @ModelAttribute("form") DropoffPointUpdateRequestDTO form,
            @PathVariable("id") Integer id,
            Model model
    ) {
        if (dropoffService.updateDropoff(id, form) == null) {
            model.addAttribute("errorMessage", "Update drop-off point failed");
        }
        model.addAttribute("errorMessage", "Update drop-off point success");
        return "redirect:/admin/routes";
    }
    @GetMapping("/delete/{id}")
    public String deleteDropoffPointId(@PathVariable("id") Integer id, Model model) {
        if (dropoffService.deleteDropoffId(id).getData() == null) {
            model.addAttribute("errorMessage", "Delete drop-off success");
        }
        return "redirect:/admin/routes";
    }






}
