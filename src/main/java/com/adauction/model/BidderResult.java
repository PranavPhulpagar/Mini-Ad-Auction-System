package com.adauction.model;

import java.math.BigDecimal;

public class BidderResult {

    private final String bidderId;
    private final BigDecimal bidAmount;
    private final boolean timedOut;

    private BidderResult(String bidderId, BigDecimal bidAmount, boolean timedOut) {
        this.bidderId = bidderId;
        this.bidAmount = bidAmount;
        this.timedOut = timedOut;
    }

    public static BidderResult bid(String bidderId, BigDecimal bidAmount) {
        return new BidderResult(bidderId, bidAmount, false);
    }

    public static BidderResult timeout(String bidderId) {
        return new BidderResult(bidderId, null, true);
    }

    public String getBidderId() {
        return bidderId;
    }

    public BigDecimal getBidAmount() {
        return bidAmount;
    }

    public boolean isTimedOut() {
        return timedOut;
    }
}
