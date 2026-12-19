package com.adauction.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "auction")
public class AuctionProperties {

    private int minBidders = 3;

    private int maxBidders = 5;

    private int minDelayMs = 10;

    private int maxDelayMs = 150;

    private int deadlineMs = 100;

    private double minBidPrice = 0.1;

    private double maxBidPrice = 10.0;

    private int threadPoolSize = 10;

    public int getMinBidders() {
        return minBidders;
    }

    public void setMinBidders(int minBidders) {
        this.minBidders = minBidders;
    }

    public int getMaxBidders() {
        return maxBidders;
    }

    public void setMaxBidders(int maxBidders) {
        this.maxBidders = maxBidders;
    }

    public int getMinDelayMs() {
        return minDelayMs;
    }

    public void setMinDelayMs(int minDelayMs) {
        this.minDelayMs = minDelayMs;
    }

    public int getMaxDelayMs() {
        return maxDelayMs;
    }

    public void setMaxDelayMs(int maxDelayMs) {
        this.maxDelayMs = maxDelayMs;
    }

    public int getDeadlineMs() {
        return deadlineMs;
    }

    public void setDeadlineMs(int deadlineMs) {
        this.deadlineMs = deadlineMs;
    }

    public double getMinBidPrice() {
        return minBidPrice;
    }

    public void setMinBidPrice(double minBidPrice) {
        this.minBidPrice = minBidPrice;
    }

    public double getMaxBidPrice() {
        return maxBidPrice;
    }

    public void setMaxBidPrice(double maxBidPrice) {
        this.maxBidPrice = maxBidPrice;
    }

    public int getThreadPoolSize() {
        return threadPoolSize;
    }

    public void setThreadPoolSize(int threadPoolSize) {
        this.threadPoolSize = threadPoolSize;
    }
}
