package doan.cuoiky.nhom1.dtos.reponse.seats;

import java.math.BigDecimal;
import java.time.Instant;

public interface SeatLayoutProjection {

  Long getSeatInstanceId();

  String getSeatNumber();

  String getSeatType();

  Integer getFloorNumber();

  Integer getRowNumber();

  Integer getColumnNumber();

  BigDecimal getPrice();

  String getStatus();

  Instant getHeldUntil();

  Boolean getIsHeldByMe();

  Long getTripId();

  Integer getFloorCount();
}
