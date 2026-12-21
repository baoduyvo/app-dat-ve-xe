package doan.cuoiky.nhom1.shared.error.booking;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum TicketErrorCode {
  TICKET_GENERATION_FAILED(
      "TICKET.001", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to generate ticket"),
  ;

  private final AbstractErrorCode delegate;

  TicketErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
