package doan.cuoiky.nhom1.controllers.operator;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import doan.cuoiky.nhom1.facade.operator_booking.OperatorBookingFacade;
import doan.cuoiky.nhom1.services.operator.OperatorService;
import doan.cuoiky.nhom1.services.route.RouteService;
import doan.cuoiky.nhom1.services.seat.SeatService;
import doan.cuoiky.nhom1.services.trip.TripService;
import doan.cuoiky.nhom1.services.user.UserService;
import doan.cuoiky.nhom1.services.vehicle.VehicleService;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.support.ControllerTestBase;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;

class OperatorControllersTest extends ControllerTestBase {
  private static final String VEHICLE =
      "{\"plateNumber\":\"51B-1\",\"vehicleType\":\"GIUONG\",\"optionId\":4,\"totalSeats\":34}";
  private static final String TRIP =
      """
      {"tripCode":"T1","departureTime":"2030-01-01T08:00:00Z","arrivalTime":"2030-01-01T14:00:00Z",
       "basePrice":200000,"totalSeats":34,"availableSeats":34,"status":"SCHEDULED",
       "published":true,"vehicleId":3,"routeId":10}
      """;

  @Mock TripService tripService;
  @Mock VehicleService vehicleService;
  @Mock SeatService seatService;
  @Mock OperatorService operatorService;
  @Mock RouteService routeService;
  @Mock UserService userService;
  @Mock OperatorBookingFacade operatorBookingFacade;

  @Override
  protected Object controller() {
    return new TripController(tripService);
  }

  private void use(Object controller) {
    mvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void trips() throws Exception {
    String path = "/api/v1/trips";
    mvc.perform(json(post(path), TRIP)).andExpect(status().isOk());
    mvc.perform(get(path + "/5")).andExpect(status().isOk());
    mvc.perform(json(put(path + "/5"), TRIP)).andExpect(status().isOk());
    mvc.perform(delete(path + "/5")).andExpect(status().isOk());
    mvc.perform(json(post(path + "/bulk-create"), "{\"trips\":[" + TRIP + "]}"))
        .andExpect(status().isOk());
    verify(tripService).create(any());
    verify(tripService).getById(5L);
    verify(tripService).update(eq(5L), any());
    verify(tripService).delete(5L);
    verify(tripService).bulkCreate(any());
  }

  @ParameterizedTest
  @ValueSource(strings = {"{\"trips\":[]}", "{\"trips\":[{}]}"})
  void bulkCreateValidatesEveryTrip(String body) throws Exception {
    mvc.perform(json(post("/api/v1/trips/bulk-create"), body)).andExpect(status().isBadRequest());
    verifyNoInteractions(tripService);
  }

  @Test
  void vehicles() throws Exception {
    use(new VehicleController(vehicleService, seatService));
    String path = "/api/v1/vehicles";
    mvc.perform(json(post(path), VEHICLE)).andExpect(status().isOk());
    mvc.perform(get(path + "/3")).andExpect(status().isOk());
    mvc.perform(json(put(path + "/3"), VEHICLE)).andExpect(status().isOk());
    mvc.perform(delete(path + "/3")).andExpect(status().isOk());
    mvc.perform(get(path + "/options")).andExpect(status().isOk());
    mvc.perform(get(path + "/3/seats")).andExpect(status().isOk());
    verify(vehicleService).create(any());
    verify(vehicleService).getById(3L);
    verify(vehicleService).update(eq(3L), any());
    verify(vehicleService).delete(3L);
    verify(vehicleService).options();
    verify(seatService).getListSeatsByVehicleId(3L);
  }

  @Test
  void home() throws Exception {
    use(new HomeOperatorController(operatorService, routeService));
    for (String page : List.of("dashboard", "trips", "vehicles", "routes")) {
      mvc.perform(get("/api/v1/operators/" + page)).andExpect(status().isOk());
    }
    mvc.perform(
            multipart("/api/v1/operators/register")
                .file(new MockMultipartFile("file", new byte[] {1}))
                .param("email", "op@test.vn"))
        .andExpect(status().isOk());
    verify(operatorService).getDashboardOverview();
    verify(operatorService).getTrips();
    verify(operatorService).getVehicles();
    verify(routeService).list(0, 10);
    verify(operatorService).register(argThat(r -> "op@test.vn".equals(r.getEmail())), any());
  }

  @Test
  void profile() throws Exception {
    use(new OperatorProfileController(userService));
    String path = "/api/v1/operator/profile";
    mvc.perform(get(path)).andExpect(status().isOk());
    mvc.perform(json(put(path), "{\"fullName\":\"An\"}")).andExpect(status().isOk());
    mvc.perform(
            json(
                put(path + "/change-password"),
                """
                {"oldPassword":"matkhaucu","newPassword":"Matkhaumoi1","confirmPassword":"Matkhaumoi1"}
                """))
        .andExpect(status().isOk());
    mvc.perform(
            multipart(HttpMethod.PUT, path + "/logo-url")
                .file(new MockMultipartFile("file", new byte[] {1})))
        .andExpect(status().isOk());
    verify(userService).getCurrentUserLogin();
    verify(userService).updateProfile(any());
    verify(userService).changePassword(any());
    verify(userService).updateOperatorLogoUrl(any(MultipartFile.class));
  }

  @Test
  void bookings() throws Exception {
    use(new OperatorBookingController(operatorBookingFacade));
    String path = "/api/v1/operator/bookings";
    mvc.perform(get(path).param("status", "PENDING").param("page", "2")).andExpect(status().isOk());
    mvc.perform(get(path + "/1")).andExpect(status().isOk());
    mvc.perform(get(path + "/trip/5")).andExpect(status().isOk());
    mvc.perform(get(path + "/statistics").param("fromDate", "2026-01-01T00:00:00Z"))
        .andExpect(status().isOk());
    verify(operatorBookingFacade)
        .getOperatorBookings(
            argThat(r -> r.getStatus() == BookingStatus.PENDING && r.getPage() == 2));
    verify(operatorBookingFacade).getOperatorBookingDetail(1L);
    verify(operatorBookingFacade).getBookingsByTrip(5L);
    verify(operatorBookingFacade).getBookingStatistics(Instant.parse("2026-01-01T00:00:00Z"), null);
  }
}
