package doan.cuoiky.webmvc.controllers.admin;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.PageableData;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.user.UserRolesResponse;
import doan.cuoiky.webmvc.dtos.request.admin.users.AdminCreateUserRequestDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.user.UserResponseDTO;
import doan.cuoiky.webmvc.services.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String index(Model model,
                        HttpSession session,
                        @RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "10") int size) {
        int currentPage = Math.max(1, page);
        int pageSize = Math.max(1, size);

        int page0 = currentPage - 1;
        BaseResponse<PaginationResult<UserRolesResponse>> res = userService.getUsersPage(page0, pageSize);
        if (res != null) {
            List<UserRolesResponse> rows = res.getData().getData();
            model.addAttribute("rows", rows);
            model.addAttribute("page", currentPage);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("totalPages", 0);
            model.addAttribute("totalItems", 0);
            return "admin/user/users";
        } else {
            return "redirect:/auth/login?error=1";
        }
    }

    @GetMapping("/create")
    public String createPage(Model model) {
        model.addAttribute("form", new AdminCreateUserRequestDTO());
        model.addAttribute("pageTitle", "Create User");
        return "admin/user/create";
    }

    @PostMapping("/create")
    public String doCreate(
            @ModelAttribute("form") AdminCreateUserRequestDTO form,
            Model model
    ) {
        if (userService.createAdminUser(form) == null) {
            model.addAttribute("errorMessage", "Create user failed. Check token / backend log.");
            return "admin/user/create";
        }
        return "redirect:/admin/users";
    }
}
