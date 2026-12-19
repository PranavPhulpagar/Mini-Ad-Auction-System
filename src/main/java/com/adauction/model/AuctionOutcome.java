package com.adauction.model;

import java.math.BigDecimal;

public class AuctionOutcome {

    private final boolean filled;
    private final String winnerBidderId;
    private final BigDecimal clearingPrice;

    private AuctionOutcome(boolean filled, String winnerBidderId, BigDecimal clearingPrice) {
        this.filled = filled;
        this.winnerBidderId = winnerBidderId;
        this.clearingPrice = clearingPrice;
    }

    public static AuctionOutcome filled(String winnerBidderId, BigDecimal clearingPrice) {
        return new AuctionOutcome(true, winnerBidderId, clearingPrice);
    }

    public static AuctionOutcome noFill() {
        return new AuctionOutcome(false, null, null);
    }

    public boolean isFilled() {
        return filled;
    }

    public String getWinnerBidderId() {
        return winnerBidderId;
    }

    public BigDecimal getClearingPrice() {
        return clearingPrice;
    }
}
