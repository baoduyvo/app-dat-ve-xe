package doan.cuoiky.webmvc.dtos.dto;

import java.util.Map;
import java.util.UUID;

public class VehicleDTO {
    private UUID uuid;
    private Long id;
    private String plateNumber;
    private String vehicleType;
    private String brand;
    private String model;
    private Integer manufactureYear;
    private Integer totalSeats;
    private Integer floorCount;
    private Map<String, Object> amenities;
    private Map<String, Object> seatMapConfig;
    private Boolean active;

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

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getManufactureYear() {
        return manufactureYear;
    }

    public void setManufactureYear(Integer manufactureYear) {
        this.manufactureYear = manufactureYear;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }

    public Integer getFloorCount() {
        return floorCount;
    }

    public void setFloorCount(Integer floorCount) {
        this.floorCount = floorCount;
    }

    public Map<String, Object> getAmenities() {
        return amenities;
    }

    public void setAmenities(Map<String, Object> amenities) {
        this.amenities = amenities;
    }

    public Map<String, Object> getSeatMapConfig() {
        return seatMapConfig;
    }

    public void setSeatMapConfig(Map<String, Object> seatMapConfig) {
        this.seatMapConfig = seatMapConfig;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public VehicleDTO(UUID uuid, Long id, String plateNumber, String vehicleType, String brand, String model, Integer manufactureYear, Integer totalSeats, Integer floorCount, Map<String, Object> amenities, Map<String, Object> seatMapConfig, Boolean active) {
        this.uuid = uuid;
        this.id = id;
        this.plateNumber = plateNumber;
        this.vehicleType = vehicleType;
        this.brand = brand;
        this.model = model;
        this.manufactureYear = manufactureYear;
        this.totalSeats = totalSeats;
        this.floorCount = floorCount;
        this.amenities = amenities;
        this.seatMapConfig = seatMapConfig;
        this.active = active;
    }

    public VehicleDTO() {
    }
}
