package com.adauction.service;

import com.adauction.model.AuctionOutcome;
import com.adauction.model.BidderResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SecondPriceAuctionEngineTest {

    @Test
    void singleValidBid_winsAndPaysFloorPrice() {
        List<BidderResult> results = List.of(
                BidderResult.bid("bidder-1", new BigDecimal("5.00"))
        );

        AuctionOutcome outcome = SecondPriceAuctionEngine.runAuction(results, new BigDecimal("2.00"));

        assertTrue(outcome.isFilled());
        assertEquals("bidder-1", outcome.getWinnerBidderId());

        assertEquals(new BigDecimal("2.00"), outcome.getClearingPrice());
    }

    @Test
    void twoValidBids_highestWinsAndPaysSecondHighest() {
        List<BidderResult> results = List.of(
                BidderResult.bid("bidder-1", new BigDecimal("5.00")),
                BidderResult.bid("bidder-2", new BigDecimal("3.00"))
        );

        AuctionOutcome outcome = SecondPriceAuctionEngine.runAuction(results, new BigDecimal("1.00"));

        assertTrue(outcome.isFilled());
        assertEquals("bidder-1", outcome.getWinnerBidderId());
        assertEquals(new BigDecimal("3.00"), outcome.getClearingPrice());
    }

    @Test
    void tiedTopBids_firstBidderInListWinsAtTiedPrice() {
        List<BidderResult> results = List.of(
                BidderResult.bid("bidder-1", new BigDecimal("4.00")),
                BidderResult.bid("bidder-2", new BigDecimal("4.00")),
                BidderResult.bid("bidder-3", new BigDecimal("2.00"))
        );

        AuctionOutcome outcome = SecondPriceAuctionEngine.runAuction(results, new BigDecimal("1.00"));

        assertTrue(outcome.isFilled());

        assertEquals("bidder-1", outcome.getWinnerBidderId());
        assertEquals(new BigDecimal("4.00"), outcome.getClearingPrice());
    }

    @Test
    void timedOutBids_areExcludedFromTheAuction() {
        List<BidderResult> results = List.of(
                BidderResult.bid("bidder-1", new BigDecimal("5.00")),
                BidderResult.timeout("bidder-2"),
                BidderResult.timeout("bidder-3")
        );

        AuctionOutcome outcome = SecondPriceAuctionEngine.runAuction(results, new BigDecimal("1.00"));

        assertTrue(outcome.isFilled());
        assertEquals("bidder-1", outcome.getWinnerBidderId());

        assertEquals(new BigDecimal("1.00"), outcome.getClearingPrice());
    }

    @Test
    void belowFloorBids_areExcludedFromTheAuction() {
        List<BidderResult> results = List.of(
                BidderResult.bid("bidder-1", new BigDecimal("0.50"))
        );

        AuctionOutcome outcome = SecondPriceAuctionEngine.runAuction(results, new BigDecimal("1.00"));

        assertFalse(outcome.isFilled());
        assertNull(outcome.getWinnerBidderId());
        assertNull(outcome.getClearingPrice());
    }

    @Test
    void noBidsAtAll_resultsInNoFill() {
        AuctionOutcome outcome = SecondPriceAuctionEngine.runAuction(Collections.emptyList(), new BigDecimal("1.00"));

        assertFalse(outcome.isFilled());
        assertNull(outcome.getWinnerBidderId());
        assertNull(outcome.getClearingPrice());
    }
}
