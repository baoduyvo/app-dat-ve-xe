package doan.cuoiky.nhom1.controllers.client;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentCallbackResponseDTO;
import doan.cuoiky.nhom1.facade.booking_ticket.BookingTicketFacade;
import doan.cuoiky.nhom1.facade.my_booking.MyBookingFacade;
import doan.cuoiky.nhom1.facade.payment.PaymentFacade;
import doan.cuoiky.nhom1.facade.promotion.PromotionFacade;
import doan.cuoiky.nhom1.facade.refund.RefundFacade;
import doan.cuoiky.nhom1.services.operator.OperatorService;
import doan.cuoiky.nhom1.services.route.RouteService;
import doan.cuoiky.nhom1.services.trip.TripService;
import doan.cuoiky.nhom1.services.user.UserService;
import doan.cuoiky.nhom1.services.vehicle.VehicleService;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.support.ControllerTestBase;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;

class ClientControllersTest extends ControllerTestBase {
  @Mock BookingTicketFacade bookingTicketFacade;
  @Mock MyBookingFacade myBookingFacade;
  @Mock PromotionFacade promotionFacade;
  @Mock RefundFacade refundFacade;
  @Mock PaymentFacade paymentFacade;
  @Mock TripService tripService;
  @Mock RouteService routeService;
  @Mock OperatorService operatorService;
  @Mock VehicleService vehicleService;
  @Mock UserService userService;

  @Override
  protected Object controller() {
    return new BookingTicketController(bookingTicketFacade);
  }

  private void use(Object controller) {
    mvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void searchAndSeats() throws Exception {
    String path = "/api/v1/booking-ticket";
    mvc.perform(get(path + "/from-provinces").param("keyword", "sai")).andExpect(status().isOk());
    mvc.perform(get(path + "/to-provinces")).andExpect(status().isOk());
    mvc.perform(json(post(path + "/trips/search"), "{\"fromProvince\":\"Sai Gon\"}"))
        .andExpect(status().isOk());
    for (String part : List.of("seats", "pick-ups", "drop-offs")) {
      mvc.perform(get(path + "/trips/5/" + part)).andExpect(status().isOk());
    }
    verify(bookingTicketFacade).getFromProvince("sai");
    verify(bookingTicketFacade).getToProvince(null);
    verify(bookingTicketFacade).searchTrips(argThat(r -> "Sai Gon".equals(r.getFromProvince())));
    verify(bookingTicketFacade).getSeatLayoutByTripId(5L);
    verify(bookingTicketFacade).getPickupPointsByTrip(5L);
    verify(bookingTicketFacade).getDropOffsByTrip(5L);
  }

  @Test
  void bookingFlow() throws Exception {
    String path = "/api/v1/booking-ticket";
    for (String action : List.of("hold-seats", "release-seats")) {
      mvc.perform(post(path + "/" + action).param("tripId", "5").param("seatNumbers", "A1", "A2"))
          .andExpect(status().isOk());
    }
    mvc.perform(
            json(
                post(path + "/create"),
                """
                {"tripId":5,"seatNumbers":["A1"],"pickupPointId":1,"dropoffPointId":2,
                 "passengerName":"An","passengerPhone":"0900000001","passengerEmail":"a@test.vn"}
                """))
        .andExpect(status().isOk());
    mvc.perform(post(path + "/1/cancel")).andExpect(status().isOk());
    verify(bookingTicketFacade).holdSeats(5L, List.of("A1", "A2"));
    verify(bookingTicketFacade).releaseSeatsHeldByUser(5L, List.of("A1", "A2"));
    verify(bookingTicketFacade).createBooking(argThat(r -> r.getTripId() == 5L));
    verify(bookingTicketFacade).cancelBooking(1L);
  }

  @Test
  void createBookingRequiresPassengerInfo() throws Exception {
    mvc.perform(json(post("/api/v1/booking-ticket/create"), "{\"tripId\":5}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void myBookings() throws Exception {
    use(new MyBookingController(myBookingFacade));
    String path = "/api/v1/client/my-bookings";
    mvc.perform(json(post(path), "{\"status\":\"CONFIRMED\"}")).andExpect(status().isOk());
    mvc.perform(get(path + "/1")).andExpect(status().isOk());
    mvc.perform(get(path + "/1/cancellation-fee")).andExpect(status().isOk());
    mvc.perform(
            json(post(path + "/1/cancel"), "{\"reason\":\"ban\"}")
                .header("X-Forwarded-For", "9.9.9.9"))
        .andExpect(status().isOk());
    verify(myBookingFacade).getMyBookings(argThat(r -> r.getStatus() == BookingStatus.CONFIRMED));
    verify(myBookingFacade).getMyBookingDetail(1L);
    verify(myBookingFacade).calculateCancellationFee(1L);
    verify(myBookingFacade).cancelMyBooking(1L, "ban", null, "9.9.9.9");
  }

  @Test
  void promotions() throws Exception {
    use(new PromotionController(promotionFacade));
    mvc.perform(get("/api/v1/promotions/active")).andExpect(status().isOk());
    String path = "/api/v1/promotions/validate";
    mvc.perform(json(post(path), "{\"code\":\"SALE10\",\"tripId\":5,\"subtotal\":1000}"))
        .andExpect(status().isOk());
    mvc.perform(json(post(path), "{}")).andExpect(status().isBadRequest());
    verify(promotionFacade).getActivePromotions();
    verify(promotionFacade, times(1)).validatePromotion(any());
  }

  @Test
  void refunds() throws Exception {
    use(new RefundController(refundFacade));
    when(refundFacade.requestRefund(eq(1L), any())).thenReturn(ok());
    when(refundFacade.getRefundDetail(90L)).thenReturn(BaseResponse.error(403, "cam"));
    when(refundFacade.getRefundsByBooking(1L)).thenReturn(ok());
    String path = "/api/v1/refunds";
    mvc.perform(json(post(path + "/request").param("bookingId", "1"), "{\"reason\":\"ban\"}"))
        .andExpect(status().isOk());
    mvc.perform(json(post(path + "/request").param("bookingId", "1"), "{}"))
        .andExpect(status().isBadRequest());
    mvc.perform(get(path + "/90")).andExpect(status().isForbidden());
    mvc.perform(get(path + "/booking/1")).andExpect(status().isOk());
    mvc.perform(get(path + "/my-refunds")).andExpect(status().isOk());
    verify(refundFacade).getUserRefunds();
  }

  @Test
  void payments() throws Exception {
    use(new PaymentController(paymentFacade));
    String path = "/api/v1/payment";
    mvc.perform(
            json(post(path + "/create-url"), "{\"bookingId\":1,\"paymentMethod\":\"VN_PAY\"}")
                .header("X-Forwarded-For", "9.9.9.9"))
        .andExpect(status().isOk());
    mvc.perform(get(path + "/70")).andExpect(status().isOk());
    mvc.perform(get(path + "/by-booking/1")).andExpect(status().isOk());
    verify(paymentFacade).createPaymentUrl(any(), eq("9.9.9.9"));
    verify(paymentFacade).getPaymentDetail(70L);
    verify(paymentFacade).getPaymentDetailByBookingId(1L);
  }

  @Test
  void paymentCallbacksReturnHtml() throws Exception {
    use(new PaymentController(paymentFacade));
    lenient().when(paymentFacade.handleVNPayCallback(any())).thenReturn(callback());
    lenient().when(paymentFacade.handlePayPalCallback(any(), any(), any())).thenReturn(callback());
    lenient().when(paymentFacade.handlePayPalCancel(any())).thenReturn(callback());
    for (String url :
        List.of(
            "vn-pay/callback?vnp_TxnRef=1",
            "paypal/callback?paymentId=P&PayerID=Y&bookingId=1",
            "paypal/cancel?bookingId=1")) {
      mvc.perform(get("/api/v1/payment/" + url))
          .andExpect(status().isOk())
          .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML));
    }
    verify(paymentFacade).handleVNPayCallback(Map.of("vnp_TxnRef", "1"));
    verify(paymentFacade).handlePayPalCallback("P", "Y", 1L);
    verify(paymentFacade).handlePayPalCancel(1L);
  }

  @Test
  void homePages() throws Exception {
    use(new ClientTripHomeController(tripService));
    mvc.perform(get("/api/v1/client/trips/home/popular")).andExpect(status().isOk());
    mvc.perform(get("/api/v1/client/trips/home/featured").param("limit", "3"))
        .andExpect(status().isOk());
    verify(tripService).getPopularRoutes(5);
    verify(tripService).getFeaturedRoutes(3);

    use(new HomeClientController(routeService, operatorService));
    mvc.perform(get("/api/v1/client/home/provinces-popular")).andExpect(status().isOk());
    mvc.perform(get("/api/v1/client/home/operators/20")).andExpect(status().isOk());
    verify(routeService).getsProvincePopular();
    verify(operatorService).getById(20L);
  }

  @Test
  void profile() throws Exception {
    use(new ProfileController(userService));
    String path = "/api/v1/client/profile";
    mvc.perform(get(path)).andExpect(status().isOk());
    mvc.perform(json(put(path), "{\"phoneNumber\":\"abc\"}")).andExpect(status().isBadRequest());
    mvc.perform(json(put(path), "{\"phoneNumber\":\"0900000001\"}")).andExpect(status().isOk());
    mvc.perform(
            json(
                put(path + "/change-password"),
                """
                {"oldPassword":"matkhaucu","newPassword":"Matkhaumoi1","confirmPassword":"Matkhaumoi1"}
                """))
        .andExpect(status().isOk());
    mvc.perform(
            multipart(HttpMethod.PUT, path + "/avatar")
                .file(new MockMultipartFile("file", new byte[] {1})))
        .andExpect(status().isOk());
    verify(userService).getCurrentUserLogin();
    verify(userService, times(1)).updateProfile(any());
    verify(userService).changePassword(any());
    verify(userService).updateAvatar(any(MultipartFile.class));
  }

  @Test
  void operatorRegistration() throws Exception {
    use(new ClientOperatorController(operatorService, vehicleService, tripService));
    String path = "/api/v1/client/operators";
    String trip =
        """
        {"tripCode":"T1","departureTime":"2030-01-01T08:00:00Z",
         "arrivalTime":"2030-01-01T14:00:00Z","basePrice":200000,"totalSeats":34,
         "availableSeats":34,"status":"SCHEDULED","published":true,"vehicleId":3,"routeId":10}
        """;
    mvc.perform(
            multipart(path + "/register")
                .file(new MockMultipartFile("file", new byte[] {1}))
                .param("email", "op@test.vn"))
        .andExpect(status().isOk());
    mvc.perform(
            json(
                post(path + "/vehicles"),
                "{\"plateNumber\":\"51B-1\",\"vehicleType\":\"GIUONG\",\"optionId\":4}"))
        .andExpect(status().isOk());
    mvc.perform(json(post(path + "/trips"), trip)).andExpect(status().isOk());
    mvc.perform(json(post(path + "/trips/bulk-create"), "{\"trips\":[" + trip + "]}"))
        .andExpect(status().isOk());
    mvc.perform(get(path + "/dashboard")).andExpect(status().isOk());
    mvc.perform(get(path + "/bookings")).andExpect(status().isOk());
    verify(operatorService).register(any(), any());
    verify(vehicleService).create(any());
    verify(tripService).create(any());
    verify(tripService).bulkCreate(any());
    verify(operatorService, times(2)).getDashboardOverview();
  }

  private static BaseResponse<PaymentCallbackResponseDTO> callback() {
    return BaseResponse.success(PaymentCallbackResponseDTO.successAlreadyProcessed());
  }
}
