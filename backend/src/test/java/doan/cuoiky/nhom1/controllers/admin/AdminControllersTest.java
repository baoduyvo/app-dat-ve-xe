package doan.cuoiky.nhom1.controllers.admin;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.facade.home.DashboardFacade;
import doan.cuoiky.nhom1.facade.refund.RefundFacade;
import doan.cuoiky.nhom1.services.operator.OperatorService;
import doan.cuoiky.nhom1.services.points.DropoffPointService;
import doan.cuoiky.nhom1.services.points.PickupPointService;
import doan.cuoiky.nhom1.services.route.RouteService;
import doan.cuoiky.nhom1.services.user.UserService;
import doan.cuoiky.nhom1.shared.exception.GlobalExceptionHandling;
import doan.cuoiky.nhom1.support.ControllerTestBase;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Các controller quản trị chỉ chuyển tiếp xuống service: kiểm tra đường dẫn và tham số. */
class AdminControllersTest extends ControllerTestBase {
  private static final String POINT =
      """
      {"locationName":"Ben xe","address":"Q1","latitude":10.5,"longitude":106.5,
       "displayOrder":1,"isActive":true,"routesId":10}
      """;
  private static final String ROUTE =
      """
      {"name":"SG-DL","fromProvince":"SG","fromCity":"SG","toProvince":"DL","toCity":"DL",
       "distanceKm":300.5,"estimatedDurationMinutes":390}
      """;

  @Mock OperatorService operatorService;
  @Mock RouteService routeService;
  @Mock UserService userService;
  @Mock DashboardFacade dashboardFacade;
  @Mock PickupPointService pickupPointService;
  @Mock DropoffPointService dropoffPointService;
  @Mock RefundFacade refundFacade;

  @Override
  protected Object controller() {
    return new RouteController(routeService, pickupPointService, dropoffPointService);
  }

  private void use(Object controller) {
    mvc =
        MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new GlobalExceptionHandling())
            .build();
  }

  @Test
  void routes() throws Exception {
    String path = "/api/v1/routes";
    mvc.perform(json(post(path), ROUTE)).andExpect(status().isOk());
    mvc.perform(get(path)).andExpect(status().isOk());
    mvc.perform(get(path + "/10")).andExpect(status().isOk());
    mvc.perform(json(put(path + "/10"), ROUTE)).andExpect(status().isOk());
    mvc.perform(delete(path + "/10")).andExpect(status().isOk());
    verify(routeService).create(any());
    verify(routeService).list(0, 10);
    verify(routeService).getById(10);
    verify(routeService).update(eq(10), any());
    verify(routeService).delete(10);
  }

  @Test
  void routeValidation() throws Exception {
    mvc.perform(json(post("/api/v1/routes"), "{\"distanceKm\":-1}"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(routeService);
  }

  @Test
  void pointsOfRoute() throws Exception {
    for (String kind : List.of("pick-up-points", "drop-off-points")) {
      String path = "/api/v1/routes/10/" + kind;
      mvc.perform(json(post(path), POINT)).andExpect(status().isOk());
      mvc.perform(get(path).param("page", "1").param("size", "5")).andExpect(status().isOk());
    }
    verify(pickupPointService).create(eq(10), any());
    verify(pickupPointService).list(10, 1, 5);
    verify(dropoffPointService).create(eq(10), any());
    verify(dropoffPointService).list(10, 1, 5);
  }

  @Test
  void pickupPoint() throws Exception {
    use(new PickupController(pickupPointService));
    String path = "/api/v1/pick-up-points/1";
    mvc.perform(get(path)).andExpect(status().isOk());
    mvc.perform(json(put(path), POINT)).andExpect(status().isOk());
    mvc.perform(delete(path)).andExpect(status().isOk());
    verify(pickupPointService).getById(1);
    verify(pickupPointService).update(eq(1), any());
    verify(pickupPointService).delete(1);
  }

  @Test
  void dropoffPoint() throws Exception {
    use(new DropoffController(dropoffPointService));
    String path = "/api/v1/drop-off-points/1";
    mvc.perform(get(path)).andExpect(status().isOk());
    mvc.perform(json(put(path), POINT)).andExpect(status().isOk());
    mvc.perform(delete(path)).andExpect(status().isOk());
    verify(dropoffPointService).getById(1);
    verify(dropoffPointService).update(eq(1), any());
    verify(dropoffPointService).delete(1);
  }

  @Test
  void home() throws Exception {
    use(new HomeAdminController(routeService, operatorService, userService, dashboardFacade));
    for (String page : List.of("dashboard", "users", "operators", "routes")) {
      mvc.perform(get("/api/v1/admin/" + page)).andExpect(status().isOk());
    }
    verify(dashboardFacade).getAdminDashboardOverview();
    verify(userService).list(0, 10);
    verify(operatorService).list(0, 10);
    verify(routeService).list(0, 10);
  }

  @Test
  void verifyOperator() throws Exception {
    use(new AdminOperatorController(operatorService));
    mvc.perform(post("/api/v1/admin/operators/20/verify")).andExpect(status().isOk());
    verify(operatorService).updateVerifyOperator(20L);
  }

  @Test
  void createUser() throws Exception {
    use(new UserController(userService));
    mvc.perform(
            json(
                post("/api/v1/admin/users"),
                """
                {"email":"a@test.vn","phone":"0900000001","password":"matkhau123","role":"CLIENT"}
                """))
        .andExpect(status().isOk());
    verify(userService).create(any());
  }

  @Test
  void refundsUseStatusOfResponse() throws Exception {
    use(new AdminRefundController(refundFacade));
    when(refundFacade.processRefund(eq(90L), any(), eq("9.9.9.9")))
        .thenReturn(BaseResponse.error(500, "loi"));
    when(refundFacade.getRefundDetail(90L)).thenReturn(ok());
    mvc.perform(
            json(post("/api/v1/admin/refunds/90/process"), "{\"approved\":true}")
                .header("X-Forwarded-For", "9.9.9.9"))
        .andExpect(status().isInternalServerError());
    mvc.perform(get("/api/v1/admin/refunds/90")).andExpect(status().isOk());
  }
}
