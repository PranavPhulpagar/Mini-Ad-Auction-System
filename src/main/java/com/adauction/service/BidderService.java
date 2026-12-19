package com.adauction.service;

import com.adauction.config.AuctionProperties;
import com.adauction.model.BidderResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class BidderService {

    private final AuctionProperties properties;

    public BidderService(AuctionProperties properties) {
        this.properties = properties;
    }

    public BidderResult simulateBid(String bidderId) {
        int delayMs = ThreadLocalRandom.current()
                .nextInt(properties.getMinDelayMs(), properties.getMaxDelayMs() + 1);
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }

        double min = properties.getMinBidPrice();
        double max = properties.getMaxBidPrice();
        double randomAmount = min + ThreadLocalRandom.current().nextDouble() * (max - min);
        BigDecimal bidAmount = BigDecimal.valueOf(randomAmount).setScale(2, RoundingMode.HALF_UP);

        return BidderResult.bid(bidderId, bidAmount);
    }
}
