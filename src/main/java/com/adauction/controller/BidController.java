package com.adauction.controller;

import com.adauction.model.BidRequestDto;
import com.adauction.model.BidResponseDto;
import com.adauction.service.AuctionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BidController {

    private final AuctionService auctionService;

    public BidController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @PostMapping("/bid-request")
    public ResponseEntity<BidResponseDto> handleBidRequest(@Valid @RequestBody BidRequestDto request) {
        BidResponseDto response = auctionService.processBidRequest(request);
        return ResponseEntity.ok(response);
    }
}
