package doan.cuoiky.webmvc.dtos.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class SeatDTO {
    private UUID uuid;
    private Long id;
    private String seatNumber;
    private String seatType;
    private Integer floorNumber;
    private Integer rowNumber;
    private Integer columnNumber;
    private BigDecimal priceMultiplier;
    private Boolean isAvailable;

    public SeatDTO() {
    }

    public SeatDTO(UUID uuid, Long id, String seatNumber, String seatType, Integer floorNumber, Integer rowNumber, Integer columnNumber, BigDecimal priceMultiplier, Boolean isAvailable) {
        this.uuid = uuid;
        this.id = id;
        this.seatNumber = seatNumber;
        this.seatType = seatType;
        this.floorNumber = floorNumber;
        this.rowNumber = rowNumber;
        this.columnNumber = columnNumber;
        this.priceMultiplier = priceMultiplier;
        this.isAvailable = isAvailable;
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

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public String getSeatType() {
        return seatType;
    }

    public void setSeatType(String seatType) {
        this.seatType = seatType;
    }

    public Integer getFloorNumber() {
        return floorNumber;
    }

    public void setFloorNumber(Integer floorNumber) {
        this.floorNumber = floorNumber;
    }

    public Integer getRowNumber() {
        return rowNumber;
    }

    public void setRowNumber(Integer rowNumber) {
        this.rowNumber = rowNumber;
    }

    public Integer getColumnNumber() {
        return columnNumber;
    }

    public void setColumnNumber(Integer columnNumber) {
        this.columnNumber = columnNumber;
    }

    public BigDecimal getPriceMultiplier() {
        return priceMultiplier;
    }

    public void setPriceMultiplier(BigDecimal priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }

    public Boolean getAvailable() {
        return isAvailable;
    }

    public void setAvailable(Boolean available) {
        isAvailable = available;
    }
}
