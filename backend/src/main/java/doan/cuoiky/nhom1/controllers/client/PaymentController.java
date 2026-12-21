package doan.cuoiky.nhom1.controllers.client;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentCallbackResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentUrlResponseDTO;
import doan.cuoiky.nhom1.dtos.request.payment.PaymentRequestDTO;
import doan.cuoiky.nhom1.facade.payment.PaymentFacade;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import doan.cuoiky.nhom1.shared.util.ClientIpUtils;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
@Tag(name = "Client - Payment Management", description = "APIs for payment flow")
public class PaymentController {

  private final PaymentFacade paymentFacade;

  @ApiOrder(value = 1)
  @PostMapping("/create-url")
  @Operation(
      summary = "Create payment URL",
      description = "Generate payment URL for VNPay or PayPal")
  public ResponseEntity<BaseResponse<PaymentUrlResponseDTO>> createPaymentUrl(
      HttpServletRequest request, @RequestBody PaymentRequestDTO requestDTO) {

    String clientIp = ClientIpUtils.getClientIp(request);
    BaseResponse<PaymentUrlResponseDTO> response =
        paymentFacade.createPaymentUrl(requestDTO, clientIp);

    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 2)
  @GetMapping("/{id}")
  @Operation(
      summary = "Get payment details by ID",
      description = "Retrieve payment information by payment ID")
  public ResponseEntity<BaseResponse<PaymentDetailResponseDTO>> getPaymentById(
      @PathVariable Long id) {

    BaseResponse<PaymentDetailResponseDTO> response = paymentFacade.getPaymentDetail(id);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 3)
  @GetMapping("/by-booking/{bookingId}")
  @Operation(
      summary = "Get payment by booking ID",
      description = "Retrieve payment information by booking ID")
  public ResponseEntity<BaseResponse<PaymentDetailResponseDTO>> getPaymentByBookingId(
      @PathVariable Long bookingId) {

    BaseResponse<PaymentDetailResponseDTO> response =
        paymentFacade.getPaymentDetailByBookingId(bookingId);

    return ResponseEntity.ok(response);
  }

  @Hidden
  @GetMapping("/vn-pay/callback")
  public ResponseEntity<String> vnPayCallback(@RequestParam Map<String, String> params)
      throws IOException {

    BaseResponse<PaymentCallbackResponseDTO> response = paymentFacade.handleVNPayCallback(params);
    log.info(
        "VNPay Callback | status={} | message={}", response.getStatus(), response.getMessage());

    String htmlTemplate = loadHtmlTemplate("payment-result.html");
    return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(htmlTemplate);
  }

  @Hidden
  @GetMapping("/paypal/callback")
  public ResponseEntity<String> payPalSuccessCallback(
      @RequestParam("paymentId") String paymentId,
      @RequestParam("PayerID") String payerId,
      @RequestParam("bookingId") Long bookingId)
      throws IOException {

    BaseResponse<PaymentCallbackResponseDTO> response =
        paymentFacade.handlePayPalCallback(paymentId, payerId, bookingId);
    log.info(
        "PayPal Callback | status={} | message={}", response.getStatus(), response.getMessage());

    String htmlTemplate = loadHtmlTemplate("payment-result.html");
    return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(htmlTemplate);
  }

  @Hidden
  @GetMapping("/paypal/cancel")
  public ResponseEntity<String> payPalCancelCallback(@RequestParam("bookingId") Long bookingId)
      throws IOException {

    BaseResponse<PaymentCallbackResponseDTO> response = paymentFacade.handlePayPalCancel(bookingId);
    log.info("PayPal Cancel | status={} | message={}", response.getStatus(), response.getMessage());

    String htmlTemplate = loadHtmlTemplate("payment-cancelled.html");
    return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(htmlTemplate);
  }

  // ==================== PRIVATE HELPER METHODS ====================

  private String loadHtmlTemplate(String filename) throws IOException {
    ClassPathResource resource = new ClassPathResource("templates/" + filename);
    return StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
  }
}
