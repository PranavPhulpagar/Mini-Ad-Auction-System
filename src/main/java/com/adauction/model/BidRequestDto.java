package com.adauction.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class BidRequestDto {

    @NotBlank(message = "publisherId is required")
    private String publisherId;

    @NotBlank(message = "adSlotId is required")
    private String adSlotId;

    @NotBlank(message = "country is required")
    private String country;

    @NotBlank(message = "device is required")
    private String device;

    @NotNull(message = "floorPrice is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "floorPrice must be >= 0")
    private BigDecimal floorPrice;

    public String getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(String publisherId) {
        this.publisherId = publisherId;
    }

    public String getAdSlotId() {
        return adSlotId;
    }

    public void setAdSlotId(String adSlotId) {
        this.adSlotId = adSlotId;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getDevice() {
        return device;
    }

    public void setDevice(String device) {
        this.device = device;
    }

    public BigDecimal getFloorPrice() {
        return floorPrice;
    }

    public void setFloorPrice(BigDecimal floorPrice) {
        this.floorPrice = floorPrice;
    }
}
