package doan.cuoiky.webmvc.dtos.reponse.operator;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OperatorRevenueResponseDTO {
    private BigDecimal totalRevenue;
    private Long totalTripsToday;
    private Long totalTicketsBookedToday;
    private Long activeVehicles;
    private String statDate;

    public OperatorRevenueResponseDTO() {
    }

    public OperatorRevenueResponseDTO(String statDate, BigDecimal totalRevenue, Long totalTripsToday, Long totalTicketsBookedToday, Long activeVehicles) {
        this.statDate = statDate;
        this.totalRevenue = totalRevenue;
        this.totalTripsToday = totalTripsToday;
        this.totalTicketsBookedToday = totalTicketsBookedToday;
        this.activeVehicles = activeVehicles;
    }

    public String getStatDate() {
        return statDate;
    }

    public void setStatDate(String statDate) {
        this.statDate = statDate;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public Long getTotalTripsToday() {
        return totalTripsToday;
    }

    public void setTotalTripsToday(Long totalTripsToday) {
        this.totalTripsToday = totalTripsToday;
    }

    public Long getTotalTicketsBookedToday() {
        return totalTicketsBookedToday;
    }

    public void setTotalTicketsBookedToday(Long totalTicketsBookedToday) {
        this.totalTicketsBookedToday = totalTicketsBookedToday;
    }

    public Long getActiveVehicles() {
        return activeVehicles;
    }

    public void setActiveVehicles(Long activeVehicles) {
        this.activeVehicles = activeVehicles;
    }
}
