package doan.cuoiky.webmvc.dtos.dto;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

public class TripDTO {
    private UUID uuid;
    private Long id;
    private String tripCode;
    private Date departureTime;
    private Date arrivalTime;
    private BigDecimal basePrice;
    private Integer totalSeats;
    private Integer availableSeats;
    private String status;
    private Boolean published;

    public TripDTO() {
    }

    public TripDTO(UUID uuid, Long id, String tripCode, Date departureTime, Date arrivalTime, BigDecimal basePrice, Integer totalSeats, Integer availableSeats, String status, Boolean published) {
        this.uuid = uuid;
        this.id = id;
        this.tripCode = tripCode;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.basePrice = basePrice;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.status = status;
        this.published = published;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTripCode() {
        return tripCode;
    }

    public void setTripCode(String tripCode) {
        this.tripCode = tripCode;
    }

    public Date getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(Date departureTime) {
        this.departureTime = departureTime;
    }

    public Date getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(Date arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getPublished() {
        return published;
    }

    public void setPublished(Boolean published) {
        this.published = published;
    }
}
