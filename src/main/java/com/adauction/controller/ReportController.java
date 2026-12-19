package com.adauction.controller;

import com.adauction.model.LatencyProjection;
import com.adauction.model.PublisherSummaryProjection;
import com.adauction.model.TopBidderProjection;
import com.adauction.repository.AuctionRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final AuctionRepository auctionRepository;

    public ReportController(AuctionRepository auctionRepository) {
        this.auctionRepository = auctionRepository;
    }

    @GetMapping("/publisher-summary")
    public List<PublisherSummaryProjection> publisherSummary() {
        return auctionRepository.getPublisherSummary();
    }

    @GetMapping("/top-bidders")
    public List<TopBidderProjection> topBidders() {
        return auctionRepository.getTopBidders();
    }

    @GetMapping("/latency")
    public LatencyProjection latency() {
        return auctionRepository.getLatencyPercentiles();
    }
}
