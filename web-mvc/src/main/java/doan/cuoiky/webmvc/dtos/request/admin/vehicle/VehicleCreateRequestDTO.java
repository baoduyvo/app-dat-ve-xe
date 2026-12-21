package doan.cuoiky.webmvc.dtos.request.admin.vehicle;

import java.util.Map;

public class VehicleCreateRequestDTO {
    private String plateNumber;
    private String vehicleType;
    private String brand;
    private String model;
    private Integer manufactureYear;
    private Map<String, Object> amenities;
    private Map<String, Object> seatMapConfig;
    private Boolean active;
    private Long optionId;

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

    public Long getOptionId() {
        return optionId;
    }

    public void setOptionId(Long optionId) {
        this.optionId = optionId;
    }

    public VehicleCreateRequestDTO(String plateNumber, String vehicleType, String brand, String model, Integer manufactureYear, Map<String, Object> amenities, Map<String, Object> seatMapConfig, Boolean active, Long optionId) {
        this.plateNumber = plateNumber;
        this.vehicleType = vehicleType;
        this.brand = brand;
        this.model = model;
        this.manufactureYear = manufactureYear;
        this.amenities = amenities;
        this.seatMapConfig = seatMapConfig;
        this.active = active;
        this.optionId = optionId;
    }

    public VehicleCreateRequestDTO() {
    }
}
