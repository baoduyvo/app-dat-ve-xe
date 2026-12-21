package doan.cuoiky.webmvc.controllers.auth;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.auth.LoginResponseDTO;
import doan.cuoiky.webmvc.services.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(Model model,
                            @RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout) {
        model.addAttribute("pageTitle", "Login");
        if (error != null) model.addAttribute("errorMessage", "Đăng nhập thất bại.");
        if (logout != null) model.addAttribute("successMessage", "Đã đăng xuất.");
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model
    ) {
        BaseResponse<LoginResponseDTO> res = authService.login(email, password);
        if (res == null
                || res.getData() == null
                || res.getData().getToken() == null
                || res.getData().getToken().getAccessToken() == null
                || res.getData().getToken().getAccessToken().isBlank()
                || res.getData().getUser() == null
        ) {
            model.addAttribute("errorMessage", "Login failed");
            return "auth/login";
        }
        session.setAttribute("accessToken", res.getData().getToken().getAccessToken());
        session.setAttribute("refreshToken", res.getData().getToken().getRefreshToken());
        session.setAttribute("currentUser", res.getData().getUser());
        if ("ADMIN".equalsIgnoreCase(
                res.getData()
                        .getUser()
                        .getRole()
        )) {
            return "redirect:/admin";
        }
        return "redirect:/operator";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        if (authService.logout()) {
            session.invalidate();
        }
        return "redirect:/auth/login?logout=1";
    }
}
