package doan.cuoiky.nhom1.dtos.reponse.trip;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public interface TripSearchProjection {

  String getRoutesFromProvince();

  String getRoutesToProvince();

  Long getTripsId();

  UUID getTripsUuid();

  Instant getTripsDepartureDate();

  String getTripsDepartureTime();

  String getTripsDuration();

  String getTripsArrivalTime();

  BigDecimal getTripsBasePrice();

  Integer getTripsAvailableSeats();

  Long getOperatorsId();

  String getOperatorsName();

  String getOperatorsLogoUrl();

  String getOperatorsDescription();

  String getVehiclesType();
}
