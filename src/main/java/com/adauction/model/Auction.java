package com.adauction.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "auctions")
public class Auction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "publisher_id", nullable = false)
    private String publisherId;

    @Column(name = "ad_slot_id", nullable = false)
    private String adSlotId;

    @Column(name = "country", nullable = false)
    private String country;

    @Column(name = "device", nullable = false)
    private String device;

    @Column(name = "floor_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal floorPrice;

    @Column(name = "winner_bidder_id")
    private String winnerBidderId;

    @Column(name = "clearing_price", precision = 12, scale = 2)
    private BigDecimal clearingPrice;

    @Column(name = "bids_received", nullable = false)
    private int bidsReceived;

    @Column(name = "bids_timed_out", nullable = false)
    private int bidsTimedOut;

    @Column(name = "latency_ms", nullable = false)
    private long latencyMs;

    @Column(name = "filled", nullable = false)
    private boolean filled;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getWinnerBidderId() {
        return winnerBidderId;
    }

    public void setWinnerBidderId(String winnerBidderId) {
        this.winnerBidderId = winnerBidderId;
    }

    public BigDecimal getClearingPrice() {
        return clearingPrice;
    }

    public void setClearingPrice(BigDecimal clearingPrice) {
        this.clearingPrice = clearingPrice;
    }

    public int getBidsReceived() {
        return bidsReceived;
    }

    public void setBidsReceived(int bidsReceived) {
        this.bidsReceived = bidsReceived;
    }

    public int getBidsTimedOut() {
        return bidsTimedOut;
    }

    public void setBidsTimedOut(int bidsTimedOut) {
        this.bidsTimedOut = bidsTimedOut;
    }

    public long getLatencyMs() {
        return latencyMs;
    }

    public void setLatencyMs(long latencyMs) {
        this.latencyMs = latencyMs;
    }

    public boolean isFilled() {
        return filled;
    }

    public void setFilled(boolean filled) {
        this.filled = filled;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
