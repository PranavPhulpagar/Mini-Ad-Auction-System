package com.adauction.service;

import com.adauction.model.AuctionOutcome;
import com.adauction.model.BidderResult;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class SecondPriceAuctionEngine {

    private SecondPriceAuctionEngine() {

    }

    public static AuctionOutcome runAuction(List<BidderResult> bidderResults, BigDecimal floorPrice) {
        List<BidderResult> validBids = new ArrayList<>();
        for (BidderResult result : bidderResults) {
            boolean respondedInTime = !result.isTimedOut() && result.getBidAmount() != null;
            boolean meetsFloor = respondedInTime && result.getBidAmount().compareTo(floorPrice) >= 0;
            if (meetsFloor) {
                validBids.add(result);
            }
        }

        if (validBids.isEmpty()) {
            return AuctionOutcome.noFill();
        }

        validBids.sort((a, b) -> b.getBidAmount().compareTo(a.getBidAmount()));

        BidderResult winner = validBids.get(0);
        BigDecimal clearingPrice = validBids.size() == 1
                ? floorPrice
                : validBids.get(1).getBidAmount();

        return AuctionOutcome.filled(winner.getBidderId(), clearingPrice);
    }
}
