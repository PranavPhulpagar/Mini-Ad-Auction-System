package com.adauction.repository;

import com.adauction.model.Auction;
import com.adauction.model.LatencyProjection;
import com.adauction.model.PublisherSummaryProjection;
import com.adauction.model.TopBidderProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AuctionRepository extends JpaRepository<Auction, Long> {

    @Query(value =
            "SELECT " +
            "  publisher_id AS publisherId, " +
            "  COUNT(*) AS totalRequests, " +
            "  ROUND(SUM(CASE WHEN filled THEN 1 ELSE 0 END)::numeric / COUNT(*), 4) AS fillRate, " +
            "  COALESCE(SUM(clearing_price), 0) AS totalRevenue, " +
            "  COALESCE(ROUND(AVG(clearing_price) FILTER (WHERE filled)::numeric, 2), 0) AS avgClearingPrice, " +
            "  ROUND(AVG(latency_ms)::numeric, 2) AS avgLatencyMs " +
            "FROM auctions " +
            "GROUP BY publisher_id " +
            "ORDER BY publisher_id",
            nativeQuery = true)
    List<PublisherSummaryProjection> getPublisherSummary();

    @Query(value =
            "SELECT " +
            "  winner_bidder_id AS bidderId, " +
            "  COUNT(*) AS wins, " +
            "  SUM(clearing_price) AS revenue, " +
            "  RANK() OVER (ORDER BY COUNT(*) DESC) AS winRank " +
            "FROM auctions " +
            "WHERE winner_bidder_id IS NOT NULL " +
            "GROUP BY winner_bidder_id " +
            "ORDER BY wins DESC",
            nativeQuery = true)
    List<TopBidderProjection> getTopBidders();

    @Query(value =
            "SELECT " +
            "  percentile_cont(0.5) WITHIN GROUP (ORDER BY latency_ms) AS p50, " +
            "  percentile_cont(0.95) WITHIN GROUP (ORDER BY latency_ms) AS p95, " +
            "  percentile_cont(0.99) WITHIN GROUP (ORDER BY latency_ms) AS p99 " +
            "FROM auctions",
            nativeQuery = true)
    LatencyProjection getLatencyPercentiles();
}
