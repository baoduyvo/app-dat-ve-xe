package doan.cuoiky.webmvc.dtos.request.admin.routes;

import java.math.BigDecimal;

public class RouteCreateResponse {
    private Long id;
    private String name;
    private String fromProvince;
    private String fromCity;
    private String toProvince;
    private String toCity;
    private BigDecimal distanceKm;
    private Integer estimatedDurationMinutes;
    private Boolean isPopular;
    private Boolean isActive;

    public RouteCreateResponse() {
    }

    public RouteCreateResponse(Long id, String name, String fromProvince, String fromCity, String toProvince, String toCity, BigDecimal distanceKm, Integer estimatedDurationMinutes, Boolean isPopular, Boolean isActive) {
        this.id = id;
        this.name = name;
        this.fromProvince = fromProvince;
        this.fromCity = fromCity;
        this.toProvince = toProvince;
        this.toCity = toCity;
        this.distanceKm = distanceKm;
        this.estimatedDurationMinutes = estimatedDurationMinutes;
        this.isPopular = isPopular;
        this.isActive = isActive;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFromProvince() {
        return fromProvince;
    }

    public void setFromProvince(String fromProvince) {
        this.fromProvince = fromProvince;
    }

    public String getFromCity() {
        return fromCity;
    }

    public void setFromCity(String fromCity) {
        this.fromCity = fromCity;
    }

    public String getToProvince() {
        return toProvince;
    }

    public void setToProvince(String toProvince) {
        this.toProvince = toProvince;
    }

    public String getToCity() {
        return toCity;
    }

    public void setToCity(String toCity) {
        this.toCity = toCity;
    }

    public BigDecimal getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(BigDecimal distanceKm) {
        this.distanceKm = distanceKm;
    }

    public Integer getEstimatedDurationMinutes() {
        return estimatedDurationMinutes;
    }

    public void setEstimatedDurationMinutes(Integer estimatedDurationMinutes) {
        this.estimatedDurationMinutes = estimatedDurationMinutes;
    }

    public Boolean getPopular() {
        return isPopular;
    }

    public void setPopular(Boolean popular) {
        isPopular = popular;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }
}
