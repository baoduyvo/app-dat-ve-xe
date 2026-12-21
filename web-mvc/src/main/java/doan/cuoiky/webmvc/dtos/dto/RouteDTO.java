package doan.cuoiky.webmvc.dtos.dto;

import java.math.BigDecimal;

public class RouteDTO {
    private String uuid;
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

    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFromProvince() { return fromProvince; }
    public void setFromProvince(String fromProvince) { this.fromProvince = fromProvince; }

    public String getFromCity() { return fromCity; }
    public void setFromCity(String fromCity) { this.fromCity = fromCity; }

    public String getToProvince() { return toProvince; }
    public void setToProvince(String toProvince) { this.toProvince = toProvince; }

    public String getToCity() { return toCity; }
    public void setToCity(String toCity) { this.toCity = toCity; }

    public BigDecimal getDistanceKm() { return distanceKm; }
    public void setDistanceKm(BigDecimal distanceKm) { this.distanceKm = distanceKm; }

    public Integer getEstimatedDurationMinutes() { return estimatedDurationMinutes; }
    public void setEstimatedDurationMinutes(Integer estimatedDurationMinutes) { this.estimatedDurationMinutes = estimatedDurationMinutes; }

    public Boolean getIsPopular() { return isPopular; }
    public void setIsPopular(Boolean popular) { isPopular = popular; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean active) { isActive = active; }
}
