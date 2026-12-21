package doan.cuoiky.nhom1.dtos.reponse.operator;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface OperatorRevenueProjection {
  LocalDate getStatDate();

  BigDecimal getTotalRevenue();

  Long getTotalTripsToday();

  Long getTotalTicketsBookedToday();

  Long getActiveVehicles();
}
