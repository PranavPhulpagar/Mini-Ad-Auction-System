package com.adauction.service;

import com.adauction.config.AuctionProperties;
import com.adauction.model.*;
import com.adauction.repository.AuctionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class AuctionService {

    private final BidderService bidderService;
    private final ExecutorService bidderExecutor;
    private final AuctionProperties properties;
    private final AuctionRepository auctionRepository;

    public AuctionService(BidderService bidderService,
                           ExecutorService bidderExecutor,
                           AuctionProperties properties,
                           AuctionRepository auctionRepository) {
        this.bidderService = bidderService;
        this.bidderExecutor = bidderExecutor;
        this.properties = properties;
        this.auctionRepository = auctionRepository;
    }

    public BidResponseDto processBidRequest(BidRequestDto request) {
        long startNanos = System.nanoTime();

        List<BidderResult> results = collectBidsInParallel();

        long latencyMs = (System.nanoTime() - startNanos) / 1_000_000;

        AuctionOutcome outcome = SecondPriceAuctionEngine.runAuction(results, request.getFloorPrice());

        persistAuction(request, results, outcome, latencyMs);

        return buildResponse(outcome, latencyMs);
    }

    private List<BidderResult> collectBidsInParallel() {
        int bidderCount = ThreadLocalRandom.current()
                .nextInt(properties.getMinBidders(), properties.getMaxBidders() + 1);

        List<CompletableFuture<BidderResult>> futures = new ArrayList<>(bidderCount);

        for (int i = 1; i <= bidderCount; i++) {
            String bidderId = "bidder-" + i;

            CompletableFuture<BidderResult> future = CompletableFuture
                    .supplyAsync(() -> bidderService.simulateBid(bidderId), bidderExecutor)
                    .orTimeout(properties.getDeadlineMs(), TimeUnit.MILLISECONDS)
                    .handle((result, exception) ->
                            exception != null ? BidderResult.timeout(bidderId) : result);

            futures.add(future);
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        return futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
    }

    private void persistAuction(BidRequestDto request,
                                 List<BidderResult> results,
                                 AuctionOutcome outcome,
                                 long latencyMs) {
        long timedOutCount = results.stream().filter(BidderResult::isTimedOut).count();
        long receivedCount = results.size() - timedOutCount;

        Auction auction = new Auction();
        auction.setPublisherId(request.getPublisherId());
        auction.setAdSlotId(request.getAdSlotId());
        auction.setCountry(request.getCountry());
        auction.setDevice(request.getDevice());
        auction.setFloorPrice(request.getFloorPrice());
        auction.setWinnerBidderId(outcome.getWinnerBidderId());
        auction.setClearingPrice(outcome.getClearingPrice());
        auction.setBidsReceived((int) receivedCount);
        auction.setBidsTimedOut((int) timedOutCount);
        auction.setLatencyMs(latencyMs);
        auction.setFilled(outcome.isFilled());
        auction.setCreatedAt(Instant.now());

        auctionRepository.save(auction);
    }

    private BidResponseDto buildResponse(AuctionOutcome outcome, long latencyMs) {
        BidResponseDto response = new BidResponseDto();
        response.setLatencyMs(latencyMs);

        if (outcome.isFilled()) {
            response.setFilled(true);
            response.setWinner(outcome.getWinnerBidderId());
            response.setClearingPrice(outcome.getClearingPrice());
            response.setMessage("Auction completed successfully");
        } else {
            response.setFilled(false);
            response.setMessage("No fill: no valid bids met the floor price within the deadline");
        }

        return response;
    }
}
